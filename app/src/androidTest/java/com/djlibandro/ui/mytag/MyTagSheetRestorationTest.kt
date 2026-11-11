package com.djlibandro.ui.mytag

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.djlibandro.debug.EmulatorGuard
import com.djlibandro.mytag.MyTagValues
import com.djlibandro.mytag.TrackTags
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjlibandroTheme
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test verifying B2 DoD: MyTagSheet preserves active wizard step and
 * working tag selections across saved-state restoration (e.g. configuration / rotation change).
 */
@RunWith(AndroidJUnit4::class)
class MyTagSheetRestorationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun myTagSheet_preservesStepAndSelectedTagsAcrossStateRestoration() {
        assumeTrue("Skipping test: verified on emulator", EmulatorGuard.isEmulator())
        val restorationTester = StateRestorationTester(composeTestRule)
        var savedTags: TrackTags? = null

        restorationTester.setContent {
            DjlibandroTheme {
                Surface(color = BgBlack) {
                    MyTagSheet(
                        title = "Rotation Track",
                        artist = "DJ Rotate",
                        initialTags = TrackTags(genre = null, energy = null, vocal = null, status = "Untested"),
                        onDismiss = {},
                        onSave = { savedTags = it }
                    )
                }
            }
        }

        // Complete Sample rule -> reaches determined Genre ("Sample"), then move to ENERGY
        val yaButton = composeTestRule.onNode((hasText("Yes") or hasText("Ya")) and hasClickAction())
        yaButton.performClick()
        composeTestRule.waitForIdle()
        yaButton.performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasText("Continue to ENERGY") or hasText("Lanjut ke ENERGY")).performClick()
        composeTestRule.waitForIdle()

        // Select Energy level "Peak" on step ENERGY
        composeTestRule.onNodeWithText(MyTagValues.ENERGIES[3]).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("ENERGY").assertIsDisplayed()

        // Simulate Android state save & restore (configuration change / rotation)
        restorationTester.emulateSavedInstanceStateRestore()
        composeTestRule.waitForIdle()

        // Must remain on ENERGY step (not reset to GENRE) and keep selectedGenre/selectedEnergy
        composeTestRule.onNodeWithText("ENERGY").assertIsDisplayed()
        composeTestRule.onNodeWithText(MyTagValues.ENERGIES[3]).assertIsDisplayed()

        // Advance to VOCAL -> Clear -> Continue to STATUS -> Continue to SUMMARY -> Save
        composeTestRule.onNode(hasText("Continue to VOCAL") or hasText("Lanjut ke VOCAL")).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasText("Clear") or hasText("Kosongkan")).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasText("Continue to STATUS") or hasText("Lanjut ke STATUS")).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasText("Continue to SUMMARY") or hasText("Lanjut ke SUMMARY")).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasText("Save") or hasText("Simpan")).performClick()
        composeTestRule.waitForIdle()

        org.junit.Assert.assertEquals("Sample", savedTags?.genre)
        org.junit.Assert.assertEquals(MyTagValues.ENERGIES[3], savedTags?.energy)
    }
}
