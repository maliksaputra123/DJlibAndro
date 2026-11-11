package com.djlibandro.ui.crates

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.mytag.TrackTags
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.rules.Timeout
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class CratesViewModelTest {

    @get:Rule
    val globalTimeout: Timeout = Timeout.seconds(15)

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var viewModel: CratesViewModel
    private lateinit var context: Context

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DjRepository(db)
        viewModel = CratesViewModel(
            repository = repository,
            ioDispatcher = testDispatcher,
            mainDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun testCratesList_reflectsInsertedCratesAndCounts() = runBlocking {
        val now = System.currentTimeMillis()
        val track1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 111L,
                title = "Track One",
                artist = "Artist A",
                permalinkUrl = "https://soundcloud.com/1",
                durationMs = 180000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val track2 = repository.insertTrack(
            TrackEntity(
                scTrackId = 222L,
                title = "Track Two",
                artist = "Artist B",
                permalinkUrl = "https://soundcloud.com/2",
                durationMs = 200000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )

        val crateId1 = repository.insertDownloadCrate("Crate 1")
        val crateId2 = repository.insertDownloadCrate("Crate 2")

        repository.addTrackToDownloadCrate(crateId1, track1)
        repository.addTrackToDownloadCrate(crateId1, track2)
        repository.addTrackToDownloadCrate(crateId2, track2)

        val crates = repository.getDownloadCratesWithCount().first()
        assertEquals(2, crates.size)

        val c1 = crates.find { it.id == crateId1 }
        val c2 = crates.find { it.id == crateId2 }
        assertNotNull(c1)
        assertNotNull(c2)
        assertEquals(2, c1?.trackCount)
        assertEquals(1, c2?.trackCount)
    }

    @Test
    fun testCreateAndDeleteCrate_tracksRemainInDatabase() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 333L,
                title = "Persistent Track",
                artist = "Artist C",
                permalinkUrl = "https://soundcloud.com/3",
                durationMs = 150000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val crateId = repository.insertDownloadCrate("To Delete")
        repository.addTrackToDownloadCrate(crateId, trackId)

        val tracksBefore = viewModel.getTracksForCrate(crateId).first()
        assertEquals(1, tracksBefore.size)

        val deleted = CompletableDeferred<Unit>()
        viewModel.deleteCrate(crateId) { deleted.complete(Unit) }
        withTimeout(5_000) { deleted.await() }

        val crateAfter = viewModel.getCrateById(crateId)
        assertNull(crateAfter)

        // The track itself MUST still exist in database
        val trackAfter = repository.getTrackById(trackId)
        assertNotNull(trackAfter)
        assertEquals("Persistent Track", trackAfter?.title)
    }

    @Test
    fun testRemoveTrackFromCrate_trackRemainsInDatabase() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 444L,
                title = "Keep In Queue",
                artist = "Artist D",
                permalinkUrl = "https://soundcloud.com/4",
                durationMs = 160000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val crateId = repository.insertDownloadCrate("Active Crate")
        repository.addTrackToDownloadCrate(crateId, trackId)

        viewModel.removeTrackFromCrate(crateId, trackId)

        val tracksAfter = withTimeout(5_000) {
            viewModel.getTracksForCrate(crateId).first { it.isEmpty() }
        }
        assertTrue(tracksAfter.isEmpty())

        // The track itself MUST still exist
        val trackAfter = repository.getTrackById(trackId)
        assertNotNull(trackAfter)
        assertEquals("Keep In Queue", trackAfter?.title)
    }

    @Test
    fun testExportCrate_writesJsonAndReturnsCount() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 555L,
                title = "Export Track",
                artist = "DJ Artist",
                permalinkUrl = "https://soundcloud.com/export",
                durationMs = 210000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.insertLink(
            LinkEntity(
                trackId = trackId,
                url = "https://hypeddit.com/track",
                kind = "download_button",
                category = "download",
                host = "hypeddit.com"
            )
        )
        val crateId = repository.insertDownloadCrate("Export Test Crate")
        repository.addTrackToDownloadCrate(crateId, trackId)

        val exportFile = File(tempFolder.root, "test_export.djcrate")
        val exportUri = Uri.fromFile(exportFile)

        val result = viewModel.exportCrate(context, exportUri, crateId, appVersionName = "1.5.0")
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull())

        assertTrue(exportFile.exists())
        val content = exportFile.readText(Charsets.UTF_8)
        assertTrue(content.contains("\"format\": \"djcrate\""))
        assertTrue(content.contains("\"schemaVersion\": 1"))
        assertTrue(content.contains("\"title\": \"Export Track\""))
        assertTrue(content.contains("https://hypeddit.com/track"))
    }

    @Test
    fun testSaveTags_updatesTrackTagsInCrate() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 777L,
                title = "Tagged Track",
                artist = "DJ Tagger",
                permalinkUrl = "https://soundcloud.com/tagger",
                durationMs = 210000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val crateId = repository.insertDownloadCrate("Tag Test Crate")
        repository.addTrackToDownloadCrate(crateId, trackId)

        val newTags = TrackTags(
            genre = "House",
            energy = "Peak",
            vocal = "Pop",
            status = "Proven"
        )
        viewModel.saveTags(trackId, newTags)

        val tracksInCrate = withTimeout(5_000) {
            viewModel.getTracksForCrate(crateId).first {
                it.isNotEmpty() && it[0].track.tagGenre == "House"
            }
        }
        assertEquals(1, tracksInCrate.size)
        val updatedTrack = tracksInCrate[0].track
        assertEquals("House", updatedTrack.tagGenre)
        assertEquals("Peak", updatedTrack.tagEnergy)
        assertEquals("Pop", updatedTrack.tagVocal)
        assertEquals("Proven", updatedTrack.tagStatus)
    }
}
