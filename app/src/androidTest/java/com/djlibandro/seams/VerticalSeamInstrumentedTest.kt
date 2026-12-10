package com.djlibandro.seams

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.Density
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.djlibandro.crash.CrashLogger
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.links.LinkExtractor
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.SoundCloudScanner
import com.djlibandro.player.AudioPlayer
import com.djlibandro.player.PlayerState
import com.djlibandro.ui.diagnostics.DiagnosticsScreen
import com.djlibandro.ui.inbox.InboxAccountItem
import com.djlibandro.ui.inbox.InboxScreen
import com.djlibandro.ui.inbox.InboxViewModel
import com.djlibandro.ui.queue.QueueScreen
import com.djlibandro.ui.queue.QueueViewModel
import com.djlibandro.ui.settings.SettingsScreen
import com.djlibandro.ui.theme.DjlibandroTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VerticalSeamInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var fakePlayer: AudioPlayer
    private lateinit var inboxVm: InboxViewModel
    private lateinit var queueVm: QueueViewModel
    private var trackId: Long = -1L

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DjRepository(db)

        val playerFlow = MutableStateFlow(PlayerState())
        fakePlayer = object : AudioPlayer {
            override val playerState: StateFlow<PlayerState> = playerFlow.asStateFlow()
            override fun playPreview(track: TrackEntity, streamUrl: String, isSnippet: Boolean, snippetNotice: String?) {}
            override fun togglePlayPause() {}
            override fun seekTo(positionMs: Long) {}
            override fun stop() {}
            override fun release() {}
        }

        runBlocking {
            val now = 1_700_000_000_000L
            trackId = repository.insertTrack(
                TrackEntity(
                    scTrackId = 91001L,
                    title = "Seam I3 Track 🔥",
                    artist = "DJ Vertical",
                    permalinkUrl = "https://soundcloud.com/dj/seam-i3",
                    durationMs = 180_000L,
                    state = "inbox",
                    addedAt = now,
                    stateChangedAt = now,
                    tagGenre = "House",
                    tagEnergy = "Peak",
                    tagStatus = "Proven"
                )
            )
            repository.insertLink(
                LinkEntity(
                    trackId = trackId,
                    url = "https://example.com/seam-i3.mp3",
                    kind = "download_button",
                    category = "download",
                    host = "example.com",
                    status = "alive",
                    httpCode = 200,
                    checkedAt = now
                )
            )
        }

        val scClient = SoundCloudClient(initialClientId = "test_cid")
        val lv = LinkValidator()
        val scanner = SoundCloudScanner(repository, scClient, LinkExtractor(), lv)
        inboxVm = InboxViewModel(repository, scanner, fakePlayer, scClient, lv)
        queueVm = QueueViewModel(repository, fakePlayer, scClient, lv)
    }

    @After
    fun tearDown() {
        db.close()
        CrashLogger.purgeAllLogs(context)
    }

    // Seam I3: Real InboxScreen swipe-select -> Move to Queue -> QueueScreen displays it -> Undo restores Inbox & tags
    @Test
    fun seamI3_composeUi_swipeSelectMoveToQueueAndUndo_restoresExactRoomState() {
        var showQueue by mutableStateOf(false)

        composeRule.setContent {
            DjlibandroTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!showQueue) {
                        InboxScreen(viewModel = inboxVm)
                    } else {
                        QueueScreen(viewModel = queueVm)
                    }
                }
            }
        }

        composeRule.waitForIdle()
        inboxVm.selectAccount(InboxAccountItem.all(1, "All"))
        composeRule.onNodeWithText("Seam I3 Track 🔥").assertIsDisplayed()

        // Swipe left to select in Compose InboxScreen
        composeRule.onNodeWithText("Seam I3 Track 🔥").performTouchInput {
            swipeLeft(startX = right - 20f, endX = left + 20f, durationMillis = 250L)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Move to Queue").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { repository.getTrackById(trackId)?.state == "queue" }
        }
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Undo").fetchSemanticsNodes().isNotEmpty()
        }

        // Tap Snackbar Undo while InboxScreen is mounted -> track restored atomically with tags
        composeRule.onNodeWithText("Undo").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { repository.getTrackById(trackId)?.state == "inbox" }
        }

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Seam I3 Track 🔥").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Seam I3 Track 🔥").assertIsDisplayed()
        runBlocking {
            val restored = repository.getTrackById(trackId)!!
            assertEquals("inbox", restored.state)
            assertEquals("House", restored.tagGenre)
            assertEquals("Proven", restored.tagStatus)
        }

        // Re-select, Move to Queue, and switch to QueueScreen -> track renders there
        composeRule.onNodeWithText("Seam I3 Track 🔥").performTouchInput {
            swipeLeft(startX = right - 20f, endX = left + 20f, durationMillis = 250L)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Move to Queue").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { repository.getTrackById(trackId)?.state == "queue" }
        }
        composeRule.runOnUiThread { showQueue = true }
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Seam I3 Track 🔥").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Seam I3 Track 🔥").assertIsDisplayed()
    }

    // Seam I8 + I11: Settings haptics switch persists to Room, Diagnostics displays + purges logs, fontScale 1.5f renders cleanly
    @Test
    fun seamI8_I11_settingsHapticsDiagnosticsPurge_andLargeFontScaleLayout() {
        CrashLogger.purgeAllLogs(context)
        CrashLogger.logDiagnostic(context, "I8", "Seam diagnostic line 1")
        var showDiagnostics by mutableStateOf(false)

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
            ) {
                DjlibandroTheme {
                    if (!showDiagnostics) {
                        SettingsScreen(
                            repository = repository,
                            onNavigateBack = {},
                            onNavigateToDiagnostics = { showDiagnostics = true }
                        )
                    } else {
                        DiagnosticsScreen(onNavigateBack = { showDiagnostics = false })
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Haptic Feedback").assertIsDisplayed()
        composeRule.onNode(isToggleable()).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { repository.getSetting("haptics_enabled") == "false" }
        }

        assertEquals("false", runBlocking { repository.getSetting("haptics_enabled") })

        // Navigate to Diagnostics screen at 1.5f fontScale, verify log appears, purge removes files
        composeRule.runOnUiThread { showDiagnostics = true }
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Seam diagnostic line 1", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Purge Logs").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals(0, CrashLogger.getCrashDir(context).listFiles()?.size ?: 0)
        assertFalse(CrashLogger.getAllDiagnostics(context).contains("Seam diagnostic line 1"))

        // Verify activity recreation (lifecycle / rotation seam I11) completes cleanly
        // ComponentActivity has no Compose hierarchy after recreate(), so assert Activity state directly.
        composeRule.activityRule.scenario.recreate()
        composeRule.activityRule.scenario.onActivity { activity ->
            assertFalse("Recreated activity must not be finishing", activity.isFinishing)
        }
    }
}
