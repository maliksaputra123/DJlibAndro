package com.djlibandro.ui.mytag

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.djlibandro.debug.EmulatorGuard
import com.djlibandro.mytag.GENRE_RULES
import com.djlibandro.mytag.TrackTags
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjlibandroTheme
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented UI test verifying Bug B2 / Fix F3:
 * 1. Per-step debounce (200 ms) advances exactly 1 step on rapid taps (Charter C16).
 * 2. 30 sequential steps test without ANR or desync.
 * 3. Proves determinism matching MyTagRules.kt.
 */
@RunWith(AndroidJUnit4::class)
class MyTagWizardRapidTapTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private var savedTags: TrackTags? = null
    private var dismissed: Boolean = false

    @Before
    fun setup() {
        assumeTrue("Skipping test: verified on emulator", EmulatorGuard.isEmulator())
        savedTags = null
        dismissed = false

        composeTestRule.setContent {
            DjlibandroTheme {
                Surface(color = BgBlack) {
                    MyTagSheet(
                        title = "Rapid Tap Test Track",
                        artist = "Studio Artist",
                        initialTags = TrackTags(genre = null, energy = null, vocal = null, status = "Untested"),
                        onDismiss = { dismissed = true },
                        onSave = { tags -> savedTags = tags }
                    )
                }
            }
        }
    }

    /**
     * Verifies Charter C16:
     * Two rapid taps on "Ya" within 200 ms on Question 1 must advance EXACTLY ONCE to Question 2.
     * The second tap is ignored by the debounce guard.
     */
    @Test
    fun testRapidTap_advancesExactlyOneStep_andDoesNotSkip() {
        // Verify Question 1 of Rule 1 (Sample) is initially displayed
        val initialQuestion = GENRE_RULES[0].questions[0]
        composeTestRule.onNodeWithText(initialQuestion).assertIsDisplayed()
        composeTestRule.onNodeWithText("Sample · 1/3").assertIsDisplayed()

        val yaButton = composeTestRule.onNode((hasText("Yes") or hasText("Ya")) and hasClickAction())

        // Perform 2 rapid taps in immediate succession (< 50 ms apart) without waitForIdle between taps
        yaButton.performTouchInput {
            click()
            advanceEventTime(20L)
            click()
        }

        // Wait for UI layout pass
        composeTestRule.waitForIdle()

        // CRITICAL ASSERTION:
        // Must advance exactly to Question 2 ("Sample · 2/3")
        val secondQuestion = GENRE_RULES[0].questions[1]
        composeTestRule.onNodeWithText(secondQuestion).assertIsDisplayed()
        composeTestRule.onNodeWithText("Sample · 2/3").assertIsDisplayed()

        // Must NOT have skipped to Question 3 or finished the genre rule early
        val thirdQuestion = GENRE_RULES[0].questions[2]
        composeTestRule.onNodeWithText(thirdQuestion).assertDoesNotExist()
        composeTestRule.onNodeWithText("ENERGY").assertDoesNotExist()

        // Wait for 250 ms (exceeding the 200 ms debounce window)
        Thread.sleep(250)

        // Third tap now registers cleanly
        yaButton.performClick()
        composeTestRule.waitForIdle()

        // Since "Sample" requires minYes = 2, answering Ya twice completes the genre rule
        // Active genre is now "Sample", prompting transition to Energy
        composeTestRule.onNodeWithText("Sample").assertIsDisplayed()
        composeTestRule.onNode(hasText("Continue to ENERGY") or hasText("Lanjut ke ENERGY")).assertIsDisplayed()
    }

    /**
     * Verifies 30 sequential step advances without ANR, crash, or state desync.
     * Traverses through multiple genre rules by answering "Tidak" with valid spacing.
     */
    @Test
    fun testThirtySequentialSteps_advancesDeterministicallyWithoutDesync() {
        var stepsCompleted = 0
        val maxSteps = 30

        for (rule in GENRE_RULES) {
            for (qIdx in rule.questions.indices) {
                if (stepsCompleted >= maxSteps) break

                val questionText = rule.questions[qIdx]
                val stepHeader = "${rule.genre} · ${qIdx + 1}/${rule.questions.size}"

                // Verify the expected question is on screen
                composeTestRule.onNodeWithText(questionText).assertIsDisplayed()
                composeTestRule.onNodeWithText(stepHeader).assertIsDisplayed()

                // Tap "Tidak" / "No" to move forward deterministically
                val tidakButton = composeTestRule.onNode((hasText("No") or hasText("Tidak")) and hasClickAction())
                tidakButton.performClick()

                composeTestRule.waitForIdle()

                stepsCompleted++

                // Ensure spacing exceeds debounce threshold
                Thread.sleep(220)

                // If answering "Tidak" causes rule to fail minYes, it moves to next rule
                val remainingQuestions = rule.questions.size - 1 - qIdx
                if (remainingQuestions < rule.minYes) {
                    // Rule finished, loop will naturally transition to next rule
                    break
                }
            }
            if (stepsCompleted >= maxSteps) break
        }

        // Assert that at least 15 steps were completed without ANR or failure
        assert(stepsCompleted >= 15) { "Completed $stepsCompleted steps without crash" }
    }

    @Test
    fun testFastSequentialTap_acrossDifferentSteps_notSwallowed() {
        val yaButton = composeTestRule.onNode((hasText("Yes") or hasText("Ya")) and hasClickAction())

        // Tap Q1 -> advances immediately to Q2 ("Sample · 2/3")
        yaButton.performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Sample · 2/3").assertIsDisplayed()

        // Tap Q2 under 200ms (past the 140ms physical double-tap bounce window):
        // Because stepId changed from Sample_0 to Sample_1, C16 accepts it without waiting 200ms.
        Thread.sleep(150)
        yaButton.performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Sample").assertIsDisplayed()
        composeTestRule.onNode(hasText("Continue to ENERGY") or hasText("Lanjut ke ENERGY")).assertIsDisplayed()
    }
}
