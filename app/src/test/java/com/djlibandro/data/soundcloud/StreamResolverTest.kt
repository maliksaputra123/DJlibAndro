package com.djlibandro.data.soundcloud

import com.djlibandro.data.db.entity.TrackEntity
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class StreamResolverTest {

    private fun createMockClient(handler: (Request) -> Response): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain -> handler(chain.request()) }
            .build()
    }

    private fun jsonResponse(request: Request, json: String, code: Int = 200): Response {
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("OK")
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }

    private val baseTrack = TrackEntity(
        id = 1L,
        scTrackId = 12345L,
        title = "Test Track",
        artist = "Test Artist",
        permalinkUrl = "https://soundcloud.com/artist/test-track",
        durationMs = 180000L,
        state = "inbox",
        addedAt = 1000L,
        stateChangedAt = 1000L
    )

    @Test
    fun testShortTrackFull_resolvesSuccessfullyWithoutSnippetNotice() = runBlocking {
        val okClient = createMockClient { req ->
            val url = req.url.toString()
            if (url.contains("/tracks/12345")) {
                val json = """
                    {
                        "id": 12345,
                        "title": "Short Full Track",
                        "duration": 30000,
                        "media": {
                            "transcodings": [
                                {
                                    "url": "https://api-v2.soundcloud.com/media/stream/progressive",
                                    "format": {
                                        "protocol": "progressive",
                                        "mime_type": "audio/mpeg"
                                    }
                                }
                            ]
                        }
                    }
                """.trimIndent()
                jsonResponse(req, json)
            } else if (url.contains("/media/stream/progressive")) {
                jsonResponse(req, """{"url": "https://cf-media.sndcdn.com/short.mp3"}""")
            } else {
                jsonResponse(req, "{}", 404)
            }
        }

        val client = SoundCloudClient(client = okClient, initialClientId = "mock_client_id")
        val resolver = StreamResolver(client)

        val shortTrack = baseTrack.copy(durationMs = 30000L)
        val result = resolver.resolveStream(shortTrack)

        assertTrue(result is StreamResolutionResult.Success)
        val success = result as StreamResolutionResult.Success
        assertEquals("https://cf-media.sndcdn.com/short.mp3", success.streamUrl)
        assertFalse(success.isSnippet)
        assertEquals(null, success.snippetNotice)
    }

    @Test
    fun testProgressiveStream_resolvesSuccessfullyWithTrackAuth() = runBlocking {
        var capturedStreamReqUrl: String? = null
        val okClient = createMockClient { req ->
            val url = req.url.toString()
            if (url.contains("/tracks/12345")) {
                val json = """
                    {
                        "id": 12345,
                        "title": "Test Track",
                        "duration": 180000,
                        "track_authorization": "auth_token_xyz",
                        "media": {
                            "transcodings": [
                                {
                                    "url": "https://api-v2.soundcloud.com/media/stream/progressive",
                                    "format": {
                                        "protocol": "progressive",
                                        "mime_type": "audio/mpeg"
                                    }
                                }
                            ]
                        }
                    }
                """.trimIndent()
                jsonResponse(req, json)
            } else if (url.contains("/media/stream/progressive")) {
                capturedStreamReqUrl = url
                val json = """
                    {
                        "url": "https://cf-media.sndcdn.com/stream.mp3"
                    }
                """.trimIndent()
                jsonResponse(req, json)
            } else {
                jsonResponse(req, "{}", 404)
            }
        }

        val client = SoundCloudClient(client = okClient, initialClientId = "mock_id")
        val resolver = StreamResolver(client)

        val result = resolver.resolveStream(baseTrack)
        assertTrue(result is StreamResolutionResult.Success)
        val success = result as StreamResolutionResult.Success
        assertEquals("https://cf-media.sndcdn.com/stream.mp3", success.streamUrl)
        assertTrue(success.isProgressive)
        assertFalse(success.isHls)
        assertEquals("audio/mpeg", success.mimeType)

        // Verify track_authorization was passed in transcoding stream request
        val streamReqUrl = checkNotNull(capturedStreamReqUrl)
        assertTrue(streamReqUrl.contains("client_id=mock_id"))
        assertTrue(streamReqUrl.contains("track_authorization=auth_token_xyz"))
    }

    @Test
    fun testHlsStream_resolvesSuccessfully() = runBlocking {
        val okClient = createMockClient { req ->
            val url = req.url.toString()
            if (url.contains("/tracks/12345")) {
                val json = """
                    {
                        "id": 12345,
                        "title": "HLS Only Track",
                        "duration": 200000,
                        "media": {
                            "transcodings": [
                                {
                                    "url": "https://api-v2.soundcloud.com/media/stream/hls",
                                    "format": {
                                        "protocol": "hls",
                                        "mime_type": "audio/mp4; codecs=\"mp4a.40.2\""
                                    }
                                }
                            ]
                        }
                    }
                """.trimIndent()
                jsonResponse(req, json)
            } else if (url.contains("/media/stream/hls")) {
                val json = """
                    {
                        "url": "https://playback.media-streaming.soundcloud.cloud/playlist.m3u8"
                    }
                """.trimIndent()
                jsonResponse(req, json)
            } else {
                jsonResponse(req, "{}", 404)
            }
        }

        val client = SoundCloudClient(client = okClient, initialClientId = "mock_id")
        val resolver = StreamResolver(client)

        val result = resolver.resolveStream(baseTrack)
        assertTrue(result is StreamResolutionResult.Success)
        val success = result as StreamResolutionResult.Success
        assertEquals("https://playback.media-streaming.soundcloud.cloud/playlist.m3u8", success.streamUrl)
        assertFalse(success.isProgressive)
        assertTrue(success.isHls)
    }

    @Test
    fun testSnippetTranscoding_resolvesAsNormalStreamWithoutNotice() = runBlocking {
        val okClient = createMockClient { req ->
            val url = req.url.toString()
            if (url.contains("/tracks/12345")) {
                val json = """
                    {
                        "id": 12345,
                        "title": "Snipped Track",
                        "duration": 180000,
                        "media": {
                            "transcodings": [
                                {
                                    "url": "https://api-v2.soundcloud.com/media/stream/snipped",
                                    "snipped": true,
                                    "format": {
                                        "protocol": "progressive",
                                        "mime_type": "audio/mpeg"
                                    }
                                }
                            ]
                        }
                    }
                """.trimIndent()
                jsonResponse(req, json)
            } else if (url.contains("/media/stream/snipped")) {
                jsonResponse(req, """{"url": "https://cf-media.sndcdn.com/snippet.mp3"}""")
            } else {
                jsonResponse(req, "{}", 404)
            }
        }

        val client = SoundCloudClient(client = okClient, initialClientId = "mock_id")
        val resolver = StreamResolver(client)

        val result = resolver.resolveStream(baseTrack)
        assertTrue(result is StreamResolutionResult.Success)
        val success = result as StreamResolutionResult.Success
        assertEquals("https://cf-media.sndcdn.com/snippet.mp3", success.streamUrl)
        assertFalse(success.isSnippet)
        assertNull(success.snippetNotice)
    }

    @Test
    fun testNoTranscodings_returnsNotStreamable() = runBlocking {
        val okClient = createMockClient { req ->
            val json = """
                {
                    "id": 12345,
                    "title": "No Stream Track",
                    "duration": 180000,
                    "media": {
                        "transcodings": []
                    }
                }
            """.trimIndent()
            jsonResponse(req, json)
        }

        val client = SoundCloudClient(client = okClient, initialClientId = "mock_id")
        val resolver = StreamResolver(client)

        val result = resolver.resolveStream(baseTrack)
        assertTrue(result is StreamResolutionResult.NotStreamable)
    }

    @Test
    fun testNetworkFailure_returnsNetworkError() = runBlocking {
        val okClient = createMockClient { req ->
            jsonResponse(req, "Service Unavailable", 503)
        }

        val client = SoundCloudClient(client = okClient, initialClientId = "mock_id")
        val resolver = StreamResolver(client)

        val result = resolver.resolveStream(baseTrack)
        assertTrue(result is StreamResolutionResult.NetworkError)
    }

    @Test
    fun testStreamUrlNetworkFailure_returnsNetworkError() = runBlocking {
        val okClient = createMockClient { req ->
            val url = req.url.toString()
            if (url.contains("/tracks/12345")) {
                val json = """
                    {
                        "id": 12345,
                        "title": "Test Track",
                        "duration": 180000,
                        "media": {
                            "transcodings": [
                                {
                                    "url": "https://api-v2.soundcloud.com/media/stream/progressive",
                                    "format": {
                                        "protocol": "progressive",
                                        "mime_type": "audio/mpeg"
                                    }
                                }
                            ]
                        }
                    }
                """.trimIndent()
                jsonResponse(req, json)
            } else if (url.contains("/media/stream/progressive")) {
                jsonResponse(req, "Internal Server Error", 500)
            } else {
                jsonResponse(req, "{}", 404)
            }
        }

        val client = SoundCloudClient(client = okClient, initialClientId = "mock_id")
        val resolver = StreamResolver(client)

        val result = resolver.resolveStream(baseTrack)
        assertTrue(result is StreamResolutionResult.NetworkError)
    }

    @Test
    fun testFallbackResolve_passesTrackAuthorizationAndResolvesSuccessfully() = runBlocking {
        var capturedStreamUrl: String? = null
        val okClient = createMockClient { req ->
            val url = req.url.toString()
            if (url.contains("/tracks/12345")) {
                jsonResponse(req, "Not found", 404)
            } else if (url.contains("/resolve")) {
                val json = """
                    {
                        "kind": "track",
                        "id": 12345,
                        "title": "Fallback Track",
                        "track_authorization": "auth_fallback_999",
                        "media": {
                            "transcodings": [
                                {
                                    "url": "https://api-v2.soundcloud.com/media/stream/progressive",
                                    "format": {
                                        "protocol": "progressive",
                                        "mime_type": "audio/mpeg"
                                    }
                                }
                            ]
                        }
                    }
                """.trimIndent()
                jsonResponse(req, json)
            } else if (url.contains("/media/stream/progressive")) {
                capturedStreamUrl = url
                jsonResponse(req, """{"url": "https://cf-media.sndcdn.com/fallback.mp3"}""")
            } else {
                jsonResponse(req, "{}", 404)
            }
        }

        val client = SoundCloudClient(client = okClient, initialClientId = "mock_client")
        val resolver = StreamResolver(client)

        val result = resolver.resolveStream(baseTrack)
        assertTrue(result is StreamResolutionResult.Success)
        val success = result as StreamResolutionResult.Success
        assertEquals("https://cf-media.sndcdn.com/fallback.mp3", success.streamUrl)
        assertNotNull(capturedStreamUrl)
        assertTrue(capturedStreamUrl!!.contains("track_authorization=auth_fallback_999"))
    }
}
