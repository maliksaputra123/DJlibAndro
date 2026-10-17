package com.djlibandro.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.djlibandro.MainNavigation
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjlibandroTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI tests verifying Navigation Compose shell and 3-tab switching for M1.
 */
class MainScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setup() {
        composeTestRule.setContent {
            DjlibandroTheme {
                Surface(color = BgBlack) {
                    MainNavigation()
                }
            }
        }
    }

    @Test
    fun testInboxTabInitialDisplay() {
        composeTestRule.onNodeWithText("Inbox").assertIsDisplayed()
        composeTestRule.onNodeWithText("No tracks yet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Add Source").assertIsDisplayed()
        composeTestRule.onNodeWithText("All").assertIsDisplayed()
        composeTestRule.onNodeWithText("Has link").assertIsDisplayed()
    }

    @Test
    fun testSwitchingBetweenTabs() {
        // Switch to Queue
        composeTestRule.onNodeWithText("Queue").performClick()
        composeTestRule.onNodeWithText("Queue is empty").assertIsDisplayed()

        // Switch to Library
        composeTestRule.onNodeWithText("Library").performClick()
        composeTestRule.onNodeWithText("Library is empty").assertIsDisplayed()

        // Switch back to Inbox
        composeTestRule.onNodeWithText("Inbox").performClick()
        composeTestRule.onNodeWithText("No tracks yet").assertIsDisplayed()
    }

    @Test
    fun testNavigateToSourcesAndBack() {
        composeTestRule.onNodeWithContentDescription("Sources").performClick()
        composeTestRule.onNodeWithText("No sources added").assertIsDisplayed()

        // Press back icon button
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.onNodeWithText("No tracks yet").assertIsDisplayed()
    }
}
