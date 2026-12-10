package com.djlibandro.ui.player

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.player.PlayerState
import com.djlibandro.ui.components.ExpandablePlayer
import com.djlibandro.ui.theme.DjlibandroTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Verifies that the Shuffle toggle button in Full Player is present, displayed,
 * >= 48dp touch target, and strictly inside screen bounds on both Poco X8 Pro
 * (390x848 dp) and Samsung J7 Prime (360x640 dp). Does not touch Room DB so it
 * safely runs on both physical devices and emulators.
 */
class ExpandablePlayerShuffleVisibilityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun assertShuffleVisibleAndInBounds(widthDp: Dp, heightDp: Dp) {
        var shuffleEnabled by mutableStateOf(false)
        val dummyTrack = TrackEntity(
            id = 777L,
            scTrackId = 777L,
            title = "Shuffle Bounds Check Track",
            artist = "Test Artist",
            permalinkUrl = "https://soundcloud.com/test/bounds",
            durationMs = 240_000L,
            state = "inbox",
            addedAt = 1_700_000_000_000L,
            stateChangedAt = 1_700_000_000_000L
        )

        composeRule.setContent {
            DjlibandroTheme {
                Box(modifier = Modifier.size(width = widthDp, height = heightDp)) {
                    ExpandablePlayer(
                        playerState = PlayerState(
                            currentTrack = dummyTrack,
                            isPlaying = true,
                            durationMs = 240_000L
                        ),
                        onTogglePlayPause = {},
                        onNextClick = {},
                        onPreviousClick = {},
                        onSeekTo = {},
                        isShuffleEnabled = shuffleEnabled,
                        onToggleShuffle = { shuffleEnabled = !shuffleEnabled }
                    )
                }
            }
        }

        // Tap mini player to expand to full player
        composeRule.onNodeWithText("Shuffle Bounds Check Track").performClick()
        composeRule.waitForIdle()

        val shuffleNode = composeRule.onNodeWithContentDescription("Shuffle off")
        shuffleNode.assertIsDisplayed()
        shuffleNode.assertWidthIsAtLeast(48.dp)
        shuffleNode.assertHeightIsAtLeast(48.dp)

        val bounds = shuffleNode.getUnclippedBoundsInRoot()
        assertTrue("Shuffle left (${bounds.left}) must be >= 0.dp", bounds.left >= 0.dp)
        assertTrue("Shuffle right (${bounds.right}) must be <= $widthDp", bounds.right <= widthDp)
        assertTrue("Shuffle top (${bounds.top}) must be >= 0.dp", bounds.top >= 0.dp)
        assertTrue("Shuffle bottom (${bounds.bottom}) must be <= $heightDp", bounds.bottom <= heightDp)

        // Tap Shuffle and verify state toggles to "Shuffle on"
        shuffleNode.performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Shuffle on").assertIsDisplayed()
    }

    @Test
    fun shuffleButton_visibleAndWithinBounds_onPocoX8Pro_390x848dp() {
        assertShuffleVisibleAndInBounds(widthDp = 390.dp, heightDp = 848.dp)
    }

    @Test
    fun shuffleButton_visibleAndWithinBounds_onJ7Prime_360x640dp() {
        assertShuffleVisibleAndInBounds(widthDp = 360.dp, heightDp = 640.dp)
    }
}
