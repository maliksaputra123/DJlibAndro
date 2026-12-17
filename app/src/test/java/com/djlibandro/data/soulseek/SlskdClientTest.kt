package com.djlibandro.data.soulseek

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import java.net.InetAddress
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SlskdClientTest {

    private lateinit var server: MockWebServer

    @Before
    fun setup() {
        server = MockWebServer()
        server.start(InetAddress.getByName("127.0.0.1"), 0)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun privateHostValidationRejectsPublicInternetHosts() {
        assertTrue(EncryptedSoulseekTokenStore.isAllowedPrivateHostUrl("http://192.168.0.103:5030"))
        assertTrue(EncryptedSoulseekTokenStore.isAllowedPrivateHostUrl("http://127.0.0.1:5030"))
        assertTrue(EncryptedSoulseekTokenStore.isAllowedPrivateHostUrl("http://100.64.1.5:5030"))
        assertFalse(EncryptedSoulseekTokenStore.isAllowedPrivateHostUrl("https://evil.example.com:5030"))
        assertFalse(EncryptedSoulseekTokenStore.isAllowedPrivateHostUrl("http://8.8.8.8:5030"))
    }

    @Test
    fun searchParsesSupportedAudioAndSortsFreeSlotFirst() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"search-1"}"""))
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                [
                  {
                    "username": "peer_slow",
                    "hasFreeUploadSlot": false,
                    "uploadSpeed": 100000,
                    "files": [
                      {"filename": "music\\track.mp3", "size": 5000000, "bitRate": 320},
                      {"filename": "music\\cover.jpg", "size": 50000}
                    ]
                  },
                  {
                    "username": "peer_fast",
                    "hasFreeUploadSlot": true,
                    "uploadSpeed": 900000,
                    "files": [
                      {"filename": "music\\Fisher - Losing It.flac", "size": 25000000, "bitRate": 1000}
                    ]
                  }
                ]
                """.trimIndent()
            )
        )

        val client = SlskdClient()
        val res = client.search(
            hostUrl = "http://127.0.0.1:${server.port}",
            apiKey = "secret-test-key",
            query = "Fisher Losing It",
            pollRounds = 1,
            pollDelayMs = 0L
        )
        assertTrue("Expected success, got ${res.exceptionOrNull()}", res.isSuccess)
        val list = res.getOrThrow()
        assertEquals(2, list.size)
        assertEquals("peer_fast", list[0].username)
        assertEquals("Fisher - Losing It.flac", list[0].displayName)
        assertEquals("flac", list[0].extension)
        assertTrue(list[0].hasFreeUploadSlot)
    }

    @Test
    fun searchKeepsPollingUntilSlowAnswersArrive() = runBlocking {
        // P8: a rarer song had 0 answers after 6 s but 34 after ~15 s.
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"search-2"}"""))
        repeat(4) {
            server.enqueue(MockResponse().setResponseCode(200).setBody("""{"isComplete":false}"""))
            server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
        }
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"isComplete":true}"""))
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """[{"username":"peer","hasFreeUploadSlot":true,"uploadSpeed":1,
                   "files":[{"filename":"cc\\Kevin MacLeod - Monkeys Spinning Monkeys.mp3","size":1}]}]"""
            )
        )

        val res = SlskdClient().search(
            hostUrl = "http://127.0.0.1:${server.port}",
            apiKey = "secret-test-key",
            query = "kevin macleod",
            pollDelayMs = 0L
        )
        assertEquals(1, res.getOrThrow().size)
        assertEquals(11, server.requestCount) // start + 5 x (state + answers), stops when complete
    }
}
