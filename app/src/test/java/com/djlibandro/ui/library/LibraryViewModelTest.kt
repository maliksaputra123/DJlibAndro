package com.djlibandro.ui.library

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.player.AudioPreviewPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import com.djlibandro.mytag.TrackTags
import org.junit.Before
import org.junit.Rule
import org.junit.rules.Timeout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LibraryViewModelTest {

    @get:Rule
    val globalTimeout: Timeout = Timeout.seconds(15)

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var soundCloudClient: SoundCloudClient
    private lateinit var player: com.djlibandro.player.FakeAudioPlayer
    private lateinit var viewModel: LibraryViewModel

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
        soundCloudClient = SoundCloudClient(client = mockClient, initialClientId = "test_client_id")
        player = com.djlibandro.player.FakeAudioPlayer()
        viewModel = LibraryViewModel(
            repository = repository,
            player = player,
            soundCloudClient = soundCloudClient,
            ioDispatcher = testDispatcher,
            mainDispatcher = testDispatcher,
            searchDebounceMillis = 0L
        )
    }

    @After
    fun tearDown() {
        player.release()
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun testCrateFilterAndSearch() = runBlocking {
        val now = System.currentTimeMillis()
        val trackA = repository.insertTrack(
            TrackEntity(
                scTrackId = 1001L,
                title = "Acid Sunrise",
                artist = "Solar",
                permalinkUrl = "https://soundcloud.com/solar",
                durationMs = 300000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val trackB = repository.insertTrack(
            TrackEntity(
                scTrackId = 1002L,
                title = "Deep Resonance",
                artist = "Sub Echo",
                permalinkUrl = "https://soundcloud.com/sub",
                durationMs = 320000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now + 1000
            )
        )

        val crateId = repository.insertCrate("Warm Up")
        repository.addTrackToCrate(crateId, trackA)

        // Wait for flow emission
        kotlinx.coroutines.delay(100)

        // Initial: All tracks in Library
        val allTrackIds = viewModel.orderedIds.first { it.size == 2 }
        assertEquals(2, allTrackIds.size)

        // Filter by Crate
        viewModel.selectCrate(crateId)
        kotlinx.coroutines.delay(100)
        val crateTrackIds = viewModel.orderedIds.first { it.size == 1 }
        assertEquals(1, crateTrackIds.size)
        assertEquals(trackA, crateTrackIds[0])

        // Reset crate filter
        viewModel.selectCrate(null)
        kotlinx.coroutines.delay(100)

        // Filter by Search Query (title)
        viewModel.setSearchQuery("Resonance")
        kotlinx.coroutines.delay(300)
        val searchTrackIds = viewModel.orderedIds.first { it.size == 1 }
        val searchTrack = repository.getTrackById(searchTrackIds[0])!!
        assertEquals("Deep Resonance", searchTrack.title)

        // Filter by Search Query (artist)
        viewModel.setSearchQuery("solar")
        kotlinx.coroutines.delay(300)
        val artistSearchIds = viewModel.orderedIds.first { it.size == 1 }
        val artistSearchTrack = repository.getTrackById(artistSearchIds[0])!!
        assertEquals("Acid Sunrise", artistSearchTrack.title)

        // Filter by Multi-word Search Query (artist + title)
        viewModel.setSearchQuery("solar acid")
        kotlinx.coroutines.delay(300)
        val multiWordSearchIds = viewModel.orderedIds.first { it.size == 1 }
        val multiWordTrack = repository.getTrackById(multiWordSearchIds[0])!!
        assertEquals("Acid Sunrise", multiWordTrack.title)
    }

    @Test
    fun testSortingOrders() = runBlocking {
        val now = System.currentTimeMillis()
        repository.insertTrack(
            TrackEntity(
                scTrackId = 2001L,
                title = "Zulu",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/zulu",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now,
                bpm = 130f,
                keyCamelot = "11B"
            )
        )
        repository.insertTrack(
            TrackEntity(
                scTrackId = 2002L,
                title = "Alpha",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/alpha",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now + 2000,
                bpm = 124f,
                keyCamelot = "8A"
            )
        )
        repository.insertTrack(
            TrackEntity(
                scTrackId = 2003L,
                title = "Beta",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/beta",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now + 1000,
                bpm = 128f,
                keyCamelot = "2A"
            )
        )
        repository.insertTrack(
            TrackEntity(
                scTrackId = 2004L,
                title = "Gamma",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/gamma",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now + 500,
                bpm = 126f,
                keyCamelot = null,
                keyMusical = "G# min" // Resolves to 1A
            )
        )

        kotlinx.coroutines.delay(100)

        // Sort by Date Added (descending)
        viewModel.setSortOrder(LibrarySortOrder.DATE_ADDED)
        kotlinx.coroutines.delay(100)
        val byDate = viewModel.orderedIds.first { it.size == 4 }.map { repository.getTrackById(it)!! }
        assertEquals("Alpha", byDate[0].title)
        assertEquals("Beta", byDate[1].title)
        assertEquals("Gamma", byDate[2].title)
        assertEquals("Zulu", byDate[3].title)

        // Sort by Title (A-Z)
        viewModel.setSortOrder(LibrarySortOrder.TITLE)
        kotlinx.coroutines.delay(100)
        val byTitle = viewModel.orderedIds.first { it.size == 4 }.map { repository.getTrackById(it)!! }
        assertEquals("Alpha", byTitle[0].title)
        assertEquals("Beta", byTitle[1].title)
        assertEquals("Gamma", byTitle[2].title)
        assertEquals("Zulu", byTitle[3].title)

        // Sort by Artist (A-Z)
        viewModel.setSortOrder(LibrarySortOrder.ARTIST)
        kotlinx.coroutines.delay(100)
        val byArtist = viewModel.orderedIds.first { it.size == 4 }
        assertEquals(4, byArtist.size)
    }



    @Test
    fun testCrateOperations() = runBlocking {
        var createSuccess = false
        var createError: String? = null

        viewModel.createCrate("Techno") { success, error ->
            createSuccess = success
            createError = error
        }
        kotlinx.coroutines.delay(100)
        assertTrue(createSuccess)
        assertNull(createError)

        val crates = viewModel.crates.first { it.isNotEmpty() }
        assertEquals(1, crates.size)
        val crateId = crates[0].id

        // Duplicate crate name rejected
        var dupSuccess = true
        viewModel.createCrate("Techno") { success, _ ->
            dupSuccess = success
        }
        kotlinx.coroutines.delay(100)
        assertFalse(dupSuccess)

        // Create second crate
        viewModel.createCrate("House") { _, _ -> }
        kotlinx.coroutines.delay(100)
        assertEquals(2, repository.getAllCrates().first().size)

        // Renaming to existing crate name rejected
        var dupRenameSuccess = true
        var dupRenameError: String? = null
        viewModel.renameCrate(crateId, "House") { success, error ->
            dupRenameSuccess = success
            dupRenameError = error
        }
        kotlinx.coroutines.delay(100)
        assertFalse(dupRenameSuccess)
        assertTrue(dupRenameError?.contains("already exists") == true)

        // Valid rename
        var renameSuccess = false
        viewModel.renameCrate(crateId, "Peak Techno") { success, _ ->
            renameSuccess = success
        }
        kotlinx.coroutines.delay(100)
        assertTrue(renameSuccess)
        val renamed = repository.getAllCrates().first().firstOrNull { it.id == crateId }
        assertEquals("Peak Techno", renamed?.name)

        // Delete crate
        viewModel.selectCrate(crateId)
        assertEquals(crateId, viewModel.selectedCrateId.value)
        viewModel.deleteCrate(crateId)
        kotlinx.coroutines.delay(100)
        assertNull(viewModel.selectedCrateId.value)
        assertEquals(1, repository.getAllCrates().first().size)
    }

    @Test
    fun testDeleteFromLibraryAndUndo() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 5001L,
                title = "Delete Target",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/track",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        viewModel.deleteFromLibrary(trackId)
        kotlinx.coroutines.delay(100)
        assertEquals("inbox", repository.getTrackById(trackId)?.state)

        viewModel.undoDeleteFromLibrary(trackId)
        kotlinx.coroutines.delay(100)
        assertEquals("library", repository.getTrackById(trackId)?.state)
    }

    @Test
    fun testPlayNextFallbackWhenNoCurrentOrNotMatching() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 6001L,
                title = "Library Next",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/next-lib",
                durationMs = 240000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        kotlinx.coroutines.delay(100)
        assertEquals(1, viewModel.orderedIds.value.size)

        viewModel.playNext()
        withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == trackId }
        }
        assertEquals(trackId, player.playerState.value.currentTrack?.id)
    }

    @Test
    fun testPlayPreviousInLibrary() = runBlocking {
        val now = System.currentTimeMillis()
        val t1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 7001L,
                title = "Song A",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/song-a",
                durationMs = 210000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now + 10
            )
        )
        val t2 = repository.insertTrack(
            TrackEntity(
                scTrackId = 7002L,
                title = "Song B",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/song-b",
                durationMs = 220000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        kotlinx.coroutines.delay(100)
        val list = viewModel.orderedIds.first { it.size == 2 }
        assertEquals(2, list.size)

        val track1 = repository.getTrackById(t1)!!
        val track2 = repository.getTrackById(t2)!!

        // Playing song B, playPrevious should go to song A
        player.playPreview(track2, "https://stream.example.com/b")
        assertEquals(track2.id, player.playerState.value.currentTrack?.id)

        viewModel.playPrevious()
        withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == track1.id }
        }
        assertEquals(track1.id, player.playerState.value.currentTrack?.id)
    }

    @Test
    fun testPlayPreviousFallbackWhenNotMatching() = runBlocking {
        val now = System.currentTimeMillis()
        val t1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 7099L,
                title = "Library Target",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/libtarget",
                durationMs = 210000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val foreignTrack = TrackEntity(
            id = 7777L,
            scTrackId = 7777L,
            title = "Foreign Track",
            artist = "Artist",
            permalinkUrl = "https://soundcloud.com/foreign",
            durationMs = 210000L,
            state = "inbox",
            addedAt = now,
            stateChangedAt = now
        )

        kotlinx.coroutines.delay(100)
        assertTrue(viewModel.orderedIds.value.isNotEmpty())

        player.playPreview(foreignTrack, "https://example.com/foreign")
        viewModel.playPrevious()
        withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == t1 }
        }
        assertEquals(t1, player.playerState.value.currentTrack?.id)
    }

    @Test
    fun testSaveTags() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 55513L,
                title = "Library Track For Tagging",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/ltrack",
                durationMs = 180000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val tags = TrackTags(genre = "Afro", energy = "Mid", vocal = "Indo", status = "Proven")
        viewModel.saveTags(trackId, tags)
        val updated = repository.getTrackById(trackId)
        assertNotNull(updated)
        assertEquals("Afro", updated?.tagGenre)
        assertEquals("Mid", updated?.tagEnergy)
        assertEquals("Indo", updated?.tagVocal)
        assertEquals("Proven", updated?.tagStatus)
    }

    @Test
    fun testLibraryPlaybackRoutesThroughPlaybackController_withShuffleAndArtistMap() = runBlocking {
        val now = System.currentTimeMillis()
        val t1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 90001L,
                title = "Lib A1",
                artist = "DJ Dominant",
                permalinkUrl = "https://soundcloud.com/lib1",
                durationMs = 180000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now + 30
            )
        )
        val t2 = repository.insertTrack(
            TrackEntity(
                scTrackId = 90002L,
                title = "Lib A2",
                artist = "DJ Dominant",
                permalinkUrl = "https://soundcloud.com/lib2",
                durationMs = 180000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now + 20
            )
        )
        val t3 = repository.insertTrack(
            TrackEntity(
                scTrackId = 90003L,
                title = "Lib B1",
                artist = "Resident B",
                permalinkUrl = "https://soundcloud.com/lib3",
                durationMs = 180000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now + 10
            )
        )

        val ids = viewModel.orderedIds.first { it.size == 3 }
        assertEquals(listOf(t1, t2, t3), ids)

        val firstTrack = repository.getTrackById(t1)!!
        viewModel.playbackController.toggleShuffle(true, kotlin.random.Random(1))
        viewModel.playPreview(firstTrack)

        kotlinx.coroutines.delay(150)
        assertEquals(
            com.djlibandro.player.PlaybackContextType.LIBRARY,
            viewModel.playbackController.activeContextType
        )
        assertEquals(ids, viewModel.playbackController.currentIds)

        viewModel.playNext()
        withTimeout(5000) {
            player.playerState.first { it.currentTrack?.id == t3 }
        }
        assertEquals(
            "With t1 & t2 both by DJ Dominant and t3 by Resident B, artist spread should choose t3 after t1",
            t3,
            player.playerState.value.currentTrack?.id
        )
    }
}
