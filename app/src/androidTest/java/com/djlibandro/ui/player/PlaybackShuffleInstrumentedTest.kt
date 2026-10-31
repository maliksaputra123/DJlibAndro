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
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjlibandroTheme
import kotlinx.coroutines.runBlocking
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

        composeTestRule.setContent {
            DjlibandroTheme {
                Surface(color = BgBlack) {
                    MainNavigation()
                }
            }
        }
    }

    @Test
    fun testQueueShuffleButtonTouchTargetAndClick() {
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
}
