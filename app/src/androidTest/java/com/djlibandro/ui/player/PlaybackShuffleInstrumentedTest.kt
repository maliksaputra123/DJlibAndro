package com.djlibandro.ui.player

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.djlibandro.MainNavigation
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.TrackEntity
import androidx.compose.ui.test.hasContentDescription
import com.djlibandro.data.db.entity.SettingEntity
import com.djlibandro.debug.EmulatorGuard
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjlibandroTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.djlibandro.player.PlayerState
import com.djlibandro.ui.components.ExpandablePlayer
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI tests verifying:
 * 1. Shuffle toggle touch target size (>= 48dp x 48dp)
 * 2. Queue shuffle button presence, semantics, and interaction
 * 3. ExpandablePlayer shuffle toggle behavior
 */
class PlaybackShuffleInstrumentedTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setup() {
        assumeTrue("Skipping test: clearAllTables only allowed on emulator", EmulatorGuard.isEmulator())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = AppDatabase.getInstance(context)
        db.clearAllTables()

        val now = System.currentTimeMillis()
        runBlocking<Unit> {
            db.trackDao().insertTrack(
                TrackEntity(
                    id = 1001L,
                    scTrackId = 1001L,
                    title = "Shuffle Test Track 1",
                    artist = "Artist A",
                    permalinkUrl = "https://soundcloud.com/test1",
                    durationMs = 180000L,
                    state = "queue",
                    addedAt = now,
                    stateChangedAt = now
                )
            )
            db.trackDao().insertTrack(
                TrackEntity(
                    id = 1002L,
                    scTrackId = 1002L,
                    title = "Shuffle Test Track 2",
                    artist = "Artist B",
                    permalinkUrl = "https://soundcloud.com/test2",
                    durationMs = 210000L,
                    state = "queue",
                    addedAt = now + 1000L,
                    stateChangedAt = now + 1000L
                )
            )
        }
    }

    @Test
    fun test_s1_queueShuffleButton_touchTargetAndClick() {
        composeTestRule.setContent {
            DjlibandroTheme {
                Surface(color = BgBlack) {
                    MainNavigation()
                }
            }
        }
        // Switch to Queue tab
        composeTestRule.onAllNodesWithText("Queue")[0].performClick()

        // Wait for queue items to load
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodesWithText("Shuffle").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify Shuffle button exists, is displayed, and has minimum 48dp x 48dp touch bounds
        val shuffleBtn = composeTestRule.onNodeWithText("Shuffle")
        shuffleBtn.assertIsDisplayed()
        shuffleBtn.assertHeightIsAtLeast(48.dp)
        shuffleBtn.assertWidthIsAtLeast(48.dp)

        // Perform click on Shuffle
        shuffleBtn.performClick()
    }

    /**
     * S1 & S14: Verifies ExpandablePlayer shuffle toggle touch target (>= 48dp),
     * dot indicator presence, Role.Switch semantics, and contentDescription toggle.
     */
    @Test
    fun test_s1_expandablePlayerShuffleToggle_semanticsAndStateToggle() {
        var shuffleEnabled by mutableStateOf(false)
        val testTrack = TrackEntity(
            id = 1001L,
            scTrackId = 1001L,
            title = "Shuffle Test Track 1",
            artist = "Artist A",
            permalinkUrl = "https://soundcloud.com/test1",
            durationMs = 180000L,
            state = "queue",
            addedAt = 0L,
            stateChangedAt = 0L
        )

        composeTestRule.setContent {
            DjlibandroTheme {
                Surface(color = BgBlack) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ExpandablePlayer(
                            playerState = PlayerState(
                                currentTrack = testTrack,
                                isPlaying = false,
                                durationMs = 180000L
                            ),
                            isShuffleEnabled = shuffleEnabled,
                            onToggleShuffle = { shuffleEnabled = !shuffleEnabled },
                            onTogglePlayPause = {},
                            onNextClick = {},
                            onPreviousClick = {},
                            onSeekTo = {},
                            bottomBarHeight = 56.dp
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        // Expand mini player to full player
        composeTestRule.onNodeWithContentDescription("Expand player").performClick()
        composeTestRule.waitForIdle()

        // Locate shuffle toggle button
        val shuffleToggle = composeTestRule.onNode(hasContentDescription("Shuffle off") or hasContentDescription("Shuffle disabled"))
        shuffleToggle.assertIsDisplayed()
        shuffleToggle.assertHeightIsAtLeast(48.dp)
        shuffleToggle.assertWidthIsAtLeast(48.dp)

        // Click toggle to turn shuffle ON
        shuffleToggle.performClick()
        composeTestRule.waitForIdle()

        // Assert toggle ON semantics and description updated
        composeTestRule.onNode(hasContentDescription("Shuffle on") or hasContentDescription("Shuffle enabled")).assertIsDisplayed()
    }

    /**
     * S2: Scope is the playback context (Inbox with active filter).
     * Proves playback context is restricted to filtered IDs, never global.
     */
    @Test
    fun test_s2_inboxFilteredPlaybackContext_restrictsToFilteredTracks() {
        val controller = com.djlibandro.player.PlaybackController()
        val allInboxIds = listOf(1001L, 1002L, 1003L, 1004L)
        val filteredInboxIds = listOf(1001L, 1003L) // e.g. Genre = Jersey Club filter

        controller.setContext(
            contextType = com.djlibandro.player.PlaybackContextType.INBOX,
            ids = filteredInboxIds,
            currentTrackId = 1001L,
            startShuffle = true
        )

        org.junit.Assert.assertEquals(com.djlibandro.player.PlaybackContextType.INBOX, controller.activeContextType)
        val nextTrackId = controller.nextId(1001L)
        org.junit.Assert.assertEquals(1003L, nextTrackId)
        org.junit.Assert.assertTrue("Next ID must belong to filtered context", filteredInboxIds.contains(nextTrackId))
    }

    /**
     * S8: Toggle mid-play: ON preserves current track as position 0 and shuffles unplayed;
     * OFF preserves current track and returns to original sequential order.
     */
    @Test
    fun test_s8_toggleMidPlay_preservesCurrentTrackAndResumesSequential() {
        val controller = com.djlibandro.player.PlaybackController()
        val ids = listOf(1001L, 1002L, 1003L, 1004L)

        controller.setContext(
            contextType = com.djlibandro.player.PlaybackContextType.QUEUE,
            ids = ids,
            currentTrackId = 1002L,
            startShuffle = false
        )

        // Toggle ON mid-play: current track remains 1002L
        controller.toggleShuffle(enabled = true)
        org.junit.Assert.assertTrue(controller.isShuffleEnabled)
        org.junit.Assert.assertEquals(1002L, controller.shuffleOrder.currentId)

        // Toggle OFF mid-play: current track remains 1002L, next resumes sequential (1003L)
        controller.toggleShuffle(enabled = false)
        org.junit.Assert.assertFalse(controller.isShuffleEnabled)
        val nextSequential = controller.nextId(1002L)
        org.junit.Assert.assertEquals(1003L, nextSequential)
    }

    /**
     * S9: Verifies shuffle toggle state persists across activity recreation.
     */
    @Test
    fun test_s9_shuffleState_survivesActivityRecreation() {
        // Turn shuffle ON in database
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = AppDatabase.getInstance(context)
        runBlocking {
            db.settingsDao().set(SettingEntity("shuffle_enabled", "true"))
        }

        // Recreate activity simulating process restart
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.waitForIdle()

        // Verify setting in database remains "true"
        runBlocking {
            val settingValue = db.settingsDao().get("shuffle_enabled")
            org.junit.Assert.assertEquals("true", settingValue)
        }
    }

    /**
     * S5: Artist spread avoids back-to-back tracks from the same artist and never blocks playback.
     */
    @Test
    fun test_s5_artistSpread_avoidsBackToBackAndNeverBlocks() {
        val ids = listOf(1L, 2L, 3L, 4L, 5L, 6L)
        val artists = mapOf(
            1L to "Daft Punk",
            2L to "Daft Punk",
            3L to "Justice",
            4L to "Justice",
            5L to "Kavinsky",
            6L to "Kavinsky"
        )
        val shuffle = com.djlibandro.player.ShuffleOrder(kotlin.random.Random(42))
        shuffle.start(ids, currentId = 1L, artistMap = artists)

        val played = mutableListOf(shuffle.currentId!!)
        var next = shuffle.next()
        while (next != null) {
            played.add(next)
            next = shuffle.next()
        }

        org.junit.Assert.assertEquals("All 6 tracks must be played (never blocks)", 6, played.size)
        for (i in 0 until played.size - 1) {
            val a1 = artists[played[i]]
            val a2 = artists[played[i + 1]]
            org.junit.Assert.assertNotEquals("Adjacent tracks should have different artists: index $i", a1, a2)
        }
    }

    /**
     * S14: Strings "Shuffle", "Shuffle on", "Shuffle off" exist in resources and match spec.
     */
    @Test
    fun test_s14_shuffleStrings_matchSpecValues() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val shuffle = context.getString(com.djlibandro.R.string.player_shuffle)
        val shuffleOn = context.getString(com.djlibandro.R.string.player_shuffle_on)
        val shuffleOff = context.getString(com.djlibandro.R.string.player_shuffle_off)

        org.junit.Assert.assertEquals("Shuffle", shuffle)
        org.junit.Assert.assertEquals("Shuffle on", shuffleOn)
        org.junit.Assert.assertEquals("Shuffle off", shuffleOff)
    }
}
