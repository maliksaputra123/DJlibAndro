package com.djlibandro.ui.inbox

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.SoundCloudScanner
import com.djlibandro.player.FakeAudioPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.Timeout
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class InboxViewModelTest {

    @get:Rule
    val globalTimeout: Timeout = Timeout.seconds(15)

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var soundCloudClient: SoundCloudClient
    private lateinit var linkValidator: LinkValidator
    private lateinit var scanner: SoundCloudScanner
    private lateinit var player: FakeAudioPlayer
    private lateinit var viewModel: InboxViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DjRepository(db)

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(404)
                    .message("Not Found")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        soundCloudClient = SoundCloudClient(client = mockClient, initialClientId = "test_client")
        linkValidator = LinkValidator()
        scanner = SoundCloudScanner(
            repository = repository,
            soundCloudClient = soundCloudClient,
            linkExtractor = com.djlibandro.data.links.LinkExtractor(),
            linkValidator = linkValidator
        )
        player = FakeAudioPlayer()

        viewModel = InboxViewModel(
            repository = repository,
            scanner = scanner,
            player = player,
            soundCloudClient = soundCloudClient,
            linkValidator = linkValidator,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) {
            runBlocking {
                viewModel.viewModelScope.coroutineContext[Job]?.cancelAndJoin()
            }
        }
        if (::player.isInitialized) {
            player.release()
        }
        if (::db.isInitialized) {
            db.close()
        }
        Dispatchers.resetMain()
    }

    @Test
    fun testInboxTracksAndFilterSwitching() = runBlocking {
        val now = System.currentTimeMillis()
        val trackWithLink = repository.insertTrack(
            TrackEntity(
                scTrackId = 1L,
                title = "Track With Link",
                artist = "Artist A",
                permalinkUrl = "https://soundcloud.com/track1",
                durationMs = 120000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.insertLink(
            LinkEntity(
                trackId = trackWithLink,
                url = "https://hypeddit.com/track1",
                kind = "download_gate",
                category = "download",
                host = "hypeddit.com",
                status = "alive",
                httpCode = 200,
                finalUrl = "https://hypeddit.com/track1",
                checkedAt = now
            )
        )

        repository.insertTrack(
            TrackEntity(
                scTrackId = 2L,
                title = "Track Without Link",
                artist = "Artist B",
                permalinkUrl = "https://soundcloud.com/track2",
                durationMs = 150000L,
                state = "inbox",
                addedAt = now + 1,
                stateChangedAt = now + 1
            )
        )

        // Filter 0: All
        viewModel.setFilterIndex(0)
        kotlinx.coroutines.delay(100)
        val allTrackIds = viewModel.orderedIds.first { it.size == 2 }
        assertEquals(2, allTrackIds.size)

        // Filter 1: Has link
        viewModel.setFilterIndex(1)
        kotlinx.coroutines.delay(100)
        val hasLinkTrackIds = viewModel.orderedIds.first { it.size == 1 }
        assertEquals(1, hasLinkTrackIds.size)
        val hasLinkTrack = repository.getTrackById(hasLinkTrackIds[0])!!
        assertEquals("Track With Link", hasLinkTrack.title)
    }

    @Test
    fun testPlayNextAndPlayPreviousNavigation() = runBlocking {
        val now = System.currentTimeMillis()
        val t1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 10L,
                title = "First Song",
                artist = "Artist 1",
                permalinkUrl = "https://soundcloud.com/song1",
                durationMs = 100000L,
                state = "inbox",
                addedAt = now + 2,
                stateChangedAt = now + 2
            )
        )
        val t2 = repository.insertTrack(
            TrackEntity(
                scTrackId = 20L,
                title = "Second Song",
                artist = "Artist 2",
                permalinkUrl = "https://soundcloud.com/song2",
                durationMs = 200000L,
                state = "inbox",
                addedAt = now + 1,
                stateChangedAt = now + 1
            )
        )

        viewModel.setFilterIndex(0)
        kotlinx.coroutines.delay(100)
        val trackIds = viewModel.orderedIds.first { it.size == 2 }
        assertEquals(2, trackIds.size)

        val firstTrack = repository.getTrackById(t1)!!
        val secondTrack = repository.getTrackById(t2)!!

        // Play first track directly via player
        player.playPreview(firstTrack, "https://stream.example.com/1")
        assertEquals(firstTrack.id, player.playerState.value.currentTrack?.id)

        // Trigger playNext
        viewModel.playNext()
        val nextState = kotlinx.coroutines.withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == secondTrack.id }
        }
        assertEquals(secondTrack.id, nextState.currentTrack?.id)

        // Trigger playPrevious
        viewModel.playPrevious()
        val prevState = kotlinx.coroutines.withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == firstTrack.id }
        }
        assertEquals(firstTrack.id, prevState.currentTrack?.id)
    }

    @Test
    fun testMoveToQueueAndUndo() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 50L,
                title = "Triage Track",
                artist = "Artist X",
                permalinkUrl = "https://soundcloud.com/trackX",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )

        viewModel.moveToQueue(trackId)
        kotlinx.coroutines.delay(100)
        val trackInQueue = repository.getTrackById(trackId)
        assertEquals("queue", trackInQueue?.state)

        viewModel.undoMoveToQueue(trackId)
        kotlinx.coroutines.delay(100)
        val trackBackInInbox = repository.getTrackById(trackId)
        assertEquals("inbox", trackBackInInbox?.state)
    }

    @Test
    fun testPlayNextAndPreviousFallbackWhenNotMatching() = runBlocking {
        val now = System.currentTimeMillis()
        val t1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 91L,
                title = "Inbox Song 1",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/s1",
                durationMs = 120000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val foreignTrack = TrackEntity(
            id = 9999L,
            scTrackId = 9999L,
            title = "Foreign Library Track",
            artist = "Artist",
            permalinkUrl = "https://soundcloud.com/foreign",
            durationMs = 150000L,
            state = "library",
            addedAt = now,
            stateChangedAt = now
        )

        viewModel.setFilterIndex(0)
        kotlinx.coroutines.delay(100)
        assertTrue(viewModel.orderedIds.value.isNotEmpty())

        // 1. When no track is playing, playNext plays first track in inbox
        player.stop()
        viewModel.playNext()
        val state1 = kotlinx.coroutines.withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == t1 }
        }
        assertEquals(t1, state1.currentTrack?.id)

        // 2. When foreign track is playing (currentIndex == -1), playNext falls back to first track
        player.playPreview(foreignTrack, "https://example.com/foreign")
        viewModel.playNext()
        val state2 = kotlinx.coroutines.withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == t1 }
        }
        assertEquals(t1, state2.currentTrack?.id)

        // 3. When foreign track is playing (currentIndex == -1), playPrevious falls back to first track
        player.playPreview(foreignTrack, "https://example.com/foreign")
        viewModel.playPrevious()
        val state3 = kotlinx.coroutines.withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == t1 }
        }
        assertEquals(t1, state3.currentTrack?.id)
    }

    @Test
    fun testAccountsGroupingAndDateFiltering() = runBlocking {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        // Source 1: Skrillex Likes
        val s1 = repository.insertSource(
            com.djlibandro.data.db.entity.SourceEntity(
                id = 1L,
                scId = 856062L,
                kind = "likes",
                title = "Skrillex — Likes",
                url = "https://soundcloud.com/skrillex/likes"
            )
        )
        // Source 2: Skrillex Reposts
        val s2 = repository.insertSource(
            com.djlibandro.data.db.entity.SourceEntity(
                id = 2L,
                scId = 856062L,
                kind = "reposts",
                title = "Skrillex — Reposts",
                url = "https://soundcloud.com/skrillex/reposts"
            )
        )
        // Source 3: Diplo Likes
        val s3 = repository.insertSource(
            com.djlibandro.data.db.entity.SourceEntity(
                id = 3L,
                scId = 12345L,
                kind = "likes",
                title = "Diplo — Likes",
                url = "https://soundcloud.com/diplo/likes"
            )
        )

        // Track A: Liked by Skrillex today
        val tA = repository.insertTrack(
            TrackEntity(
                scTrackId = 1001L,
                title = "Track Skrillex Today",
                artist = "Artist 1",
                permalinkUrl = "https://soundcloud.com/1001",
                durationMs = 120000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(tA, s1, actedAt = now)

        // Track B: Reposted by Skrillex 10 days ago
        val tB = repository.insertTrack(
            TrackEntity(
                scTrackId = 1002L,
                title = "Track Skrillex 10d",
                artist = "Artist 2",
                permalinkUrl = "https://soundcloud.com/1002",
                durationMs = 120000L,
                state = "inbox",
                addedAt = now - 10 * oneDayMs,
                stateChangedAt = now - 10 * oneDayMs
            )
        )
        repository.addTrackToSource(tB, s2, actedAt = now - 10 * oneDayMs)

        // Track C: Liked by Diplo today AND Skrillex today (Shared track!)
        val tC = repository.insertTrack(
            TrackEntity(
                scTrackId = 1003L,
                title = "Shared Track",
                artist = "Artist 3",
                permalinkUrl = "https://soundcloud.com/1003",
                durationMs = 120000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(tC, s1, actedAt = now)
        repository.addTrackToSource(tC, s3, actedAt = now)

        // 1. Verify accounts grouping:
        // Skrillex (grouped from Likes + Reposts) with title "Skrillex", kinds = ["likes", "reposts"]
        // Diplo with title "Diplo", kinds = ["likes"]
        kotlinx.coroutines.delay(100)
        val accounts = viewModel.accounts.first { it.size == 2 }
        val skrillexAccount = accounts.find { it.scId == 856062L }
        assertNotNull(skrillexAccount)
        assertEquals("Skrillex", skrillexAccount?.title)
        assertTrue(skrillexAccount?.kinds?.contains("likes") == true)
        assertTrue(skrillexAccount?.kinds?.contains("reposts") == true)

        val diploAccount = accounts.find { it.scId == 12345L }
        assertNotNull(diploAccount)
        assertEquals("Diplo", diploAccount?.title)

        // 2. Select Skrillex account -> should show all tracks from Skrillex (tA, tB, tC)
        viewModel.selectAccount(skrillexAccount)
        kotlinx.coroutines.delay(100)
        val skrillexTrackIds = viewModel.orderedIds.first { it.size == 3 }
        assertEquals(3, skrillexTrackIds.size)

        // 3. Select Diplo account -> should show tC
        viewModel.selectAccount(diploAccount)
        kotlinx.coroutines.delay(100)
        val diploTrackIds = viewModel.orderedIds.first { it.size == 1 }
        assertEquals(1, diploTrackIds.size)
        assertEquals(tC, diploTrackIds[0])

        // 4. Test Date Filtering on Skrillex:
        viewModel.selectAccount(skrillexAccount)
        // Today filter -> tA and tC (tB was 10 days ago)
        viewModel.setDateFilter(DateFilter.Today)
        kotlinx.coroutines.delay(100)
        val todayTrackIds = viewModel.orderedIds.first { it.size == 2 }
        assertEquals(2, todayTrackIds.size)
        assertTrue(todayTrackIds.contains(tA))
        assertTrue(todayTrackIds.contains(tC))

        // 7 days filter -> tA and tC
        viewModel.setDateFilter(DateFilter.SevenDays)
        kotlinx.coroutines.delay(100)
        val sevenDaysTrackIds = viewModel.orderedIds.first { it.size == 2 }
        assertEquals(2, sevenDaysTrackIds.size)

        // 30 days filter -> tA, tB, tC (all 3 included)
        viewModel.setDateFilter(DateFilter.ThirtyDays)
        kotlinx.coroutines.delay(100)
        val thirtyDaysTrackIds = viewModel.orderedIds.first { it.size == 3 }
        assertEquals(3, thirtyDaysTrackIds.size)

        // Clear date filter
        viewModel.clearDateFilter()
        kotlinx.coroutines.delay(100)
        assertEquals(3, viewModel.orderedIds.value.size)

        // 5. Test moving shared track to Queue:
        viewModel.moveToQueue(tC)
        kotlinx.coroutines.delay(100)
        // Disappears from Skrillex view:
        val afterQueueSkrillex = viewModel.orderedIds.first { it.size == 2 }
        assertFalse(afterQueueSkrillex.contains(tC))

        viewModel.selectAccount(diploAccount)
        kotlinx.coroutines.delay(100)
        val afterQueueDiplo = viewModel.orderedIds.first { it.isEmpty() }
        assertTrue(afterQueueDiplo.isEmpty())
    }

    @Test
    fun testBulkSelectionAndMoveToQueue() = runBlocking {
        val now = System.currentTimeMillis()
        val t1 = repository.insertTrack(
            TrackEntity(scTrackId = 101L, title = "T1", artist = "A", permalinkUrl = "p1", durationMs = 1000, state = "inbox", addedAt = now, stateChangedAt = now)
        )
        val t2 = repository.insertTrack(
            TrackEntity(scTrackId = 102L, title = "T2", artist = "A", permalinkUrl = "p2", durationMs = 1000, state = "inbox", addedAt = now, stateChangedAt = now)
        )
        val tNoLink = repository.insertTrack(
            TrackEntity(scTrackId = 103L, title = "T3", artist = "A", permalinkUrl = "p3", durationMs = 1000, state = "inbox", addedAt = now, stateChangedAt = now)
        )

        // 1. toggleSelection: rejecting track without download link
        val acceptedNoLink = viewModel.toggleSelection(tNoLink, hasDownloadLink = false)
        assertFalse(acceptedNoLink)
        assertFalse(viewModel.selectedIds.value.contains(tNoLink))

        // 2. toggleSelection: adding and removing id
        val accepted1 = viewModel.toggleSelection(t1, hasDownloadLink = true)
        assertTrue(accepted1)
        assertTrue(viewModel.selectedIds.value.contains(t1))
        assertEquals(1, viewModel.selectedIds.value.size)

        val accepted2 = viewModel.toggleSelection(t2, hasDownloadLink = true)
        assertTrue(accepted2)
        assertEquals(setOf(t1, t2), viewModel.selectedIds.value)

        // Untoggle t1
        val unselected1 = viewModel.toggleSelection(t1, hasDownloadLink = true)
        assertTrue(unselected1)
        assertEquals(setOf(t2), viewModel.selectedIds.value)

        // Re-toggle t1
        viewModel.toggleSelection(t1, hasDownloadLink = true)
        assertEquals(setOf(t2, t1), viewModel.selectedIds.value)

        // 3. clearSelection
        viewModel.clearSelection()
        assertTrue(viewModel.selectedIds.value.isEmpty())

        // 4. moveSelectedToQueue
        viewModel.toggleSelection(t1, hasDownloadLink = true)
        viewModel.toggleSelection(t2, hasDownloadLink = true)

        val movedIds = viewModel.moveSelectedToQueue()
        assertEquals(2, movedIds.size)
        assertTrue(movedIds.contains(t1))
        assertTrue(movedIds.contains(t2))
        assertTrue(viewModel.selectedIds.value.isEmpty())

        assertEquals("queue", repository.getTrackById(t1)?.state)
        assertEquals("queue", repository.getTrackById(t2)?.state)
        assertEquals("inbox", repository.getTrackById(tNoLink)?.state)

        // 5. undoBulkMove
        viewModel.undoBulkMove(movedIds)
        kotlinx.coroutines.delay(100)
        assertEquals("inbox", repository.getTrackById(t1)?.state)
        assertEquals("inbox", repository.getTrackById(t2)?.state)
    }

    @Test
    fun testSelectionClearedOnAccountChange() {
        viewModel.toggleSelection(999L, hasDownloadLink = true)
        assertEquals(setOf(999L), viewModel.selectedIds.value)

        viewModel.selectAccount(null)
        assertTrue(viewModel.selectedIds.value.isEmpty())
    }

    @Test
    fun testMoveSelectedToQueue_whenEmpty_returnsEmptyList() = runBlocking {
        viewModel.clearSelection()
        val movedIds = viewModel.moveSelectedToQueue()
        assertTrue(movedIds.isEmpty())
        assertTrue(viewModel.selectedIds.value.isEmpty())
    }

    @Test
    fun testToggleSelection_rejectedWhenHasDownloadLinkIsFalse() {
        val trackId = 12345L
        val accepted = viewModel.toggleSelection(trackId, hasDownloadLink = false)
        assertFalse(accepted)
        assertFalse(viewModel.selectedIds.value.contains(trackId))
    }
}
