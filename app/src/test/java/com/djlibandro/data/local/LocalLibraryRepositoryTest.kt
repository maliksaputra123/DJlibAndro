package com.djlibandro.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.libcore.EventStore
import com.djlibandro.mytag.TrackTags
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LocalLibraryRepositoryTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var db: AppDatabase
    private lateinit var libRoot: File

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        libRoot = tempFolder.newFolder("DJLIB")
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun fakeTagWriter(writtenGenres: MutableList<Pair<String, String>>) = object : AudioTagWriter {
        override fun writeGenre(file: File, genre: String): TagWriteResult {
            writtenGenres.add(file.name to genre)
            return TagWriteResult.Written
        }

        override fun readBasicTags(file: File): BasicAudioTags =
            TagLibAudioTagWriter.parseFilenameFallback(file.nameWithoutExtension)
    }

    private fun writeSyntheticMp3(file: File, payloadByte: Byte) {
        file.parentFile?.mkdirs()
        file.writeBytes(byteArrayOf(0xFF.toByte(), 0xFB.toByte(), payloadByte, payloadByte, payloadByte))
    }

    @Test
    fun scanSkipsSeratoStemsAndExcludedDirsAndLogsMyTagEvents() = runBlocking {
        val fileLagu = File(libRoot, "FILE LAGU").apply { mkdirs() }
        val mp3 = File(fileLagu, "Fisher - Losing It.mp3")
        writeSyntheticMp3(mp3, 0x11)
        // AMD-012: .serato-stems must never be cataloged
        File(fileLagu, "Fisher - Losing It.serato-stems").writeBytes(byteArrayOf(1, 2, 3))
        // Excluded dir must never be cataloged
        writeSyntheticMp3(File(File(libRoot, "_KARANTINA"), "deleted.mp3"), 0x22)

        val writtenGenres = mutableListOf<Pair<String, String>>()
        val repo = LocalLibraryRepository(
            localTrackDao = db.localTrackDao(),
            tagWriter = fakeTagWriter(writtenGenres),
            libraryRootProvider = { libRoot },
            deviceIdProvider = { "poco_x8_pro" }
        )

        val summary = repo.scanLibrary()
        assertEquals(1, summary.scannedCount)
        assertEquals(1, summary.addedCount)

        val tracks = repo.observeAvailableTracks().first()
        assertEquals(1, tracks.size)
        assertEquals("FILE LAGU/Fisher - Losing It.mp3", tracks[0].relativePath)
        assertTrue(tracks[0].audioHash.startsWith("p1:"))

        // Update MyTag: GENRE written to file; GENRE+ENERGY+VOCAL+STATUS written to event log
        val res = repo.updateMyTags(
            tracks[0],
            TrackTags(genre = "Tech House", energy = "Peak", vocal = "Instrumental", status = "Proven")
        )
        assertEquals(TagWriteResult.Written, res.writeResult)
        assertEquals(listOf("Fisher - Losing It.mp3" to "Tech House"), writtenGenres)
        assertEquals(4, res.eventsWritten)

        val events = EventStore(libRoot, "poco_x8_pro").readAllEvents()
        assertEquals(4, events.size)
        assertTrue(events.all { it.type == "track.tagged" && it.dev == "poco_x8_pro" })
    }

    @Test
    fun downloadsAreImportedOnceAndOriginalsKept() = runBlocking {
        val downloads = tempFolder.newFolder("Download")
        val song = File(downloads, "Bicep - Glue.mp3")
        writeSyntheticMp3(song, 0x33)
        writeSyntheticMp3(File(File(downloads, "sub"), "Fisher - Stop It.mp3"), 0x44)
        File(downloads, "notes.pdf").writeBytes(byteArrayOf(1))
        File(downloads, "partial.mp3").writeBytes(ByteArray(0))
        val seen = InMemoryDownloadSeenStore()
        val repo = LocalLibraryRepository(
            localTrackDao = db.localTrackDao(),
            tagWriter = fakeTagWriter(mutableListOf()),
            libraryRootProvider = { libRoot },
            deviceIdProvider = { "poco_x8_pro" },
            downloadsDirProvider = { downloads },
            downloadSeenStore = seen
        )
        val resolver = ApplicationProvider.getApplicationContext<android.content.Context>().contentResolver

        val found = repo.findNewDownloads()
        assertEquals(2, found.size)

        val res = repo.importDownloads(resolver, found)
        assertEquals(2, res.added)
        assertEquals(0, res.failed)
        assertTrue("original stays in Download", song.isFile)
        val placed = File(libRoot, "FILE LAGU/_BARU").list().orEmpty().filter { !it.startsWith(".") }
        assertTrue("placed: $placed", placed.any { it.startsWith("Bicep - Glue") })
        val log = File(libRoot, "_HUB/events/poco_x8_pro.jsonl").readText()
        assertEquals(2, Regex("\"track.added\"").findAll(log).count())
        assertTrue(log.contains("\"type\":\"browser\""))

        // Second pass offers nothing (already handled).
        assertEquals(0, repo.findNewDownloads().size)
    }

    @Test
    fun songRemovedEarlierCanBeAddedAgainFromDownloads() = runBlocking {
        // P8: a song that was quarantined (row marked missing) must not block a new import.
        val fileLagu = File(libRoot, "FILE LAGU").apply { mkdirs() }
        val old = File(fileLagu, "Bicep - Glue.mp3")
        writeSyntheticMp3(old, 0x55)
        val downloads = tempFolder.newFolder("Download")
        val repo = LocalLibraryRepository(
            localTrackDao = db.localTrackDao(),
            tagWriter = fakeTagWriter(mutableListOf()),
            libraryRootProvider = { libRoot },
            deviceIdProvider = { "poco_x8_pro" },
            downloadsDirProvider = { downloads },
            downloadSeenStore = InMemoryDownloadSeenStore()
        )
        repo.scanLibrary()
        val oldUuid = repo.observeAvailableTracks().first().single().trackUuid
        assertTrue(old.delete()) // moved to _KARANTINA on another device
        repo.scanLibrary()
        assertEquals(0, repo.observeAvailableTracks().first().size)

        writeSyntheticMp3(File(downloads, "Bicep - Glue.mp3"), 0x55)
        val resolver = ApplicationProvider.getApplicationContext<android.content.Context>().contentResolver
        val res = repo.importDownloads(resolver, repo.findNewDownloads())
        assertEquals(1, res.added)
        assertEquals(0, res.alreadyInLibrary)
        val tracks = repo.observeAvailableTracks().first()
        assertEquals(1, tracks.size)
        assertTrue("new track id", tracks[0].trackUuid != oldUuid)
        assertTrue(File(libRoot, tracks[0].relativePath).isFile)

        // A song that is present is still a duplicate.
        writeSyntheticMp3(File(downloads, "again.mp3"), 0x55)
        assertEquals(1, repo.importDownloads(resolver, repo.findNewDownloads()).alreadyInLibrary)
    }

    @Test
    fun soundCloudLinkUsesSpecLinkStatus() = runBlocking {
        val repo = LocalLibraryRepository(
            localTrackDao = db.localTrackDao(),
            tagWriter = fakeTagWriter(mutableListOf()),
            libraryRootProvider = { libRoot },
            deviceIdProvider = { "poco_x8_pro" }
        )
        assertTrue(repo.addSoundCloudLink("https://soundcloud.com/fisher/losing-it").isSuccess)
        val log = File(libRoot, "_HUB/events/poco_x8_pro.jsonl").readText()
        assertTrue(log.contains("\"link_status\":\"unknown\""))
    }
}
