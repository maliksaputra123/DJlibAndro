package com.djlibandro.data.soundcloud

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class SoundCloudClientRobustnessTest {

    @Test
    fun coroutineCancellation_cancelsCall() = runBlocking {
        val callCancelled = AtomicBoolean(false)
        val requestStartedLatch = CountDownLatch(1)
        val interceptorDoneLatch = CountDownLatch(1)

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requestStartedLatch.countDown()
                val call = chain.call()
                val deadline = System.currentTimeMillis() + 3000
                while (!call.isCanceled() && System.currentTimeMillis() < deadline) {
                    try {
                        Thread.sleep(20)
                    } catch (_: InterruptedException) {
                        break
                    }
                }
                if (call.isCanceled()) {
                    callCancelled.set(true)
                }
                interceptorDoneLatch.countDown()
                throw IOException("Canceled")
            }
            .build()

        val scClient = SoundCloudClient(client = client, initialClientId = "test_client")
        val job = launch(Dispatchers.IO) {
            try {
                scClient.resolve("https://soundcloud.com/test")
            } catch (_: Exception) {
            }
        }

        assertTrue(requestStartedLatch.await(5, TimeUnit.SECONDS))
        job.cancel()
        withTimeout(30_000) {
            job.join()
        }

        assertTrue("Interceptor must finish", interceptorDoneLatch.await(5, TimeUnit.SECONDS))
        assertTrue("OkHttp call must be cancelled on coroutine cancellation", callCancelled.get())
    }

    @Test
    fun savedClientId_isUsedWithoutWebScraping() = runBlocking {
        var webScrapingCalled = false
        var apiCalledWithClientId: String? = null

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                if (url.contains("soundcloud.com") && !url.contains("api-v2.soundcloud.com")) {
                    webScrapingCalled = true
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("<html></html>".toResponseBody("text/html".toMediaType()))
                        .build()
                } else {
                    apiCalledWithClientId = chain.request().url.queryParameter("client_id")
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""{"kind":"user","id":123,"username":"test"}""".toResponseBody("application/json".toMediaType()))
                        .build()
                }
            }
            .build()

        var storedClientId: String? = "saved_client_xyz"
        val scClient = SoundCloudClient(
            client = client,
            initialClientId = null,
            loadClientId = { storedClientId },
            saveClientId = { id -> storedClientId = id }
        )

        val resolved = scClient.resolve("https://soundcloud.com/test")
        assertEquals(123L, resolved.id)
        assertFalse("Web scraping should NOT be called when client_id is loaded from storage", webScrapingCalled)
        assertEquals("saved_client_xyz", apiCalledWithClientId)
    }

    @Test
    fun on401_storedClientIdIsClearedAndRefreshed() = runBlocking {
        var callCount = 0
        var storedClientId: String? = "old_expired_id"
        val newValidClientId = "newextractedclientid123456789012" // Exactly 32 alphanumeric chars

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                if (url.contains("soundcloud.com") && !url.contains("api-v2.soundcloud.com")) {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""<html><script src="https://a-v2.sndcdn.com/assets/app.js"></script></html>""".toResponseBody("text/html".toMediaType()))
                        .build()
                } else if (url.contains("app.js")) {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""client_id="$newValidClientId"""".toResponseBody("application/javascript".toMediaType()))
                        .build()
                } else {
                    callCount++
                    val cid = chain.request().url.queryParameter("client_id")
                    if (cid == "old_expired_id") {
                        Response.Builder()
                            .request(chain.request())
                            .protocol(Protocol.HTTP_1_1)
                            .code(401)
                            .message("Unauthorized")
                            .body("{}".toResponseBody("application/json".toMediaType()))
                            .build()
                    } else {
                        Response.Builder()
                            .request(chain.request())
                            .protocol(Protocol.HTTP_1_1)
                            .code(200)
                            .message("OK")
                            .body("""{"kind":"user","id":456,"username":"test2"}""".toResponseBody("application/json".toMediaType()))
                            .build()
                    }
                }
            }
            .build()

        val scClient = SoundCloudClient(
            client = client,
            initialClientId = null,
            loadClientId = { storedClientId },
            saveClientId = { id -> storedClientId = id }
        )

        val resolved = scClient.resolve("https://soundcloud.com/test2")
        assertEquals(456L, resolved.id)
        assertEquals(2, callCount)
        assertEquals(newValidClientId, storedClientId)
    }

    @Test
    fun getStreamUrl_encodesTrackAuthorization() = runBlocking {
        var rawUrl: String? = null
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                rawUrl = chain.request().url.toString()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("""{"url":"https://stream.example.com/audio.mp3"}""".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val scClient = SoundCloudClient(client = client, initialClientId = "test_client")
        val streamUrl = scClient.getStreamUrl(
            transcodingUrl = "https://api-v2.soundcloud.com/media/test",
            trackAuth = "AQAAA G==/+"
        )
        assertNotNull(streamUrl)
        assertTrue("URL must contain URL-encoded track_authorization", rawUrl?.contains("AQAAA+G%3D%3D%2F%2B") == true || rawUrl?.contains("AQAAA%20G%3D%3D%2F%2B") == true)
    }
}
