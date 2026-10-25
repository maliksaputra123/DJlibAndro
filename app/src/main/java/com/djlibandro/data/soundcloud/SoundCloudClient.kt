package com.djlibandro.data.soundcloud

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class SoundCloudClient(
    private val client: OkHttpClient = defaultClient(),
    initialClientId: String? = null,
    private val loadClientId: suspend () -> String? = { null },
    private val saveClientId: suspend (String) -> Unit = {}
) {

    companion object {
        const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        private const val API_V2_BASE = "https://api-v2.soundcloud.com"
        // Known fallback client_id tested in M0 if scraping is temporarily unavailable
        private const val FALLBACK_CLIENT_ID = "V7f0p2q7JD4voO1Esqg6bwwtNYcYAtLC"

        fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .followRedirects(true)
                .build()
        }
    }

    private val mutex = Mutex()
    private var cachedClientId: String? = initialClientId

    suspend fun getClientId(): String = withContext(Dispatchers.IO) {
        mutex.withLock {
            cachedClientId?.takeIf { it.isNotBlank() }?.let { return@withLock it }
            val loaded = loadClientId()?.takeIf { it.isNotBlank() }
            if (loaded != null) {
                cachedClientId = loaded
                return@withLock loaded
            }
            val extracted = extractClientIdFromWeb() ?: FALLBACK_CLIENT_ID
            cachedClientId = extracted
            saveClientId(extracted)
            extracted
        }
    }

    suspend fun invalidateClientId() {
        mutex.withLock {
            cachedClientId = null
            saveClientId("")
        }
    }

    /**
     * Resolves a public SoundCloud URL (profile, playlist, or track) via /resolve endpoint.
     */
    suspend fun resolve(url: String): SoundCloudResolveDto = withContext(Dispatchers.IO) {
        val encodedUrl = URLEncoder.encode(url, "UTF-8")
        val clientId = getClientId()
        val requestUrl = "$API_V2_BASE/resolve?url=$encodedUrl&client_id=$clientId"

        executeWithClientIdRetry(requestUrl) { responseBody ->
            soundCloudJson.decodeFromString<SoundCloudResolveDto>(responseBody)
        }
    }

    /**
     * Fetches a paginated collection (likes, reposts, or tracks) from a given endpoint or next_href.
     */
    suspend fun getCollection(endpointOrNextHref: String): SoundCloudCollectionDto = withContext(Dispatchers.IO) {
        val clientId = getClientId()
        val finalUrl = if (endpointOrNextHref.startsWith("http")) {
            if (endpointOrNextHref.contains("client_id=")) {
                endpointOrNextHref
            } else {
                val sep = if (endpointOrNextHref.contains("?")) "&" else "?"
                "$endpointOrNextHref${sep}client_id=$clientId"
            }
        } else {
            val sep = if (endpointOrNextHref.contains("?")) "&" else "?"
            "$API_V2_BASE$endpointOrNextHref${sep}client_id=$clientId"
        }

        executeWithClientIdRetry(finalUrl) { responseBody ->
            soundCloudJson.decodeFromString<SoundCloudCollectionDto>(responseBody)
        }
    }

    /**
     * Fetches a playlist and its tracks.
     */
    suspend fun getPlaylist(playlistId: Long): SoundCloudPlaylistDto = withContext(Dispatchers.IO) {
        val clientId = getClientId()
        val requestUrl = "$API_V2_BASE/playlists/$playlistId?client_id=$clientId"

        executeWithClientIdRetry(requestUrl) { responseBody ->
            soundCloudJson.decodeFromString<SoundCloudPlaylistDto>(responseBody)
        }
    }

    /**
     * Fetches track metadata directly by track ID.
     */
    suspend fun getTrack(trackId: Long): SoundCloudTrackDto = withContext(Dispatchers.IO) {
        val clientId = getClientId()
        val requestUrl = "$API_V2_BASE/tracks/$trackId?client_id=$clientId"

        executeWithClientIdRetry(requestUrl) { responseBody ->
            soundCloudJson.decodeFromString<SoundCloudTrackDto>(responseBody)
        }
    }

    /**
     * Fetches multiple tracks by their IDs (batched up to 50 IDs per request).
     */
    suspend fun getTracksByIds(trackIds: List<Long>): List<SoundCloudTrackDto> = withContext(Dispatchers.IO) {
        if (trackIds.isEmpty()) return@withContext emptyList()
        val clientId = getClientId()
        val results = mutableListOf<SoundCloudTrackDto>()
        val chunks = trackIds.chunked(50)
        for (chunk in chunks) {
            val idsParam = chunk.joinToString(",")
            val requestUrl = "$API_V2_BASE/tracks?ids=$idsParam&client_id=$clientId"
            val tracks = executeWithClientIdRetry(requestUrl) { responseBody ->
                soundCloudJson.decodeFromString<List<SoundCloudTrackDto>>(responseBody)
            }
            results.addAll(tracks)
        }
        results
    }

    /**
     * Resolves direct media streaming URL from a transcoding endpoint.
     */
    suspend fun getStreamUrl(transcodingUrl: String, trackAuth: String? = null): String? = withContext(Dispatchers.IO) {
        val clientId = getClientId()
        val sep = if (transcodingUrl.contains("?")) "&" else "?"
        var requestUrl = "$transcodingUrl${sep}client_id=$clientId"
        if (!trackAuth.isNullOrBlank()) {
            val encodedAuth = URLEncoder.encode(trackAuth, "UTF-8")
            requestUrl += "&track_authorization=$encodedAuth"
        }

        executeWithClientIdRetry(requestUrl) { responseBody ->
            val streamDto = soundCloudJson.decodeFromString<SoundCloudStreamResponseDto>(responseBody)
            streamDto.url
        }
    }

    private suspend fun <T> executeWithClientIdRetry(
        url: String,
        parser: (String) -> T
    ): T {
        var attempt = 0
        val delays = listOf(1000L, 3000L)
        while (true) {
            try {
                return executeSingleAttemptWith401Retry(url, parser)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                if (attempt < delays.size && isTransientError(e)) {
                    delay(delays[attempt])
                    attempt++
                } else {
                    throw e
                }
            }
        }
    }

    private fun isTransientError(e: Throwable): Boolean {
        val root = e.cause ?: e
        if (root is java.net.SocketTimeoutException || root is java.net.SocketException || root is java.net.ConnectException) {
            return true
        }
        val message = e.message ?: ""
        if (message.contains("timeout", ignoreCase = true) || message.contains("connection reset", ignoreCase = true)) {
            return true
        }
        val httpMatch = Regex("SoundCloud API error: HTTP (\\d+)").find(message)
        if (httpMatch != null) {
            val code = httpMatch.groupValues[1].toIntOrNull() ?: return false
            return code in 500..599 && code != 501
        }
        return false
    }

    private suspend fun <T> executeSingleAttemptWith401Retry(
        url: String,
        parser: (String) -> T
    ): T {
        var currentUrl = url
        var request = buildRequest(currentUrl)

        val firstResponse = try {
            client.newCall(request).awaitResponse()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IOException("SoundCloud network request failed: ${e.message}", e)
        }

        if (firstResponse.code == 401) {
            firstResponse.close()
            // Client ID expired, refresh and retry once
            invalidateClientId()
            val newClientId = getClientId()
            currentUrl = if (currentUrl.contains("client_id=")) {
                currentUrl.replace(Regex("client_id=[a-zA-Z0-9_-]+"), "client_id=$newClientId")
            } else {
                val sep = if (currentUrl.contains("?")) "&" else "?"
                "$currentUrl${sep}client_id=$newClientId"
            }
            request = buildRequest(currentUrl)

            val retryResponse = try {
                client.newCall(request).awaitResponse()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                throw IOException("SoundCloud network request failed: ${e.message}", e)
            }

            retryResponse.use { response ->
                if (!response.isSuccessful) {
                    throw IOException("SoundCloud API error: HTTP ${response.code}")
                }
                val body = response.body?.string() ?: ""
                return parser(body)
            }
        }

        firstResponse.use { response ->
            if (!response.isSuccessful) {
                throw IOException("SoundCloud API error: HTTP ${response.code}")
            }
            val body = response.body?.string() ?: ""
            return parser(body)
        }
    }

    private suspend fun Call.awaitResponse(): Response {
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation {
                cancel()
            }
            enqueue(object : Callback {
                override fun onResponse(call: Call, response: Response) {
                    continuation.resume(response)
                }

                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isCancelled) return
                    continuation.resumeWithException(e)
                }
            })
        }
    }

    private fun buildRequest(url: String): Request {
        return Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json, text/javascript, */*; q=0.01")
            .build()
    }

    private fun extractClientIdFromWeb(): String? {
        try {
            val homeRequest = Request.Builder()
                .url("https://soundcloud.com")
                .header("User-Agent", USER_AGENT)
                .build()

            val homeHtml = client.newCall(homeRequest).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string() ?: ""
            }

            val scriptMatcher = Pattern.compile("<script[^>]+src=[\"'](https://[^\"']+\\.js)[\"']").matcher(homeHtml)
            val scriptUrls = mutableListOf<String>()
            while (scriptMatcher.find()) {
                scriptMatcher.group(1)?.let { scriptUrls.add(it) }
            }

            // Inspect scripts in reverse order (app bundles are at the end)
            for (scriptUrl in scriptUrls.asReversed().take(10)) {
                try {
                    val scriptReq = Request.Builder()
                        .url(scriptUrl)
                        .header("User-Agent", USER_AGENT)
                        .build()

                    val jsText = client.newCall(scriptReq).execute().use { it.body?.string() ?: "" }

                    val regex32 = Pattern.compile("client_id[:=][\"']([a-zA-Z0-9]{32})[\"']")
                    val m32 = regex32.matcher(jsText)
                    if (m32.find()) {
                        return m32.group(1)
                    }

                    val regexAny = Pattern.compile("client_id[\"']?\\s*[:=]\\s*[\"']([a-zA-Z0-9]{20,})[\"']")
                    val mAny = regexAny.matcher(jsText)
                    if (mAny.find()) {
                        return mAny.group(1)
                    }
                } catch (_: Exception) {
                    continue
                }
            }
        } catch (_: Exception) {
            // Web scraping failed, will fallback to known client ID
        }
        return null
    }
}
