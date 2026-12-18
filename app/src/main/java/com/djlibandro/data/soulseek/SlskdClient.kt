package com.djlibandro.data.soulseek

import com.djlibandro.libcore.AudioPayloadHash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

data class SoulseekResult(
    val username: String,
    val filename: String,
    val displayName: String,
    val extension: String,
    val sizeBytes: Long,
    val bitRate: Int?,
    val hasFreeUploadSlot: Boolean,
    val uploadSpeed: Long
)

/** Result of the Settings "Test connection" button, in the order a user should fix things. */
enum class SlskdConnectionCheck { OK, INVALID_URL, NO_API_KEY, UNREACHABLE, BAD_API_KEY, HOST_ERROR }

class SlskdClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    /**
     * Checks that the PC host answers and accepts the API key, without starting a search.
     * `/health` needs no key (is slskd there?); `/api/v0/application` needs it (is the key right?).
     */
    suspend fun checkConnection(hostUrl: String, apiKey: String): SlskdConnectionCheck = withContext(Dispatchers.IO) {
        val cleanHost = hostUrl.trim().trimEnd('/')
        if (!EncryptedSoulseekTokenStore.isAllowedPrivateHostUrl(cleanHost)) return@withContext SlskdConnectionCheck.INVALID_URL
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) return@withContext SlskdConnectionCheck.NO_API_KEY
        try {
            val health = Request.Builder().url("$cleanHost/health").get().build()
            val alive = httpClient.newCall(health).execute().use { it.isSuccessful }
            if (!alive) return@withContext SlskdConnectionCheck.HOST_ERROR
            val app = Request.Builder().url("$cleanHost/api/v0/application").header("X-API-Key", cleanKey).get().build()
            httpClient.newCall(app).execute().use { resp ->
                when {
                    resp.code == 401 || resp.code == 403 -> SlskdConnectionCheck.BAD_API_KEY
                    resp.isSuccessful -> SlskdConnectionCheck.OK
                    else -> SlskdConnectionCheck.HOST_ERROR
                }
            }
        } catch (_: IOException) {
            SlskdConnectionCheck.UNREACHABLE
        } catch (_: IllegalArgumentException) {
            SlskdConnectionCheck.INVALID_URL
        }
    }

    suspend fun search(
        hostUrl: String,
        apiKey: String,
        query: String,
        onProgress: (answers: Int) -> Unit = {},
        // slskd keeps collecting answers for 15-25 s and may only return them once the
        // search is complete, so wait up to ~36 s (stops as soon as it is complete).
        pollRounds: Int = 24,
        pollDelayMs: Long = 1500L
    ): Result<List<SoulseekResult>> = withContext(Dispatchers.IO) {
        val cleanHost = hostUrl.trim().trimEnd('/')
        if (!EncryptedSoulseekTokenStore.isAllowedPrivateHostUrl(cleanHost)) {
            return@withContext Result.failure(
                IllegalArgumentException("Only private LAN/Tailscale host URLs are allowed")
            )
        }
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext Result.failure(
                IllegalStateException("Set your slskd API key in Soulseek settings first")
            )
        }
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) {
            return@withContext Result.success(emptyList())
        }

        try {
            val reqBody = buildJsonObject {
                put("searchText", cleanQuery)
                put("filterResponses", true)
            }.toString().toRequestBody(jsonMedia)

            val startReq = Request.Builder()
                .url("$cleanHost/api/v0/searches")
                .header("X-API-Key", cleanKey)
                .post(reqBody)
                .build()

            val searchId = httpClient.newCall(startReq).execute().use { resp ->
                if (resp.code == 401 || resp.code == 403) {
                    return@withContext Result.failure(IOException("Invalid API key or host access denied"))
                }
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IOException("PC host returned HTTP ${resp.code}"))
                }
                val body = resp.body?.string().orEmpty()
                json.parseToJsonElement(body).jsonObject["id"]?.jsonPrimitive?.content
                    ?: return@withContext Result.failure(IOException("Unexpected search response from host"))
            }

            var latest = emptyList<SoulseekResult>()
            var searchDone = false
            for (round in 0 until pollRounds) {
                if (pollDelayMs > 0L) delay(pollDelayMs)
                // Read the state before the answers, so the last fetch after "complete" is full.
                if (round < pollRounds - 1) {
                    val stateReq = Request.Builder()
                        .url("$cleanHost/api/v0/searches/$searchId")
                        .header("X-API-Key", cleanKey)
                        .get()
                        .build()
                    searchDone = httpClient.newCall(stateReq).execute().use { resp ->
                        resp.isSuccessful && runCatching {
                            json.parseToJsonElement(resp.body?.string().orEmpty())
                                .jsonObject["isComplete"]?.jsonPrimitive?.booleanOrNull
                        }.getOrNull() == true
                    }
                }
                val pollReq = Request.Builder()
                    .url("$cleanHost/api/v0/searches/$searchId/responses")
                    .header("X-API-Key", cleanKey)
                    .get()
                    .build()
                httpClient.newCall(pollReq).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val raw = resp.body?.string().orEmpty()
                        latest = parseSearchResponses(raw)
                    }
                }
                onProgress(latest.size)
                if (latest.size >= 30 || searchDone) break
            }

            Result.success(latest)
        } catch (_: IOException) {
            Result.failure(IOException("PC Soulseek host is unreachable on local network"))
        } catch (e: Exception) {
            Result.failure(IOException(e.message ?: "Soulseek search failed"))
        }
    }

    internal fun parseSearchResponses(rawJson: String): List<SoulseekResult> {
        if (rawJson.isBlank()) return emptyList()
        val arr = runCatching { json.parseToJsonElement(rawJson).jsonArray }.getOrNull() ?: return emptyList()
        val out = mutableListOf<SoulseekResult>()
        for (elem in arr) {
            val obj = elem.jsonObject
            val username = obj["username"]?.jsonPrimitive?.content ?: continue
            val freeSlot = obj["hasFreeUploadSlot"]?.jsonPrimitive?.booleanOrNull ?: false
            val speed = obj["uploadSpeed"]?.jsonPrimitive?.longOrNull ?: 0L
            val files = obj["files"]?.jsonArray ?: continue
            for (fe in files) {
                val fobj = fe.jsonObject
                val fullPath = fobj["filename"]?.jsonPrimitive?.content ?: continue
                val baseName = fullPath.replace('\\', '/').substringAfterLast('/')
                val ext = baseName.substringAfterLast('.', "").lowercase()
                if (ext !in AudioPayloadHash.SUPPORTED_EXTENSIONS) continue
                val size = fobj["size"]?.jsonPrimitive?.longOrNull ?: 0L
                val bitRate = fobj["bitRate"]?.jsonPrimitive?.intOrNull
                out.add(
                    SoulseekResult(
                        username = username,
                        filename = fullPath,
                        displayName = baseName,
                        extension = ext,
                        sizeBytes = size,
                        bitRate = bitRate,
                        hasFreeUploadSlot = freeSlot,
                        uploadSpeed = speed
                    )
                )
            }
        }
        return out.sortedWith(
            compareByDescending<SoulseekResult> { it.hasFreeUploadSlot }
                .thenByDescending { it.bitRate ?: 0 }
                .thenByDescending { it.uploadSpeed }
        ).take(80)
    }
}
