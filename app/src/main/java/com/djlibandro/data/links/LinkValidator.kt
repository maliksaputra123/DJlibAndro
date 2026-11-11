package com.djlibandro.data.links

import com.djlibandro.data.db.entity.LinkEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.Dns
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class ValidationResult(
    val status: String, // alive | dead | blocked | error | unchecked
    val httpCode: Int? = null,
    val finalUrl: String? = null
)

private class SsrfBlockedException(message: String) : IOException(message)

class LinkValidator(
    private val client: OkHttpClient = defaultOkHttpClient(),
    private val isOnline: () -> Boolean = { true },
    private val dnsLookup: ((String) -> List<InetAddress>)? = null
) {

    private val safeClient: OkHttpClient =
        if (!client.followRedirects && !client.followSslRedirects && (dnsLookup != null || client.dns is SafeDns)) {
            client
        } else {
            client.newBuilder()
                .followRedirects(false)
                .followSslRedirects(false)
                .apply {
                    if (dnsLookup == null && client.dns !is SafeDns) {
                        dns(SafeDns { host -> client.dns.lookup(host) })
                    }
                }
                .build()
        }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        private const val MAX_CONCURRENCY = 3
        private const val PER_HOST_DELAY_MS = 250L
        private const val MAX_REDIRECTS = 5
        private const val MAX_BODY_PEEK_BYTES = 65_536L

        private val EXPLICIT_SCHEME_REGEX = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):.*")
        private val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)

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

        fun defaultOkHttpClient(
            dnsLookup: (String) -> List<InetAddress> = { InetAddress.getAllByName(it).toList() }
        ): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .followRedirects(false)
                .followSslRedirects(false)
                .dns(SafeDns(dnsLookup))
                .build()
        }

        private class SafeDns(
            private val lookup: (String) -> List<InetAddress>
        ) : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                val normalized = hostname.trimEnd('.').lowercase(Locale.US)
                if (isBlockedHostName(normalized)) {
                    throw SsrfBlockedException("Blocked local host: $hostname")
                }
                val literal = tryParseIpLiteralBytes(normalized)
                if (literal != null && isUnsafeIpBytes(literal)) {
                    throw SsrfBlockedException("Blocked non-public IP literal: $hostname")
                }
                val resolved = lookup.invoke(hostname)
                if (resolved.isEmpty()) {
                    throw UnknownHostException("Unable to resolve host: $hostname")
                }
                for (address in resolved) {
                    if (isUnsafeInetAddress(address)) {
                        throw SsrfBlockedException("Blocked resolved non-public IP for $hostname: ${address.hostAddress}")
                    }
                }
                return resolved
            }
        }

        internal fun isBlockedHostName(normalizedHost: String): Boolean {
            if (normalizedHost.isEmpty()) return true
            return normalizedHost == "localhost" ||
                normalizedHost.endsWith(".localhost") ||
                normalizedHost.endsWith(".local") ||
                normalizedHost.endsWith(".internal") ||
                normalizedHost == "ip6-localhost" ||
                normalizedHost == "ip6-loopback"
        }

        internal fun tryParseIpLiteralBytes(hostInput: String): ByteArray? {
            val trimmed = hostInput.removeSurrounding("[", "]").trimEnd('.')
            if (trimmed.isEmpty()) return null

            // Non-standard single integer / hex / octal / dotted shorthand IPv4 forms
            parseAlternativeIpv4(trimmed)?.let { return it }

            // IPv6 literals must contain ':' and no '%' zone bypass issues
            val zoneStripped = trimmed.substringBefore('%')
            if (zoneStripped.contains(':') || Regex("^\\d+\\.\\d+\\.\\d+\\.\\d+$").matches(zoneStripped)) {
                return try {
                    InetAddress.getByName(zoneStripped).address
                } catch (_: Exception) {
                    null
                }
            }
            return null
        }

        private fun parseAlternativeIpv4(host: String): ByteArray? {
            val parts = host.split('.')
            if (parts.isEmpty() || parts.size > 4) return null

            val values = LongArray(parts.size)
            for ((idx, part) in parts.withIndex()) {
                if (part.isEmpty()) return null
                val parsed = parseIpv4Part(part) ?: return null
                values[idx] = parsed
            }

            val ipv4Long: Long = when (parts.size) {
                1 -> {
                    val v = values[0]
                    if (v !in 0L..0xFFFFFFFFL) return null
                    v
                }
                2 -> {
                    if (values[0] > 0xFFL || values[1] > 0xFFFFFFL) return null
                    (values[0] shl 24) or values[1]
                }
                3 -> {
                    if (values[0] > 0xFFL || values[1] > 0xFFL || values[2] > 0xFFFFL) return null
                    (values[0] shl 24) or (values[1] shl 16) or values[2]
                }
                4 -> {
                    if (values.any { it > 0xFFL }) return null
                    (values[0] shl 24) or (values[1] shl 16) or (values[2] shl 8) or values[3]
                }
                else -> return null
            }

            return byteArrayOf(
                ((ipv4Long ushr 24) and 0xFF).toByte(),
                ((ipv4Long ushr 16) and 0xFF).toByte(),
                ((ipv4Long ushr 8) and 0xFF).toByte(),
                (ipv4Long and 0xFF).toByte()
            )
        }

        private fun parseIpv4Part(part: String): Long? {
            return try {
                when {
                    part.startsWith("0x", ignoreCase = true) -> {
                        val digits = part.substring(2)
                        if (digits.isEmpty() || digits.length > 8) return null
                        digits.toLong(16)
                    }
                    part.startsWith("0") && part.length > 1 -> {
                        val digits = part.substring(1)
                        if (digits.any { it !in '0'..'7' }) return null
                        part.toLong(8)
                    }
                    else -> {
                        if (part.any { it !in '0'..'9' }) return null
                        part.toLong(10)
                    }
                }
            } catch (_: NumberFormatException) {
                null
            }
        }

        internal fun isUnsafeInetAddress(address: InetAddress): Boolean {
            if (address.isAnyLocalAddress ||
                address.isLoopbackAddress ||
                address.isLinkLocalAddress ||
                address.isSiteLocalAddress ||
                address.isMulticastAddress
            ) {
                return true
            }
            if (address is Inet4Address || address is Inet6Address) {
                return isUnsafeIpBytes(address.address)
            }
            return true
        }

        internal fun isUnsafeIpBytes(bytes: ByteArray): Boolean {
            if (bytes.size == 4) {
                return isUnsafeIpv4Bytes(bytes)
            }
            if (bytes.size == 16) {
                // Check IPv4-mapped IPv6 ::ffff:0:0/96 or ::0:0/96
                val isV4Mapped = (0..9).all { bytes[it] == 0.toByte() } &&
                    ((bytes[10] == 0xFF.toByte() && bytes[11] == 0xFF.toByte()) ||
                        (bytes[10] == 0.toByte() && bytes[11] == 0.toByte() && !(bytes[12] == 0.toByte() && bytes[13] == 0.toByte() && bytes[14] == 0.toByte() && (bytes[15] == 0.toByte() || bytes[15] == 1.toByte()))))
                if (isV4Mapped) {
                    return isUnsafeIpv4Bytes(bytes.copyOfRange(12, 16))
                }

                // ::/128 (unspecified) or ::1/128 (loopback)
                val first15Zero = (0..14).all { bytes[it] == 0.toByte() }
                if (first15Zero && (bytes[15] == 0.toByte() || bytes[15] == 1.toByte())) {
                    return true
                }

                val b0 = bytes[0].toInt() and 0xFF
                val b1 = bytes[1].toInt() and 0xFF
                // fc00::/7 Unique Local IPv6 (fc00..fdff)
                if ((b0 and 0xFE) == 0xFC) return true
                // fe80::/10 Link-Local
                if (b0 == 0xFE && (b1 and 0xC0) == 0x80) return true
                // fec0::/10 Deprecated Site-Local
                if (b0 == 0xFE && (b1 and 0xC0) == 0xC0) return true
                // ff00::/8 Multicast
                if (b0 == 0xFF) return true
                // 64:ff9b::/96 NAT64 well-known prefix
                if (b0 == 0x00 && b1 == 0x64 && bytes[2] == 0xFF.toByte() && bytes[3] == 0x9B.toByte() && (4..11).all { bytes[it] == 0.toByte() }) {
                    return isUnsafeIpv4Bytes(bytes.copyOfRange(12, 16))
                }
                // 2001:db8::/32 Documentation
                if (b0 == 0x20 && b1 == 0x01 && bytes[2] == 0x0D.toByte() && bytes[3] == 0xB8.toByte()) return true
                return false
            }
            return true
        }

        private fun isUnsafeIpv4Bytes(bytes: ByteArray): Boolean {
            if (bytes.size != 4) return true
            val b0 = bytes[0].toInt() and 0xFF
            val b1 = bytes[1].toInt() and 0xFF
            val b2 = bytes[2].toInt() and 0xFF
            // 0.0.0.0/8 ("this" network)
            if (b0 == 0) return true
            // 10.0.0.0/8 (RFC 1918)
            if (b0 == 10) return true
            // 100.64.0.0/10 (RFC 6598 CGNAT)
            if (b0 == 100 && (b1 in 64..127)) return true
            // 127.0.0.0/8 (Loopback)
            if (b0 == 127) return true
            // 169.254.0.0/16 (Link-local / Cloud metadata)
            if (b0 == 169 && b1 == 254) return true
            // 172.16.0.0/12 (RFC 1918)
            if (b0 == 172 && (b1 in 16..31)) return true
            // 192.0.0.0/24 (IETF protocol assignments) & 192.0.2.0/24 (TEST-NET-1)
            if (b0 == 192 && b1 == 0 && (b2 == 0 || b2 == 2)) return true
            // 192.168.0.0/16 (RFC 1918)
            if (b0 == 192 && b1 == 168) return true
            // 198.18.0.0/15 (Benchmarking)
            if (b0 == 198 && (b1 == 18 || b1 == 19)) return true
            // 198.51.100.0/24 (TEST-NET-2)
            if (b0 == 198 && b1 == 51 && b2 == 100) return true
            // 203.0.113.0/24 (TEST-NET-3)
            if (b0 == 203 && b1 == 0 && b2 == 113) return true
            // 224.0.0.0/4 Multicast and 240.0.0.0/4 Reserved/Broadcast
            if (b0 >= 224) return true
            return false
        }
    }

    private sealed class HopValidation {
        data class Allowed(val httpUrl: HttpUrl) : HopValidation()
        object Blocked : HopValidation()
        object InvalidSyntax : HopValidation()
    }

    private sealed class RedirectOutcome {
        data class Terminal(val response: Response, val finalUrl: String) : RedirectOutcome()
        object Blocked : RedirectOutcome()
        object Error : RedirectOutcome()
    }

    private val semaphore = Semaphore(MAX_CONCURRENCY)
    private val hostLastRequestTime = ConcurrentHashMap<String, Long>()

    private fun validateTargetUrl(rawUrl: String): HopValidation {
        val trimmed = rawUrl.trim()
        val schemeMatch = EXPLICIT_SCHEME_REGEX.matchEntire(trimmed)
        if (schemeMatch != null) {
            val scheme = schemeMatch.groupValues[1].lowercase(Locale.US)
            if (scheme != "http" && scheme != "https") {
                return HopValidation.Blocked
            }
        }
        val httpUrl = trimmed.toHttpUrlOrNull() ?: return HopValidation.InvalidSyntax
        if (httpUrl.scheme != "http" && httpUrl.scheme != "https") {
            return HopValidation.Blocked
        }
        val normalizedHost = httpUrl.host.trimEnd('.').lowercase(Locale.US)
        if (isBlockedHostName(normalizedHost)) {
            return HopValidation.Blocked
        }
        val ipLiteralBytes = tryParseIpLiteralBytes(normalizedHost)
        if (ipLiteralBytes != null && isUnsafeIpBytes(ipLiteralBytes)) {
            return HopValidation.Blocked
        }
        if (dnsLookup != null) {
            val resolved = dnsLookup.invoke(httpUrl.host)
            if (resolved.isEmpty()) {
                throw UnknownHostException("Unable to resolve host: ${httpUrl.host}")
            }
            for (addr in resolved) {
                if (isUnsafeInetAddress(addr)) {
                    return HopValidation.Blocked
                }
            }
        }
        return HopValidation.Allowed(httpUrl)
    }

    private fun executeWithSafeRedirects(
        method: String,
        startUrl: String,
        rangeHeader: String? = null
    ): RedirectOutcome {
        var currentUrl = startUrl
        var currentMethod = method

        for (hop in 0..MAX_REDIRECTS) {
            when (val check = validateTargetUrl(currentUrl)) {
                is HopValidation.Blocked -> return RedirectOutcome.Blocked
                is HopValidation.InvalidSyntax -> return RedirectOutcome.Error
                is HopValidation.Allowed -> {
                    val reqBuilder = Request.Builder()
                        .url(check.httpUrl)
                        .header("User-Agent", USER_AGENT)
                    if (rangeHeader != null && currentMethod == "GET") {
                        reqBuilder.header("Range", rangeHeader)
                    }
                    if (currentMethod == "HEAD") {
                        reqBuilder.head()
                    } else {
                        reqBuilder.get()
                    }

                    val response = safeClient.newCall(reqBuilder.build()).execute()
                    if (response.code in REDIRECT_CODES) {
                        val location = response.header("Location")
                        if (location.isNullOrBlank()) {
                            return RedirectOutcome.Terminal(response, check.httpUrl.toString())
                        }
                        response.close()
                        if (hop >= MAX_REDIRECTS) {
                            return RedirectOutcome.Error
                        }
                        val nextScheme = EXPLICIT_SCHEME_REGEX.matchEntire(location.trim())?.groupValues?.get(1)?.lowercase(Locale.US)
                        if (nextScheme != null && nextScheme != "http" && nextScheme != "https") {
                            return RedirectOutcome.Blocked
                        }
                        val resolvedNext = check.httpUrl.resolve(location.trim()) ?: return RedirectOutcome.Error
                        if (response.code == 303 && currentMethod == "HEAD") {
                            currentMethod = "GET"
                        }
                        currentUrl = resolvedNext.toString()
                    } else {
                        return RedirectOutcome.Terminal(response, response.request.url.toString())
                    }
                }
            }
        }
        return RedirectOutcome.Error
    }

    /**
     * Checks a URL via HEAD request, falling back to a limited GET request
     * if the server rejects HEAD (e.g., HTTP 405 or 403 on CDN/media endpoints)
     * or when inspecting landing page bodies for soft-404 deletion markers.
     */
    fun checkUrl(url: String): ValidationResult {
        try {
            when (val outcome = executeWithSafeRedirects("HEAD", url)) {
                is RedirectOutcome.Blocked -> return ValidationResult("blocked", null, null)
                is RedirectOutcome.Error -> return ValidationResult("error", null, null)
                is RedirectOutcome.Terminal -> {
                    outcome.response.use { response ->
                        val code = response.code
                        val finalUrl = outcome.finalUrl
                        val contentType = response.header("Content-Type")?.lowercase() ?: ""
                        val host = response.request.url.host.lowercase()
                        val isKnownFileHost = KNOWN_DOWNLOAD_HOSTS.any { host.contains(it) }

                        if (code in 200..299) {
                            if (isKnownFileHost || contentType.contains("text/html")) {
                                // Inspect body to detect 200 OK tombstone/deleted pages
                                return checkUrlWithGetFallback(finalUrl)
                            }
                            return ValidationResult("alive", code, finalUrl)
                        }

                        // If HEAD was rejected with 405 Method Not Allowed, 403 Forbidden, 400 Bad Request, or 501, fallback to GET Range
                        if (code == 405 || code == 403 || code == 400 || code == 501) {
                            return checkUrlWithGetFallback(finalUrl)
                        }

                        return mapHttpCodeToStatus(code, finalUrl)
                    }
                }
            }
        } catch (_: SsrfBlockedException) {
            return ValidationResult("blocked", null, null)
        } catch (_: UnknownHostException) {
            return if (isOnline()) ValidationResult("dead", null, null) else ValidationResult("error", null, null)
        } catch (_: SocketTimeoutException) {
            return ValidationResult("error", null, null)
        } catch (_: IOException) {
            return ValidationResult("error", null, null)
        } catch (_: Exception) {
            return ValidationResult("error", null, null)
        }
    }

    private fun checkUrlWithGetFallback(url: String): ValidationResult {
        return try {
            when (val outcome = executeWithSafeRedirects("GET", url, rangeHeader = "bytes=0-65536")) {
                is RedirectOutcome.Blocked -> ValidationResult("blocked", null, null)
                is RedirectOutcome.Error -> ValidationResult("error", null, null)
                is RedirectOutcome.Terminal -> {
                    outcome.response.use { response ->
                        val code = response.code
                        val finalUrl = outcome.finalUrl
                        if (code in 200..299 || code == 206) {
                            val bodySnippet = try {
                                response.peekBody(MAX_BODY_PEEK_BYTES).string().lowercase()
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
                }
            }
        } catch (_: SsrfBlockedException) {
            ValidationResult("blocked", null, null)
        } catch (_: UnknownHostException) {
            if (isOnline()) ValidationResult("dead", null, null) else ValidationResult("error", null, null)
        } catch (_: Exception) {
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
