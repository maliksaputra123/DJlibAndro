package com.djlibandro.data.links

import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicInteger

class LinkValidatorSecurityTest {

    private fun publicDns(host: String): List<InetAddress> {
        return when (host.lowercase()) {
            "internal-hop.example" -> listOf(InetAddress.getByAddress(host, byteArrayOf(192.toByte(), 168.toByte(), 1, 50)))
            "rebind-rfc1918.example" -> listOf(InetAddress.getByAddress(host, byteArrayOf(10, 0, 0, 42)))
            "rebind-loopback.example" -> listOf(InetAddress.getByAddress(host, byteArrayOf(127, 0, 0, 1)))
            "rebind-linklocal.example" -> listOf(InetAddress.getByAddress(host, byteArrayOf(169.toByte(), 254.toByte(), 169.toByte(), 254.toByte())))
            "rebind-ula6.example" -> listOf(
                InetAddress.getByAddress(
                    host,
                    byteArrayOf(0xfc.toByte(), 0x00, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 5)
                )
            )
            else -> listOf(InetAddress.getByAddress(host, byteArrayOf(93.toByte(), 184.toByte(), 216.toByte(), 34)))
        }
    }

    private fun neverNetworkValidator(networkCalls: AtomicInteger): LinkValidator {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                networkCalls.incrementAndGet()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("".toResponseBody("text/plain".toMediaType()))
                    .build()
            }
            .build()
        return LinkValidator(client = client, dnsLookup = ::publicDns)
    }

    @Test
    fun nonHttpSchemes_refusedWithoutNetworkCall() {
        val calls = AtomicInteger(0)
        val validator = neverNetworkValidator(calls)

        val blockedUrls = listOf(
            "file:///etc/passwd",
            "ftp://example.com/track.mp3",
            "javascript:alert(1)",
            "data:text/html,<script>alert(1)</script>",
            "content://media/external/audio/1"
        )

        for (url in blockedUrls) {
            val res = validator.checkUrl(url)
            assertEquals("Expected blocked for scheme in $url", "blocked", res.status)
        }
        assertEquals(0, calls.get())
    }

    @Test
    fun localhostAndSpecialLocalDomains_refusedWithoutNetworkCall() {
        val calls = AtomicInteger(0)
        val validator = neverNetworkValidator(calls)

        val hosts = listOf(
            "http://localhost/admin",
            "https://LOCALHOST./metrics",
            "http://api.localhost/v1",
            "http://printer.local/dl",
            "http://metadata.google.internal/computeMetadata/v1/"
        )

        for (url in hosts) {
            val res = validator.checkUrl(url)
            assertEquals("Expected blocked for $url", "blocked", res.status)
        }
        assertEquals(0, calls.get())
    }

    @Test
    fun ipLiteralsAndAlternativeNotations_refusedWithoutNetworkCall() {
        val calls = AtomicInteger(0)
        val validator = neverNetworkValidator(calls)

        val blockedUrls = listOf(
            "http://127.0.0.1/dl",
            "http://127.1/dl",
            "http://2130706433/dl",
            "http://0x7f000001/dl",
            "http://0x7f.0.0.1/dl",
            "http://0177.0.0.1/dl",
            "http://10.0.0.1/dl",
            "http://172.16.0.1/dl",
            "http://172.31.255.254/dl",
            "http://192.168.1.1/dl",
            "http://169.254.169.254/latest/meta-data/",
            "http://0.0.0.0/dl",
            "http://100.64.0.1/dl",
            "http://224.0.0.1/dl",
            "http://[::1]/dl",
            "http://[fc00::1]/dl",
            "http://[fe80::1]/dl",
            "http://[::ffff:127.0.0.1]/dl"
        )

        for (url in blockedUrls) {
            val res = validator.checkUrl(url)
            assertEquals("Expected blocked for IP form $url", "blocked", res.status)
        }
        assertEquals(0, calls.get())
    }

    @Test
    fun resolvedPrivateOrLoopbackDns_refusedWithoutNetworkCall() {
        val calls = AtomicInteger(0)
        val validator = neverNetworkValidator(calls)

        val hosts = listOf(
            "https://rebind-rfc1918.example/file",
            "https://rebind-loopback.example/file",
            "https://rebind-linklocal.example/file",
            "https://rebind-ula6.example/file"
        )

        for (url in hosts) {
            val res = validator.checkUrl(url)
            assertEquals("Expected blocked for DNS resolution of $url", "blocked", res.status)
        }
        assertEquals(0, calls.get())
    }

    @Test
    fun redirectToPrivateIpOrPrivateDnsOrUnsafeScheme_refusedOnHop() {
        val locations = listOf(
            "http://127.0.0.1/internal",
            "http://192.168.0.1/router",
            "http://2130706433/secret",
            "http://0x7f000001/secret",
            "https://internal-hop.example/admin",
            "file:///C:/Windows/win.ini"
        )

        for (loc in locations) {
            val calls = AtomicInteger(0)
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    calls.incrementAndGet()
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(302)
                        .message("Found")
                        .header("Location", loc)
                        .body("".toResponseBody("text/plain".toMediaType()))
                        .build()
                }
                .build()

            val validator = LinkValidator(client = client, dnsLookup = ::publicDns)
            val res = validator.checkUrl("https://public-cdn.example/start")
            assertEquals("Expected blocked when redirecting to $loc", "blocked", res.status)
            assertEquals("Second hop to $loc must never be sent", 1, calls.get())
        }
    }

    @Test
    fun head405FallbackGet_redirectToPrivateHost_refusedOnHop() {
        val visited = mutableListOf<String>()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                visited.add("${chain.request().method}:$url")
                if (chain.request().method == "HEAD") {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(405)
                        .message("Method Not Allowed")
                        .body("".toResponseBody("text/plain".toMediaType()))
                        .build()
                } else {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(302)
                        .message("Found")
                        .header("Location", "http://169.254.169.254/latest/meta-data/")
                        .body("".toResponseBody("text/plain".toMediaType()))
                        .build()
                }
            }
            .build()

        val validator = LinkValidator(client = client, dnsLookup = ::publicDns)
        val res = validator.checkUrl("https://public-cdn.example/gate")
        assertEquals("blocked", res.status)
        assertFalse(visited.any { it.contains("169.254.169.254") })
    }

    @Test
    fun publicRedirectToPublic200_returnsAlive() {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                if (url == "https://short.example/a") {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(302)
                        .message("Found")
                        .header("Location", "https://cdn.example/track.mp3")
                        .body("".toResponseBody("text/plain".toMediaType()))
                        .build()
                } else {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .header("Content-Type", "audio/mpeg")
                        .body("".toResponseBody("audio/mpeg".toMediaType()))
                        .build()
                }
            }
            .build()

        val validator = LinkValidator(client = client, dnsLookup = ::publicDns)
        val res = validator.checkUrl("https://short.example/a")
        assertEquals("alive", res.status)
        assertEquals(200, res.httpCode)
        assertEquals("https://cdn.example/track.mp3", res.finalUrl)
    }

    @Test
    fun redirectLoop_exceedingMaxHops_returnsError() {
        val calls = AtomicInteger(0)
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val step = calls.incrementAndGet()
                val next = if (chain.request().url.encodedPath == "/a") "/b" else "/a"
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(302)
                    .message("Found")
                    .header("Location", "https://loop.example$next")
                    .body("".toResponseBody("text/plain".toMediaType()))
                    .build()
            }
            .build()

        val validator = LinkValidator(client = client, dnsLookup = ::publicDns)
        val res = validator.checkUrl("https://loop.example/a")
        assertEquals("error", res.status)
        assertEquals(6, calls.get())
    }

    @Test
    fun realMockWebServerLoopback_defaultValidatorRefusesDirectConnection() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200).setBody("ok"))
        server.start()
        try {
            val validator = LinkValidator()
            val url = server.url("/secret").toString()
            val res = validator.checkUrl(url)
            assertEquals("blocked", res.status)
            assertEquals("MockWebServer must not receive any request", 0, server.requestCount)
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun customClientWithoutSafeDns_stillBlocksResolvedLoopback() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200).setBody("internal-secret"))
        server.start()
        try {
            val rebindingPlainClient = OkHttpClient.Builder()
                .dns(object : Dns {
                    override fun lookup(hostname: String): List<InetAddress> =
                        listOf(InetAddress.getByAddress(hostname, byteArrayOf(127, 0, 0, 1)))
                })
                .build()
            val validator = LinkValidator(client = rebindingPlainClient)
            val res = validator.checkUrl("http://rebind-alias.example:${server.port}/secret")
            assertEquals("blocked", res.status)
            assertEquals("MockWebServer must not receive any request from custom client", 0, server.requestCount)
        } finally {
            server.shutdown()
        }
    }
}
