package com.djlibandro.player

import android.content.Context
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.DjLibAndroApplication
import com.djlibandro.data.db.entity.TrackEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AudioPreviewPlayerTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var context: Context
    private lateinit var player: AudioPreviewPlayer

    private val sampleTrack = TrackEntity(
        id = 1L,
        scTrackId = 123456L,
        title = "Summer Vibes",
        artist = "DJ Malik",
        artworkUrl = "https://example.com/artwork.jpg",
        permalinkUrl = "https://soundcloud.com/djmalik/summer-vibes",
        durationMs = 180000L,
        state = "inbox",
        addedAt = 1000L,
        stateChangedAt = 1000L
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        player = AudioPreviewPlayer(context)
    }

    @After
    fun tearDown() {
        player.release()
        testDispatcher.scheduler.advanceUntilIdle()
        ShadowLooper.idleMainLooper()
        Dispatchers.resetMain()
    }

    @Test
    fun ensureSession_createsSessionBeforeFirstPlay() {
        assertNull("mediaSession must initially be null before first play", player.mediaSession)
        val session1 = player.ensureSession()
        assertNotNull("ensureSession() must return a non-null MediaSession", session1)
        val session2 = player.ensureSession()
        assertSame("Subsequent calls to ensureSession() must return the same instance", session1, session2)
        player.release()
        ShadowLooper.idleMainLooper()
        assertNull("mediaSession must be null after release()", player.mediaSession)
    }

    @Test
    fun testInitialPlayerState() {
        val state = player.playerState.value
        assertNull(state.currentTrack)
        assertFalse(state.isPlaying)
        assertFalse(state.isBuffering)
        assertEquals(0L, state.currentPositionMs)
        assertEquals(0L, state.durationMs)
        assertNull(state.errorMessage)
    }

    @Test
    fun testPlayPreviewWithBlankUrlSetsErrorMessage() {
        player.playPreview(sampleTrack, "")

        val state = player.playerState.value
        assertEquals(sampleTrack, state.currentTrack)
        assertFalse(state.isPlaying)
        assertFalse(state.isBuffering)
        assertEquals("Preview unavailable", state.errorMessage)
    }

    @Test
    fun testSeekToUpdatesPosition() {
        player.seekTo(45000L)
        assertEquals(45000L, player.playerState.value.currentPositionMs)
    }

    @Test
    fun testSeekToMultipleRapidUpdates() {
        player.seekTo(10000L)
        assertEquals(10000L, player.playerState.value.currentPositionMs)
        player.seekTo(65000L)
        assertEquals(65000L, player.playerState.value.currentPositionMs)
        player.seekTo(120000L)
        assertEquals(120000L, player.playerState.value.currentPositionMs)
    }

    @Test
    fun testNavigationCallbacksTrigger() {
        var nextCalled = false
        var previousCalled = false

        player.setNavigationCallbacks(
            onNext = { nextCalled = true },
            onPrevious = { previousCalled = true }
        )

        player.playNext()
        assertTrue("playNext should trigger onNext callback", nextCalled)

        player.playPrevious()
        assertTrue("playPrevious should trigger onPrevious callback", previousCalled)
    }

    @Test
    fun testDjForwardingPlayerCommandsAndRouting() {
        var nextCount = 0
        var prevCount = 0

        // Use a mock/stub Player to verify DjForwardingPlayer
        val fakeBasePlayer = ExoPlayerStub()
        val forwardingPlayer = DjForwardingPlayer(
            player = fakeBasePlayer,
            onNext = { nextCount++ },
            onPrevious = { prevCount++ }
        )

        assertTrue(forwardingPlayer.isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT))
        assertTrue(forwardingPlayer.isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM))
        assertTrue(forwardingPlayer.isCommandAvailable(Player.COMMAND_SEEK_TO_PREVIOUS))
        assertTrue(forwardingPlayer.isCommandAvailable(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM))

        val commands = forwardingPlayer.availableCommands
        assertTrue(commands.contains(Player.COMMAND_SEEK_TO_NEXT))
        assertTrue(commands.contains(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM))
        assertTrue(commands.contains(Player.COMMAND_SEEK_TO_PREVIOUS))
        assertTrue(commands.contains(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM))

        assertTrue("hasNextMediaItem should be true for system/lockscreen controls", forwardingPlayer.hasNextMediaItem())
        assertTrue("hasPreviousMediaItem should be true for system/lockscreen controls", forwardingPlayer.hasPreviousMediaItem())

        forwardingPlayer.seekToNext()
        assertEquals(1, nextCount)

        forwardingPlayer.seekToNextMediaItem()
        assertEquals(2, nextCount)

        forwardingPlayer.seekToPrevious()
        assertEquals(1, prevCount)

        forwardingPlayer.seekToPreviousMediaItem()
        assertEquals(2, prevCount)
    }

    @Test
    fun testStopAndReleaseResetState() {
        player.seekTo(10000L)
        player.stop()

        val stateAfterStop = player.playerState.value
        assertNull(stateAfterStop.currentTrack)
        assertFalse(stateAfterStop.isPlaying)
        assertEquals(0L, stateAfterStop.currentPositionMs)

        player.release()
        val stateAfterRelease = player.playerState.value
        assertNull(stateAfterRelease.currentTrack)
        assertFalse(stateAfterRelease.isPlaying)
    }

    @Test
    fun testPlaybackServiceLifecycle() {
        val controller = Robolectric.buildService(PlaybackService::class.java)
        val service = controller.create().startCommand(0, 0).get()
        assertNotNull(service)
        controller.destroy()
        (context as? DjLibAndroApplication)?.container?.audioPreviewPlayer?.release()
    }

    @Test
    fun testPlayPreviewBlankUrlStopsExistingPlayback() {
        player.seekTo(30000L)
        assertEquals(30000L, player.playerState.value.currentPositionMs)

        player.playPreview(sampleTrack, "")
        val state = player.playerState.value
        assertEquals("Preview unavailable", state.errorMessage)
        assertFalse(state.isPlaying)
        assertFalse(state.isBuffering)
        assertEquals(sampleTrack, state.currentTrack)
    }

    @Test
    fun testTogglePlayPauseClearsErrorMessage() {
        player.playPreview(sampleTrack, "")
        assertEquals("Preview unavailable", player.playerState.value.errorMessage)

        player.togglePlayPause()
        assertNull(player.playerState.value.errorMessage)
    }

    @Test
    fun testPlayPreviewBlankUrlInvokesErrorCallback() {
        val reported = mutableListOf<Long>()
        player.setPlaybackLifecycleCallbacks(
            onReady = {},
            onError = { track -> reported.add(track.id) }
        )

        player.playPreview(sampleTrack, "")

        assertEquals(listOf(sampleTrack.id), reported)
        assertEquals("Preview unavailable", player.playerState.value.errorMessage)
    }

    /**
     * Minimal Player stub to test DjForwardingPlayer isolation without native audio codecs.
     */
    private class ExoPlayerStub : Player by createDummyPlayer()

    companion object {
        private fun createDummyPlayer(): Player {
            return java.lang.reflect.Proxy.newProxyInstance(
                Player::class.java.classLoader,
                arrayOf(Player::class.java)
            ) { _, method, _ ->
                when (method.name) {
                    "getAvailableCommands" -> Player.Commands.Builder().build()
                    "isCommandAvailable" -> false
                    "hashCode" -> 1
                    "equals" -> false
                    "toString" -> "ExoPlayerStub"
                    else -> null
                }
            } as Player
        }
    }
}
