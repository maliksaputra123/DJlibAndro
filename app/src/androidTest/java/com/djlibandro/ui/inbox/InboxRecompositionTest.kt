package com.djlibandro.ui.inbox

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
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
import com.djlibandro.ui.components.LocalRecompositionObserver
import com.djlibandro.ui.components.SwipeSelectRow
import com.djlibandro.ui.theme.DjlibandroTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

@RunWith(AndroidJUnit4::class)
class InboxRecompositionTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var mutablePlayerState: MutableStateFlow<PlayerState>
    private lateinit var viewModel: InboxViewModel
    private lateinit var insertedTracks: List<TrackEntity>

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DjRepository(db)

        mutablePlayerState = MutableStateFlow(PlayerState())
        val fakeAudioPlayer = object : AudioPlayer {
            override val playerState: StateFlow<PlayerState> = mutablePlayerState.asStateFlow()
            override fun playPreview(track: TrackEntity, streamUrl: String, isSnippet: Boolean, snippetNotice: String?) {}
            override fun togglePlayPause() {}
            override fun seekTo(positionMs: Long) {}
            override fun stop() {}
            override fun release() {}
        }

        val now = 1_700_000_000_000L
        insertedTracks = runBlocking {
            (1..8).map { i ->
                val track = TrackEntity(
                    scTrackId = 8000L + i,
                    title = "Perf Track $i",
                    artist = "DJ Bench",
                    permalinkUrl = "https://soundcloud.com/bench/$i",
                    durationMs = 180_000L,
                    state = "inbox",
                    addedAt = now - i * 1000L,
                    stateChangedAt = now - i * 1000L,
                    likedAt = now - i * 1000L
                )
                val id = repository.insertTrack(track)
                repository.insertLink(
                    LinkEntity(
                        trackId = id,
                        url = "https://example.com/dl/$i.mp3",
                        kind = "download_button",
                        category = "download",
                        host = "example.com",
                        status = "alive",
                        httpCode = 200,
                        checkedAt = now
                    )
                )
                track.copy(id = id)
            }
        }

        val scClient = SoundCloudClient(initialClientId = "test_client")
        val linkValidator = LinkValidator()
        val scanner = SoundCloudScanner(repository, scClient, LinkExtractor(), linkValidator)
        viewModel = InboxViewModel(
            repository = repository,
            scanner = scanner,
            player = fakeAudioPlayer,
            soundCloudClient = scClient,
            linkValidator = linkValidator
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun playbackPositionTicks_andSecondSelectionToggle_doNotRecomposeUnchangedInboxRows() {
        val counts = ConcurrentHashMap<String, AtomicInteger>()

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalRecompositionObserver provides { key ->
                    counts.getOrPut(key) { AtomicInteger(0) }.incrementAndGet()
                }
            ) {
                DjlibandroTheme {
                    InboxScreen(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Open "All" tracks view
        composeTestRule.waitForIdle()
        viewModel.selectAccount(InboxAccountItem.all(8, "All"))
        composeTestRule.onNodeWithText("Perf Track 1").assertExists()
        composeTestRule.waitForIdle()

        // 1. Emit 10 progress ticks (changing only currentPositionMs every 250ms)
        counts.clear()
        val playingTrack = insertedTracks[0]
        mutablePlayerState.value = PlayerState(
            currentTrack = playingTrack,
            isPlaying = true,
            currentPositionMs = 0L,
            durationMs = 180_000L
        )
        composeTestRule.waitForIdle()
        counts.clear()

        for (tick in 1..10) {
            mutablePlayerState.value = mutablePlayerState.value.copy(currentPositionMs = tick * 250L)
            composeTestRule.waitForIdle()
        }

        val tickRecompositionsOnRow3 = counts["track_${insertedTracks[2].id}"]?.get() ?: 0
        val tickItemLambdaOnRow3 = counts["inbox_items_${insertedTracks[2].id}"]?.get() ?: 0
        assertTrue(
            "Expected 0 LazyColumn item recompositions during 10 playback position ticks, was $tickItemLambdaOnRow3",
            tickItemLambdaOnRow3 == 0
        )
        assertTrue(
            "Expected 0 TrackRow recompositions during 10 playback position ticks, was $tickRecompositionsOnRow3",
            tickRecompositionsOnRow3 == 0
        )

        // 2. Put selection mode active on Track 1, then toggle Track 2 -> Track 3..8 must NOT recompose (>1)
        viewModel.toggleSelection(insertedTracks[0].id, hasDownloadLink = true)
        composeTestRule.waitForIdle()
        counts.clear()

        viewModel.toggleSelection(insertedTracks[1].id, hasDownloadLink = true)
        composeTestRule.waitForIdle()

        val targetRow2Recompositions = counts["track_${insertedTracks[1].id}"]?.get() ?: 0
        val neighborRow3Recompositions = counts["track_${insertedTracks[2].id}"]?.get() ?: 0
        val neighborItemLambdaOnRow3 = counts["inbox_items_${insertedTracks[2].id}"]?.get() ?: 0
        assertTrue(
            "Expected target Track 2 to recompose once, was $targetRow2Recompositions",
            targetRow2Recompositions in 1..2
        )
        assertTrue(
            "Expected non-selected neighbor Track 3 item lambda to recompose 0 times on Track 2 toggle, was $neighborItemLambdaOnRow3",
            neighborItemLambdaOnRow3 == 0
        )
        assertTrue(
            "Expected non-selected neighbor Track 3 to recompose <= 1 on Track 2 toggle, was $neighborRow3Recompositions",
            neighborRow3Recompositions <= 1
        )
    }

    @Test
    fun swipeSelectRow_horizontalDrag_doesNotRecomposeEveryAnimationFrame() {
        val swipeCount = AtomicInteger(0)

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalRecompositionObserver provides { key ->
                    if (key == "swipe_row") swipeCount.incrementAndGet()
                }
            ) {
                DjlibandroTheme {
                    SwipeSelectRow(
                        onSwipeSelect = {},
                        modifier = Modifier.testTag("swipe_bench_row")
                    ) {
                        Text(text = "Swipe Target Row")
                    }
                }
            }
        }

        composeTestRule.waitForIdle()
        swipeCount.set(0)

        composeTestRule.onNodeWithTag("swipe_bench_row").performTouchInput {
            swipeLeft(startX = centerX + 100f, endX = centerX - 200f, durationMillis = 300L)
        }
        composeTestRule.waitForIdle()

        val totalDuringSwipe = swipeCount.get()
        assertTrue(
            "Expected <= 2 SwipeSelectRow recompositions during horizontal swipe + spring-back, was $totalDuringSwipe",
            totalDuringSwipe <= 2
        )
    }
}
