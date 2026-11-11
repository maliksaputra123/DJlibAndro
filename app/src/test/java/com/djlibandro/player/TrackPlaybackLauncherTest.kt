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

    @Test
    fun tapErroredTrack_retriesResolutionInsteadOfTogglePlayPause() = runBlocking {
        val resolveCalls = AtomicInteger(0)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                resolveCalls.incrementAndGet()
                val url = chain.request().url.toString()
                if (url.contains("/media/stream")) {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""{"url": "https://cf-media.soundcloud.com/recovered.mp3"}""".toResponseBody("application/json".toMediaType()))
                        .build()
                } else {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""{"id":1001,"title":"Recovered","media":{"transcodings":[{"url":"https://api-v2.soundcloud.com/media/stream","format":{"protocol":"progressive","mime_type":"audio/mpeg"},"duration":120000,"snipped":false}]}}""".toResponseBody("application/json".toMediaType()))
                        .build()
                }
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val streamResolver = StreamResolver(scClient)
        val player = FakeAudioPlayer()

        val trackA = createTrack(1L, 1001L, "TrackA")
        player._state.value = PlayerState(
            currentTrack = trackA,
            isPlaying = false,
            errorMessage = "Can't play this track right now"
        )

        val launcher = TrackPlaybackLauncher(player, streamResolver, CoroutineScope(Dispatchers.IO), Dispatchers.IO)
        launcher.play(trackA)
        delay(250)

        assertEquals("Should NOT call togglePlayPause on an errored track", 0, player.togglePlayPauseCount)
        assertTrue("Should resolve stream again on retry", resolveCalls.get() >= 1)
        assertEquals(listOf(trackA.id), player.playedTracks.map { it.id })
    }

    @Test
    fun consecutiveFailures_autoSkipsThenStopsAfterThree() = runBlocking {
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                if (url.contains("1004") || url.contains("stream-ok")) {
                    val body = if (url.contains("/media/stream")) {
                        """{"url": "https://cf-media.soundcloud.com/ok.mp3"}"""
                    } else {
                        """{"id":1004,"title":"T4","media":{"transcodings":[{"url":"https://api-v2.soundcloud.com/media/stream-ok","format":{"protocol":"progressive","mime_type":"audio/mpeg"},"duration":120000,"snipped":false}]}}"""
                    }
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(body.toResponseBody("application/json".toMediaType()))
                        .build()
                } else {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""{"id":999,"title":"Unplayable","media":{"transcodings":[]}}""".toResponseBody("application/json".toMediaType()))
                        .build()
                }
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val streamResolver = StreamResolver(scClient)
        val errorsRecorded = mutableListOf<Pair<Long, String>>()
        val player = object : AudioPlayer {
            val _state = MutableStateFlow(PlayerState())
            override val playerState: StateFlow<PlayerState> = _state.asStateFlow()
            val playedTracks = mutableListOf<TrackEntity>()
            override fun playPreview(track: TrackEntity, streamUrl: String, isSnippet: Boolean, snippetNotice: String?) {
                playedTracks.add(track)
                _state.value = PlayerState(currentTrack = track, isPlaying = true)
            }
            override fun playError(track: TrackEntity, errorMessage: String) {
                errorsRecorded.add(track.id to errorMessage)
                _state.value = PlayerState(currentTrack = track, isPlaying = false, errorMessage = errorMessage)
            }
            override fun togglePlayPause() {}
            override fun seekTo(positionMs: Long) {}
            override fun stop() {}
            override fun release() {}
        }

        val tracks = listOf(
            createTrack(1L, 1001L, "Bad1"),
            createTrack(2L, 1002L, "Bad2"),
            createTrack(3L, 1003L, "Bad3"),
            createTrack(4L, 1004L, "Good4")
        )
        val controller = PlaybackController()
        controller.setContext(PlaybackContextType.QUEUE, tracks.map { it.id }, tracks[0].id)

        val scope = CoroutineScope(Dispatchers.IO)
        lateinit var launcher: TrackPlaybackLauncher
        launcher = TrackPlaybackLauncher(
            player = player,
            streamResolver = streamResolver,
            scope = scope,
            ioDispatcher = Dispatchers.IO,
            playbackController = controller,
            onAutoAdvance = {
                val currId = player.playerState.value.currentTrack?.id
                val nextId = controller.nextId(currId)
                val nextTrack = tracks.firstOrNull { it.id == nextId }
                if (nextTrack != null) {
                    launcher.play(nextTrack, resetFailures = false)
                }
            },
            autoSkipDelayMs = 10L,
            resolveCannotPlayMessage = { "Can't play this track right now" },
            resolveFailureLimitMessage = { "Stopped after 3 unavailable tracks" }
        )

        launcher.play(tracks[0])
        delay(500)

        assertTrue("Good4 must NOT be played after 3 consecutive failures", player.playedTracks.isEmpty())
        assertEquals(listOf(1L, 2L, 3L), errorsRecorded.map { it.first }.distinct())
        assertEquals("Stopped after 3 unavailable tracks", player.playerState.value.errorMessage)
        assertEquals(3L, player.playerState.value.currentTrack?.id)
    }

    @Test
    fun twoFailuresFollowedByGoodTrack_autoSkipsToGoodTrackAndPlaysIt() = runBlocking {
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                if (url.contains("1003") || url.contains("stream-ok3")) {
                    val body = if (url.contains("/media/stream")) {
                        """{"url": "https://cf-media.soundcloud.com/ok3.mp3"}"""
                    } else {
                        """{"id":1003,"title":"T3","media":{"transcodings":[{"url":"https://api-v2.soundcloud.com/media/stream-ok3","format":{"protocol":"progressive","mime_type":"audio/mpeg"},"duration":120000,"snipped":false}]}}"""
                    }
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(body.toResponseBody("application/json".toMediaType()))
                        .build()
                } else {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""{"id":999,"title":"Bad","media":{"transcodings":[]}}""".toResponseBody("application/json".toMediaType()))
                        .build()
                }
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val streamResolver = StreamResolver(scClient)
        val player = com.djlibandro.player.FakeAudioPlayer()
        val controller = PlaybackController()
        val tracks = listOf(
            createTrack(1L, 1001L, "Bad1"),
            createTrack(2L, 1002L, "Bad2"),
            createTrack(3L, 1003L, "Good3")
        )
        controller.setContext(PlaybackContextType.QUEUE, tracks.map { it.id }, tracks[0].id)
        player.setPlaybackLifecycleCallbacks(
            onReady = { controller.resetFailures() },
            onError = {}
        )

        val scope = CoroutineScope(Dispatchers.IO)
        lateinit var launcher: TrackPlaybackLauncher
        launcher = TrackPlaybackLauncher(
            player = player,
            streamResolver = streamResolver,
            scope = scope,
            ioDispatcher = Dispatchers.IO,
            playbackController = controller,
            onAutoAdvance = {
                val currId = player.playerState.value.currentTrack?.id
                val nextId = controller.nextId(currId)
                val nextTrack = tracks.firstOrNull { it.id == nextId }
                if (nextTrack != null) {
                    launcher.play(nextTrack, resetFailures = false)
                }
            },
            autoSkipDelayMs = 10L
        )

        launcher.play(tracks[0])
        delay(400)

        assertEquals(3L, player.playerState.value.currentTrack?.id)
        assertTrue(player.playerState.value.isPlaying)
        // Streak was reset by Good3's onReady callback, so 1 subsequent failure still skips
        assertTrue(controller.recordFailure())
    }
}
