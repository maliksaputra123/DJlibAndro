package com.djlibandro.data.links

import com.djlibandro.data.db.entity.LinkEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class ValidationResult(
    val status: String, // alive | dead | blocked | error | unchecked
    val httpCode: Int? = null,
    val finalUrl: String? = null
)

class LinkValidator(
    private val client: OkHttpClient = defaultOkHttpClient(),
    private val isOnline: () -> Boolean = { true }
) {

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        private const val MAX_CONCURRENCY = 3
        private const val PER_HOST_DELAY_MS = 250L

        private val KNOWN_DOWNLOAD_HOSTS = listOf(
            "hypeddit.com",
            "pumpyoursound.com",
            "toneden.io",
            "droploud.com",
            "gaterush.com",
            "drive.google.com",
            "dropbox.com",
            "mega.nz",
            "mediafire.com",
            "bandcamp.com",
            "soundcloud.com"
        )

        private val DELETION_MARKERS = listOf(
            "file deleted",
            "file has been deleted",
            "file was deleted",
            "item has been deleted",
            "file removed",
            "file does not exist",
            "file not found",
            "the file you are looking for has been deleted",
            "this file is no longer available",
            "this track was not found",
            "content not found",
            "link has expired",
            "link is expired",
            "no longer available",
            "the requested file could not be found"
        )

        private val CHALLENGE_MARKERS = listOf(
            "just a moment...",
            "cf-browser-verification",
            "ddos protection by cloudflare",
            "please verify you are a human",
            "security check to continue"
        )

        fun defaultOkHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }

    private val semaphore = Semaphore(MAX_CONCURRENCY)
    private val hostLastRequestTime = ConcurrentHashMap<String, Long>()

    /**
     * Checks a URL via HEAD request, falling back to a limited GET request
     * if the server rejects HEAD (e.g., HTTP 405 or 403 on CDN/media endpoints)
     * or when inspecting landing page bodies for soft-404 deletion markers.
     */
    fun checkUrl(url: String): ValidationResult {
        try {
            // Step 1: Attempt HEAD request
            val headRequest = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .head()
                .build()

            client.newCall(headRequest).execute().use { response ->
                val code = response.code
                val finalUrl = response.request.url.toString()
                val contentType = response.header("Content-Type")?.lowercase() ?: ""
                val host = response.request.url.host.lowercase()
                val isKnownFileHost = KNOWN_DOWNLOAD_HOSTS.any { host.contains(it) }

                if (code in 200..299) {
                    if (isKnownFileHost || contentType.contains("text/html")) {
                        // Inspect body to detect 200 OK tombstone/deleted pages
                        return checkUrlWithGetFallback(url)
                    }
                    return ValidationResult("alive", code, finalUrl)
                }

                // If HEAD was rejected with 405 Method Not Allowed, 403 Forbidden, 400 Bad Request, or 501, fallback to GET Range
                if (code == 405 || code == 403 || code == 400 || code == 501) {
                    return checkUrlWithGetFallback(url)
                }

                return mapHttpCodeToStatus(code, finalUrl)
            }
        } catch (e: UnknownHostException) {
            return if (isOnline()) ValidationResult("dead", null, null) else ValidationResult("error", null, null)
        } catch (e: SocketTimeoutException) {
            return ValidationResult("error", null, null)
        } catch (e: IOException) {
            return ValidationResult("error", null, null)
        } catch (e: Exception) {
            return ValidationResult("error", null, null)
        }
    }

    private fun checkUrlWithGetFallback(url: String): ValidationResult {
        return try {
            val getRequest = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Range", "bytes=0-65536")
                .get()
                .build()

            client.newCall(getRequest).execute().use { response ->
                val code = response.code
                val finalUrl = response.request.url.toString()
                if (code in 200..299 || code == 206) {
                    val bodySnippet = try {
                        response.peekBody(65_536L).string().lowercase()
                    } catch (_: Exception) {
                        ""
                    }
                    if (DELETION_MARKERS.any { bodySnippet.contains(it) }) {
                        ValidationResult("dead", code, finalUrl)
                    } else if (CHALLENGE_MARKERS.any { bodySnippet.contains(it) }) {
                        ValidationResult("blocked", code, finalUrl)
                    } else {
                        ValidationResult("alive", code, finalUrl)
                    }
                } else {
                    mapHttpCodeToStatus(code, finalUrl)
                }
            }
        } catch (e: UnknownHostException) {
            if (isOnline()) ValidationResult("dead", null, null) else ValidationResult("error", null, null)
        } catch (e: Exception) {
            ValidationResult("error", null, null)
        }
    }

    private fun mapHttpCodeToStatus(code: Int, finalUrl: String): ValidationResult {
        return when (code) {
            in 200..299 -> ValidationResult("alive", code, finalUrl)
            404, 410 -> ValidationResult("dead", code, finalUrl)
            401, 403, 429 -> ValidationResult("blocked", code, finalUrl)
            in 400..499 -> ValidationResult("dead", code, finalUrl)
            else -> ValidationResult("error", code, finalUrl)
        }
    }

    /**
     * Throttled validation of a single link, respecting max concurrency and per-host delay.
     */
    suspend fun validateLink(
        link: LinkEntity,
        onResult: suspend (linkId: Long, status: String, httpCode: Int?, finalUrl: String?, checkedAt: Long) -> Unit
    ) = withContext(Dispatchers.IO) {
        semaphore.withPermit {
            // Per-host throttling to avoid spamming a single domain
            val lastTime = hostLastRequestTime[link.host] ?: 0L
            val now = System.currentTimeMillis()
            val timeSinceLast = now - lastTime
            if (timeSinceLast < PER_HOST_DELAY_MS) {
                delay(PER_HOST_DELAY_MS - timeSinceLast)
            }
            hostLastRequestTime[link.host] = System.currentTimeMillis()

            val result = checkUrl(link.url)
            onResult(link.id, result.status, result.httpCode, result.finalUrl, System.currentTimeMillis())
        }
    }
}
