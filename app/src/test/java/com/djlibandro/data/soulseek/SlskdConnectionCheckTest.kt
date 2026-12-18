package com.djlibandro.data.soulseek

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.net.InetAddress

/** A1: Settings > Library & PC "Save & Test" tells the user exactly what to fix. */
class SlskdConnectionCheckTest {
    private lateinit var server: MockWebServer
    private val client = SlskdClient()

    @Before fun setup() { server = MockWebServer(); server.start(InetAddress.getByName("127.0.0.1"), 0) }
    @After fun tearDown() { server.shutdown() }

    private fun host() = "http://127.0.0.1:${server.port}"

    @Test fun okWhenHealthAndKeyAccepted() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("Healthy"))
        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))
        assertEquals(SlskdConnectionCheck.OK, client.checkConnection(host(), "k"))
        assertEquals("/health", server.takeRequest().path)
        val app = server.takeRequest()
        assertEquals("/api/v0/application", app.path)
        assertEquals("k", app.getHeader("X-API-Key"))
    }

    @Test fun badKeyIsReportedSeparately() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("Healthy"))
        server.enqueue(MockResponse().setResponseCode(401))
        assertEquals(SlskdConnectionCheck.BAD_API_KEY, client.checkConnection(host(), "wrong"))
    }

    @Test fun hostErrorWhenHealthFails() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500))
        assertEquals(SlskdConnectionCheck.HOST_ERROR, client.checkConnection(host(), "k"))
    }

    @Test fun unreachableWhenNothingListens() = runBlocking {
        val port = server.port
        server.shutdown()
        assertEquals(SlskdConnectionCheck.UNREACHABLE, client.checkConnection("http://127.0.0.1:$port", "k"))
    }

    @Test fun localChecksNeedNoNetwork() = runBlocking {
        assertEquals(SlskdConnectionCheck.INVALID_URL, client.checkConnection("https://example.com", "k"))
        assertEquals(SlskdConnectionCheck.NO_API_KEY, client.checkConnection(host(), "  "))
        assertEquals(0, server.requestCount)
    }

    @Test fun searchReportsProgress() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"s1"}"""))
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"isComplete":true}"""))
        server.enqueue(MockResponse().setResponseCode(200).setBody(
            """[{"username":"u","hasFreeUploadSlot":true,"uploadSpeed":1,"files":[{"filename":"a\\b.mp3","size":10}]}]"""))
        val seen = mutableListOf<Int>()
        val res = client.search(host(), "k", "b", onProgress = { seen += it }, pollDelayMs = 0L)
        assertEquals(1, res.getOrThrow().size)
        assertEquals(listOf(1), seen)
    }
}
