package com.djlibandro.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.djlibandro.MainNavigation
import com.djlibandro.data.db.AppDatabase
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
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        AppDatabase.getInstance(context).clearAllTables()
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
        composeTestRule.onAllNodesWithText("Inbox")[0].assertIsDisplayed()
        composeTestRule.onNodeWithText("All").assertIsDisplayed()
        composeTestRule.onNodeWithText("All accounts and playlists").assertIsDisplayed()
    }

    @Test
    fun testSwitchingBetweenTabs() {
        // Switch to Queue
        composeTestRule.onAllNodesWithText("Queue")[0].performClick()
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodesWithText("Queue is empty").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Queue is empty").assertIsDisplayed()

        // Switch to Library
        composeTestRule.onAllNodesWithText("Library")[0].performClick()
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodesWithText("Library is empty").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Library is empty").assertIsDisplayed()

        // Switch back to Inbox
        composeTestRule.onAllNodesWithText("Inbox")[0].performClick()
        composeTestRule.onNodeWithText("All accounts and playlists").assertIsDisplayed()
    }

    @Test
    fun testNavigateToSourcesAndBack() {
        composeTestRule.onNodeWithContentDescription("Sources").performClick()
        composeTestRule.onNodeWithText("No sources added").assertIsDisplayed()

        // Press back icon button
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.onNodeWithText("All accounts and playlists").assertIsDisplayed()
    }
}
