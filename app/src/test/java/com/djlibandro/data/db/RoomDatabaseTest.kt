package com.djlibandro.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.dao.CrateDao
import com.djlibandro.data.db.dao.LinkDao
import com.djlibandro.data.db.dao.SettingsDao
import com.djlibandro.data.db.dao.SourceDao
import com.djlibandro.data.db.dao.TrackDao
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.CrateTrackCrossRef
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.SettingEntity
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackSourceCrossRef
import com.djlibandro.data.repo.DjRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class RoomDatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var sourceDao: SourceDao
    private lateinit var trackDao: TrackDao
    private lateinit var linkDao: LinkDao
    private lateinit var crateDao: CrateDao
    private lateinit var settingsDao: SettingsDao
    private lateinit var repository: DjRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        sourceDao = db.sourceDao()
        trackDao = db.trackDao()
        linkDao = db.linkDao()
        crateDao = db.crateDao()
        settingsDao = db.settingsDao()
        repository = DjRepository(db)
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testSourceInsertAndQuery() = runBlocking {
        val source = SourceEntity(
            scId = 12345L,
            kind = "likes",
            title = "Test User Likes",
            url = "https://soundcloud.com/test/likes",
            active = true
        )
        val id = sourceDao.insertSource(source)
        assertTrue(id > 0)

        val retrieved = sourceDao.getSourceById(id)
        assertNotNull(retrieved)
        assertEquals("Test User Likes", retrieved?.title)
        assertEquals("likes", retrieved?.kind)

        // Unique constraint check: duplicate (sc_id, kind) returns -1 on IGNORE
        val duplicateSource = source.copy(id = 0, title = "Duplicate")
        val duplicateId = sourceDao.insertSource(duplicateSource)
        assertEquals(-1L, duplicateId)
    }

    @Test
    fun testTrackLifecycleAndStateTransitions() = runBlocking {
        val now = System.currentTimeMillis()
        val track = TrackEntity(
            scTrackId = 987654L,
            title = "Banger Track",
            artist = "Underground DJ",
            permalinkUrl = "https://soundcloud.com/dj/banger",
            durationMs = 240000L,
            state = "inbox",
            addedAt = now,
            stateChangedAt = now
        )
        val trackId = trackDao.insertTrack(track)
        assertTrue(trackId > 0)

        // Initial state is inbox
        val inboxTracks = trackDao.getTracksByState("inbox").first()
        assertEquals(1, inboxTracks.size)
        assertEquals("Banger Track", inboxTracks[0].title)

        // State transition: Inbox -> Queue
        val queueTime = now + 1000
        trackDao.updateTrackState(trackId, "queue", queueTime)
        assertEquals(0, trackDao.getTracksByState("inbox").first().size)
        val queueTracks = trackDao.getTracksByState("queue").first()
        assertEquals(1, queueTracks.size)
        assertEquals(trackId, queueTracks[0].id)

        // State transition: Queue -> Library
        val libraryTime = now + 2000
        trackDao.updateTrackState(trackId, "library", libraryTime)
        assertEquals(0, trackDao.getTracksByState("queue").first().size)
        val libraryTracks = trackDao.getTracksByState("library").first()
        assertEquals(1, libraryTracks.size)

        // Unique constraint check: duplicate sc_track_id returns -1
        val duplicateTrack = track.copy(id = 0, title = "Duplicate Track")
        val duplicateId = trackDao.insertTrack(duplicateTrack)
        assertEquals(-1L, duplicateId)
    }

    @Test
    fun testManualBpmAndKeyProtection() = runBlocking {
        val now = System.currentTimeMillis()
        val track = TrackEntity(
            scTrackId = 555L,
            title = "Melodic House",
            artist = "Artist",
            permalinkUrl = "https://soundcloud.com/track",
            durationMs = 180000L,
            state = "library",
            addedAt = now,
            stateChangedAt = now
        )
        val trackId = trackDao.insertTrack(track)

        // Manual edit overrides
        trackDao.updateTrackBpmManual(trackId, 128.0f)
        trackDao.updateTrackKeyManual(trackId, "8A", "A min")

        val edited = trackDao.getTrackById(trackId)
        assertNotNull(edited)
        assertEquals(128.0f, edited?.bpm)
        assertTrue(edited?.bpmManual == true)
        assertEquals("8A", edited?.keyCamelot)
        assertEquals("A min", edited?.keyMusical)
        assertTrue(edited?.keyManual == true)

        // Automated analysis should NOT overwrite manual BPM and Key
        trackDao.updateTrackAnalysisResult(
            id = trackId,
            bpm = 124.0f,
            camelot = "4A",
            musical = "F min",
            status = "done"
        )

        val protectedTrack = trackDao.getTrackById(trackId)
        assertEquals(128.0f, protectedTrack?.bpm)
        assertEquals("8A", protectedTrack?.keyCamelot)
        assertEquals("A min", protectedTrack?.keyMusical)
        assertEquals("done", protectedTrack?.analysisStatus)
    }

    @Test
    fun testLinksAndCascadingDelete() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = trackDao.insertTrack(
            TrackEntity(
                scTrackId = 111L,
                title = "Link Test Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/track",
                durationMs = 200000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )

        // Insert download link
        val dlLinkId = linkDao.insertLink(
            LinkEntity(
                trackId = trackId,
                url = "https://hypeddit.com/track/free",
                kind = "description",
                category = "download",
                host = "hypeddit.com",
                status = "unchecked"
            )
        )
        assertTrue(dlLinkId > 0)

        // Insert social link
        val socialLinkId = linkDao.insertLink(
            LinkEntity(
                trackId = trackId,
                url = "https://instagram.com/artist",
                kind = "description",
                category = "social",
                host = "instagram.com",
                status = "unchecked"
            )
        )
        assertTrue(socialLinkId > 0)

        // Verify categories
        val dlLinks = linkDao.getDownloadLinksForTrack(trackId).first()
        assertEquals(1, dlLinks.size)
        assertEquals("hypeddit.com", dlLinks[0].host)

        val socialLinks = linkDao.getSocialLinksForTrack(trackId).first()
        assertEquals(1, socialLinks.size)
        assertEquals("instagram.com", socialLinks[0].host)

        // Test cascading delete: Deleting the track must automatically cascade-delete all its links
        val track = trackDao.getTrackById(trackId)
        assertNotNull(track)
        trackDao.deleteTrack(track!!)

        val remainingLinks = linkDao.getLinksForTrack(trackId).first()
        assertEquals(0, remainingLinks.size)
    }

    @Test
    fun testCratesAndManyToManyRelations() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = trackDao.insertTrack(
            TrackEntity(
                scTrackId = 222L,
                title = "Peak Time Techno",
                artist = "DJ",
                permalinkUrl = "https://soundcloud.com/dj/techno",
                durationMs = 360000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        val crateId = crateDao.insertCrate(
            CrateEntity(name = "Peak Time", createdAt = now)
        )
        assertTrue(crateId > 0)

        // Add track to crate
        crateDao.insertCrateTrackCrossRef(
            CrateTrackCrossRef(crateId = crateId, trackId = trackId, addedAt = now)
        )

        val crateTracks = crateDao.getTracksForCrate(crateId).first()
        assertEquals(1, crateTracks.size)
        assertEquals("Peak Time Techno", crateTracks[0].title)

        val trackCrates = crateDao.getCratesForTrack(trackId).first()
        assertEquals(1, trackCrates.size)
        assertEquals("Peak Time", trackCrates[0].name)

        // Remove track from crate
        crateDao.removeTrackFromCrate(crateId, trackId)
        assertEquals(0, crateDao.getTracksForCrate(crateId).first().size)
    }

    @Test
    fun testSettingsDao() = runBlocking {
        settingsDao.set(SettingEntity("sc_client_id", "test_client_id_123"))
        assertEquals("test_client_id_123", settingsDao.get("sc_client_id"))

        // Update/replace
        settingsDao.set(SettingEntity("sc_client_id", "updated_client_id_456"))
        assertEquals("updated_client_id_456", settingsDao.get("sc_client_id"))

        settingsDao.delete("sc_client_id")
        assertNull(settingsDao.get("sc_client_id"))
    }

    @Test
    fun testTracksByStateHasLinkFilter() = runBlocking {
        val now = System.currentTimeMillis()
        val trackWithDl = trackDao.insertTrack(
            TrackEntity(
                scTrackId = 301L,
                title = "Track With Download",
                artist = "Artist 1",
                permalinkUrl = "https://soundcloud.com/1",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val trackWithSocialOnly = trackDao.insertTrack(
            TrackEntity(
                scTrackId = 302L,
                title = "Track With Social Only",
                artist = "Artist 2",
                permalinkUrl = "https://soundcloud.com/2",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now - 1000
            )
        )
        val trackWithNoLinks = trackDao.insertTrack(
            TrackEntity(
                scTrackId = 303L,
                title = "Track With No Links",
                artist = "Artist 3",
                permalinkUrl = "https://soundcloud.com/3",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now - 2000
            )
        )

        // Add download link to track 1
        linkDao.insertLink(
            LinkEntity(
                trackId = trackWithDl,
                url = "https://hypeddit.com/track301",
                kind = "description",
                category = "download",
                host = "hypeddit.com"
            )
        )

        // Add social link to track 2
        linkDao.insertLink(
            LinkEntity(
                trackId = trackWithSocialOnly,
                url = "https://instagram.com/artist2",
                kind = "description",
                category = "social",
                host = "instagram.com"
            )
        )

        val allInbox = trackDao.getTracksByState("inbox").first()
        assertEquals(3, allInbox.size)

        val hasLinkInbox = trackDao.getTracksByStateHasLink("inbox").first()
        assertEquals(1, hasLinkInbox.size)
        assertEquals("Track With Download", hasLinkInbox[0].title)
    }

    @Test
    fun testSourceTrackCountAndRelationships() = runBlocking {
        val now = System.currentTimeMillis()
        val sourceId = sourceDao.insertSource(
            SourceEntity(
                scId = 99999L,
                kind = "likes",
                title = "DJ Favorites",
                url = "https://soundcloud.com/favs"
            )
        )
        val trackA = trackDao.insertTrack(
            TrackEntity(
                scTrackId = 401L,
                title = "Track Alpha",
                artist = "DJ Alpha",
                permalinkUrl = "https://soundcloud.com/alpha",
                durationMs = 210000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val trackB = trackDao.insertTrack(
            TrackEntity(
                scTrackId = 402L,
                title = "Track Beta",
                artist = "DJ Beta",
                permalinkUrl = "https://soundcloud.com/beta",
                durationMs = 220000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )

        trackDao.insertTrackSourceCrossRef(TrackSourceCrossRef(trackA, sourceId))
        trackDao.insertTrackSourceCrossRef(TrackSourceCrossRef(trackB, sourceId))

        assertEquals(2, sourceDao.countTracksForSource(sourceId))
        assertEquals(2, sourceDao.getTrackCountForSource(sourceId).first())

        val sourcesForA = sourceDao.getSourcesForTrack(trackA).first()
        assertEquals(1, sourcesForA.size)
        assertEquals("DJ Favorites", sourcesForA[0].title)

        // Delete source: Cross references should be removed, but tracks themselves must remain intact
        sourceDao.deleteSourceById(sourceId)
        assertEquals(0, sourceDao.countTracksForSource(sourceId))
        assertNotNull(trackDao.getTrackById(trackA))
        assertNotNull(trackDao.getTrackById(trackB))
    }

    @Test
    fun testSearchTracks() = runBlocking {
        val now = System.currentTimeMillis()
        trackDao.insertTrack(
            TrackEntity(
                scTrackId = 501L,
                title = "Solaris Dreams",
                artist = "Space Odyssey",
                permalinkUrl = "https://soundcloud.com/solaris",
                durationMs = 300000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )
        trackDao.insertTrack(
            TrackEntity(
                scTrackId = 502L,
                title = "Lunar Eclipse",
                artist = "Orbit Echo",
                permalinkUrl = "https://soundcloud.com/lunar",
                durationMs = 310000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )

        val titleResult = trackDao.searchTracksByState("library", "Solaris").first()
        assertEquals(1, titleResult.size)
        assertEquals("Solaris Dreams", titleResult[0].title)

        val artistResult = trackDao.searchTracksByState("library", "Orbit").first()
        assertEquals(1, artistResult.size)
        assertEquals("Lunar Eclipse", artistResult[0].title)

        val emptyResult = trackDao.searchTracksByState("library", "Nonexistent").first()
        assertEquals(0, emptyResult.size)
    }

    @Test
    fun testCrateCascadingDelete() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = trackDao.insertTrack(
            TrackEntity(
                scTrackId = 601L,
                title = "Deep Minimal",
                artist = "Producer",
                permalinkUrl = "https://soundcloud.com/minimal",
                durationMs = 400000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )
        val crateId = crateDao.insertCrate(
            CrateEntity(name = "Late Night", createdAt = now)
        )
        crateDao.insertCrateTrackCrossRef(CrateTrackCrossRef(crateId, trackId, now))

        assertEquals(1, crateDao.getCratesForTrack(trackId).first().size)

        // Delete crate: Cross reference must be cascade deleted, track remains
        val crate = crateDao.getCrateById(crateId)
        assertNotNull(crate)
        crateDao.deleteCrate(crate!!)

        assertEquals(0, crateDao.getCratesForTrack(trackId).first().size)
        assertNotNull(trackDao.getTrackById(trackId))
    }

    @Test
    fun testCrateRenameAndManagement() = runBlocking {
        val now = System.currentTimeMillis()
        val crateId = repository.insertCrate("Old Crate Name")
        assertTrue(crateId > 0)

        // Duplicate name rejected
        val duplicateId = repository.insertCrate("Old Crate Name")
        assertEquals(-1L, duplicateId)

        // Rename
        val renameSuccess = repository.renameCrate(crateId, "New Crate Name")
        assertTrue(renameSuccess)
        val updated = crateDao.getCrateById(crateId)
        assertEquals("New Crate Name", updated?.name)

        // Duplicate rename rejected
        val secondCrateId = repository.insertCrate("Another Crate")
        assertTrue(secondCrateId > 0)
        val dupRename = repository.renameCrate(crateId, "Another Crate")
        assertFalse(dupRename)
        assertEquals("New Crate Name", crateDao.getCrateById(crateId)?.name)

        // Add track to crate
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 701L,
                title = "Crate Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/crate",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToCrate(crateId, trackId)

        val crateTrackIds = repository.getTrackIdsForCrate(crateId).first()
        assertEquals(listOf(trackId), crateTrackIds)

        val trackCrateIds = repository.getCrateIdsForTrackSync(trackId)
        assertEquals(listOf(crateId), trackCrateIds)

        val allCrateTracks = repository.getAllCrateTracks().first()
        assertEquals(1, allCrateTracks.size)

        val trackCount = repository.getTrackCountForCrate(crateId).first()
        assertEquals(1, trackCount)

        // Remove track from crate
        repository.removeTrackFromCrate(crateId, trackId)
        assertEquals(0, repository.getCrateIdsForTrackSync(trackId).size)

        // Delete crate by ID
        repository.deleteCrateById(crateId)
        assertNull(crateDao.getCrateById(crateId))
    }

    @Test
    fun testAnalysisStatusAndPendingCount() = runBlocking {
        val now = System.currentTimeMillis()
        val trackA = repository.insertTrack(
            TrackEntity(
                scTrackId = 801L,
                title = "Track A",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/a",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now,
                analysisStatus = "pending"
            )
        )
        val trackB = repository.insertTrack(
            TrackEntity(
                scTrackId = 802L,
                title = "Track B",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/b",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now,
                analysisStatus = "done"
            )
        )

        assertEquals(1, repository.getPendingAnalysisCount().first())

        // Update track B to pending (e.g. re-analyze)
        repository.updateTrackAnalysisStatus(trackB, "pending")
        assertEquals(2, repository.getPendingAnalysisCount().first())

        // Update track A to done
        repository.updateTrackAnalysisStatus(trackA, "done")
        assertEquals(1, repository.getPendingAnalysisCount().first())
    }

    @Test
    fun testSettingsFlow() = runBlocking {
        assertEquals(null, repository.getSettingFlow("analysis_paused").first())

        repository.setSetting("analysis_paused", "true")
        assertEquals("true", repository.getSettingFlow("analysis_paused").first())

        repository.setSetting("analysis_paused", "false")
        assertEquals("false", repository.getSettingFlow("analysis_paused").first())
    }

    @Test
    fun testQueueAndLibraryWithLinks() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 901L,
                title = "Queue Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/q",
                durationMs = 200000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )

        repository.insertLink(
            LinkEntity(
                trackId = trackId,
                url = "https://pumpyoursound.com/track/123",
                kind = "buy_link",
                category = "download",
                host = "pumpyoursound.com",
                status = "alive"
            )
        )

        val queueWithLinks = repository.getQueueTracksWithLinks().first()
        assertEquals(1, queueWithLinks.size)
        assertEquals("Queue Track", queueWithLinks[0].track.title)
        assertEquals(1, queueWithLinks[0].links.size)

        // Move to library
        repository.updateTrackState(trackId, "library")
        assertEquals(0, repository.getQueueTracksWithLinks().first().size)
        val libraryWithLinks = repository.getLibraryTracksWithLinks().first()
        assertEquals(1, libraryWithLinks.size)
        assertEquals("Queue Track", libraryWithLinks[0].track.title)
    }

    @Test
    fun testM5TrackAnalysisDaoAndRepoQueries() = runBlocking {
        val now = System.currentTimeMillis()
        val trackId1 = repository.insertTrack(
            TrackEntity(
                scTrackId = 501L,
                title = "Track A",
                artist = "Artist A",
                permalinkUrl = "https://soundcloud.com/artist/a",
                durationMs = 180000L,
                state = "library",
                addedAt = now,
                stateChangedAt = 1000L,
                bpm = 124.0f,
                bpmManual = false,
                keyCamelot = "7A",
                keyMusical = "D min",
                keyManual = false,
                analysisStatus = "pending"
            )
        )
        val trackId2 = repository.insertTrack(
            TrackEntity(
                scTrackId = 502L,
                title = "Track B",
                artist = "Artist B",
                permalinkUrl = "https://soundcloud.com/artist/b",
                durationMs = 190000L,
                state = "library",
                addedAt = now,
                stateChangedAt = 2000L,
                bpm = 130.0f,
                bpmManual = true, // Manual BPM
                keyCamelot = "11B",
                keyMusical = "A maj",
                keyManual = true, // Manual Key
                analysisStatus = "pending"
            )
        )

        // 1. Pending count should be 2
        assertEquals(2, repository.getPendingAnalysisCount().first())

        // 2. FIFO order: Track A (stateChangedAt = 1000) should be returned first
        val firstPending = repository.getNextPendingLibraryTrack()
        assertNotNull(firstPending)
        assertEquals(trackId1, firstPending?.id)

        // 3. Mark Track A as analyzing
        repository.updateTrackAnalysisStatus(trackId1, "analyzing")
        val analyzing = repository.getCurrentlyAnalyzingTrack()
        assertNotNull(analyzing)
        assertEquals(trackId1, analyzing?.id)

        // 4. Update analysis result for Track A
        repository.updateTrackAnalysisResult(trackId1, 126.0f, "8A", "A min", "done")
        val updatedA = repository.getTrackById(trackId1)
        assertEquals("done", updatedA?.analysisStatus)
        assertEquals(126.0f, updatedA?.bpm ?: 0f, 0.01f)
        assertEquals("8A", updatedA?.keyCamelot)
        assertEquals("A min", updatedA?.keyMusical)

        // 5. Update analysis result for Track B (which has manual values)
        // Analyzer outputs 140.0 BPM and 2A, but Track B has bpmManual = 1 and keyManual = 1
        repository.updateTrackAnalysisResult(trackId2, 140.0f, "2A", "E♭ min", "done")
        val updatedB = repository.getTrackById(trackId2)
        assertEquals("done", updatedB?.analysisStatus)
        assertEquals(130.0f, updatedB?.bpm ?: 0f, 0.01f) // Preserved!
        assertEquals("11B", updatedB?.keyCamelot) // Preserved!
        assertEquals("A maj", updatedB?.keyMusical) // Preserved!

        // 6. Test resetAnalyzingToPending
        val trackId3 = repository.insertTrack(
            TrackEntity(
                scTrackId = 503L,
                title = "Track C",
                artist = "Artist C",
                permalinkUrl = "https://soundcloud.com/artist/c",
                durationMs = 180000L,
                state = "library",
                addedAt = now,
                stateChangedAt = 3000L,
                analysisStatus = "analyzing"
            )
        )
        assertEquals(trackId3, repository.getCurrentlyAnalyzingTrack()?.id)
        repository.resetAnalyzingToPending()
        assertNull(repository.getCurrentlyAnalyzingTrack())
        assertEquals("pending", repository.getTrackById(trackId3)?.analysisStatus)

        // 7. Test getNextPendingLibraryTrack with exclusion
        val nextWithExclude = repository.getNextPendingLibraryTrack(listOf(trackId2))
        assertEquals(trackId3, nextWithExclude?.id)
    }

    @Test
    fun testCheckAndPerformFix3RescanReset() = runBlocking {
        val s1 = SourceEntity(
            scId = 111L,
            kind = "likes",
            title = "Source 1",
            url = "https://soundcloud.com/user1/likes",
            newestSeenScTrackId = 555L,
            resumeCursor = "cursor_abc",
            pendingNewestScTrackId = 666L,
            lastScanAt = 123456789L
        )
        val s2 = SourceEntity(
            scId = 222L,
            kind = "tracks",
            title = "Source 2",
            url = "https://soundcloud.com/user2/tracks",
            newestSeenScTrackId = 777L,
            resumeCursor = "cursor_xyz",
            pendingNewestScTrackId = 888L
        )
        val id1 = repository.insertSource(s1)
        val id2 = repository.insertSource(s2)

        // Ensure initially non-null markers
        var fetched1 = repository.getAllSources().first().find { it.id == id1 }!!
        var fetched2 = repository.getAllSources().first().find { it.id == id2 }!!
        assertEquals(555L, fetched1.newestSeenScTrackId)
        assertEquals("cursor_abc", fetched1.resumeCursor)
        assertEquals(666L, fetched1.pendingNewestScTrackId)
        assertEquals(123456789L, fetched1.lastScanAt)

        // Initial check: fix3_rescan_sources_done is not set
        assertNull(repository.getSetting("fix3_rescan_sources_done"))

        // Run checkAndPerformFix3RescanReset
        repository.checkAndPerformFix3RescanReset()

        // Setting should be marked as true
        assertEquals("true", repository.getSetting("fix3_rescan_sources_done"))

        // Markers must be reset to NULL
        fetched1 = repository.getAllSources().first().find { it.id == id1 }!!
        fetched2 = repository.getAllSources().first().find { it.id == id2 }!!
        assertNull(fetched1.newestSeenScTrackId)
        assertNull(fetched1.resumeCursor)
        assertNull(fetched1.pendingNewestScTrackId)
        assertNull(fetched2.newestSeenScTrackId)
        assertNull(fetched2.resumeCursor)
        assertNull(fetched2.pendingNewestScTrackId)
        // Metadata intact
        assertEquals("Source 1", fetched1.title)
        assertEquals("Source 2", fetched2.title)
        assertEquals(123456789L, fetched1.lastScanAt)

        // Simulate subsequent scan completing and updating scan markers
        repository.completeScan(id1, 999L)
        fetched1 = repository.getAllSources().first().find { it.id == id1 }!!
        assertEquals(999L, fetched1.newestSeenScTrackId)

        // Calling checkAndPerformFix3RescanReset again is a no-op because setting is already "true"
        repository.checkAndPerformFix3RescanReset()
        fetched1 = repository.getAllSources().first().find { it.id == id1 }!!
        assertEquals(999L, fetched1.newestSeenScTrackId)
    }

    @Test
    fun updateTracksState_movesOnlyMatchingFromState() = runBlocking {
        val now = 1000L
        val t1 = TrackEntity(scTrackId = 101L, title = "T1", artist = "A", permalinkUrl = "p1", durationMs = 1000, state = "inbox", addedAt = now, stateChangedAt = now)
        val t2 = TrackEntity(scTrackId = 102L, title = "T2", artist = "A", permalinkUrl = "p2", durationMs = 1000, state = "queue", addedAt = now, stateChangedAt = now)
        val t3 = TrackEntity(scTrackId = 103L, title = "T3", artist = "A", permalinkUrl = "p3", durationMs = 1000, state = "inbox", addedAt = now, stateChangedAt = now)
        val id1 = trackDao.insertTrack(t1)
        val id2 = trackDao.insertTrack(t2)
        val id3 = trackDao.insertTrack(t3)

        val updatedCount = repository.updateTracksState(listOf(id1, id2, id3), newState = "queue", fromState = "inbox")
        assertEquals(2, updatedCount)

        val fetched1 = trackDao.getTrackById(id1)!!
        val fetched2 = trackDao.getTrackById(id2)!!
        val fetched3 = trackDao.getTrackById(id3)!!

        assertEquals("queue", fetched1.state)
        assertTrue(fetched1.stateChangedAt > now)

        assertEquals("queue", fetched2.state)
        assertEquals(now, fetched2.stateChangedAt)

        assertEquals("queue", fetched3.state)
        assertTrue(fetched3.stateChangedAt > now)
        assertEquals(fetched1.stateChangedAt, fetched3.stateChangedAt)
    }

    @Test
    fun updateTracksState_handlesMoreThan999Ids() = runBlocking {
        val now = 1000L
        val ids = mutableListOf<Long>()
        repository.inTransaction {
            for (i in 1..1200) {
                val t = TrackEntity(
                    scTrackId = 100000L + i,
                    title = "Track $i",
                    artist = "Artist",
                    permalinkUrl = "p$i",
                    durationMs = 1000,
                    state = "inbox",
                    addedAt = now,
                    stateChangedAt = now
                )
                ids.add(trackDao.insertTrack(t))
            }
        }
        assertEquals(1200, ids.size)

        val updatedCount = repository.updateTracksState(ids, newState = "queue", fromState = "inbox")
        assertEquals(1200, updatedCount)

        val queueCount = trackDao.getTracksByState("queue").first().size
        assertEquals(1200, queueCount)
    }

    @Test
    fun updateTracksState_emptyIds_returnsZeroWithoutRunningQuery() = runBlocking {
        val updatedCount = repository.updateTracksState(emptyList(), newState = "queue", fromState = "inbox")
        assertEquals(0, updatedCount)
    }
}
