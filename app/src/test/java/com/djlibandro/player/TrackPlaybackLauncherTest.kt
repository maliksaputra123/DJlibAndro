package com.djlibandro.player

import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.StreamResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class TrackPlaybackLauncherTest {

    private class FakeAudioPlayer : AudioPlayer {
        val _state = MutableStateFlow(PlayerState())
        override val playerState: StateFlow<PlayerState> = _state.asStateFlow()

        val playedTracks = mutableListOf<TrackEntity>()
        var togglePlayPauseCount = 0

        override fun playPreview(track: TrackEntity, streamUrl: String, isSnippet: Boolean, snippetNotice: String?) {
            playedTracks.add(track)
            _state.value = _state.value.copy(currentTrack = track, isPlaying = true)
        }

        override fun togglePlayPause() {
            togglePlayPauseCount++
        }

        override fun playError(track: TrackEntity, errorMessage: String) {}
        override fun seekTo(positionMs: Long) {}
        override fun stop() {}
        override fun release() {}
    }

    private fun createTrack(id: Long, scTrackId: Long, title: String): TrackEntity {
        return TrackEntity(
            id = id,
            scTrackId = scTrackId,
            title = title,
            artist = "Artist",
            artworkUrl = null,
            durationMs = 120_000L,
            permalinkUrl = "https://soundcloud.com/artist/$title",
            state = "inbox",
            addedAt = 1000L,
            stateChangedAt = 1000L
        )
    }

    @Test
    fun tapCurrentTrack_togglesPlayPauseWithoutResolving() = runBlocking {
        val resolveCalls = AtomicInteger(0)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                resolveCalls.incrementAndGet()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val streamResolver = StreamResolver(scClient)
        val player = FakeAudioPlayer()

        val trackA = createTrack(1L, 1001L, "TrackA")
        player._state.value = player._state.value.copy(currentTrack = trackA, isPlaying = true)

        val launcher = TrackPlaybackLauncher(player, streamResolver, CoroutineScope(Dispatchers.IO), Dispatchers.IO)
        launcher.play(trackA)

        assertEquals("Should call togglePlayPause when tapping the currently playing track", 1, player.togglePlayPauseCount)
        assertEquals("Should not make any network resolve requests", 0, resolveCalls.get())
        assertTrue("No new track should be played", player.playedTracks.isEmpty())
    }

    @Test
    fun tapABeforeAFinishesResolve_onlyBEntersPlayerPlayPreview() = runBlocking {
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                if (url.contains("1001")) {
                    // Track A: delayed resolution
                    Thread.sleep(150)
                }
                val json = """
                    {
                        "id": 1,
                        "title": "Title",
                        "media": {
                            "transcodings": [
                                {
                                    "url": "https://api-v2.soundcloud.com/media/stream",
                                    "format": {"protocol": "progressive", "mime_type": "audio/mpeg"},
                                    "duration": 120000,
                                    "snipped": false
                                }
                            ]
                        }
                    }
                """.trimIndent()
                if (url.contains("/media/stream")) {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""{"url": "https://cf-media.soundcloud.com/preview.mp3"}""".toResponseBody("application/json".toMediaType()))
                        .build()
                } else {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(json.toResponseBody("application/json".toMediaType()))
                        .build()
                }
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val streamResolver = StreamResolver(scClient)
        val player = FakeAudioPlayer()

        val trackA = createTrack(1L, 1001L, "TrackA")
        val trackB = createTrack(2L, 1002L, "TrackB")

        val launcher = TrackPlaybackLauncher(player, streamResolver, CoroutineScope(Dispatchers.IO), Dispatchers.IO)

        // Rapid tap: tap A, then immediately tap B
        launcher.play(trackA)
        delay(20)
        launcher.play(trackB)

        // Wait for resolution to complete
        delay(350)

        assertEquals("Only 1 track should have entered playPreview", 1, player.playedTracks.size)
        assertEquals("Only track B should have entered playPreview", trackB.id, player.playedTracks.first().id)
    }
}
