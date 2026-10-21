package com.djlibandro.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.dao.CrateDao
import com.djlibandro.data.db.dao.LinkDao
import com.djlibandro.data.db.dao.SourceDao
import com.djlibandro.data.db.dao.TrackDao
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.CrateTrackCrossRef
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackSourceCrossRef
import com.djlibandro.data.links.LinkExtractor
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.SoundCloudScanner
import kotlinx.coroutines.CompletableDeferred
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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SourceDeletionTest {

    private lateinit var db: AppDatabase
    private lateinit var sourceDao: SourceDao
    private lateinit var trackDao: TrackDao
    private lateinit var linkDao: LinkDao
    private lateinit var crateDao: CrateDao
    private lateinit var repository: DjRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        sourceDao = db.sourceDao()
        trackDao = db.trackDao()
        linkDao = db.linkDao()
        crateDao = db.crateDao()
        repository = DjRepository(db)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun deleteSourceAndInboxTracks_deletesOnlyInboxTracksOfThatSource() = runBlocking {
        val now = System.currentTimeMillis()

        // 1. Setup Source A and Source B
        val sourceAId = sourceDao.insertSource(
            SourceEntity(scId = 101L, kind = "likes", title = "Source A", url = "https://soundcloud.com/sourceA", active = true)
        )
        val sourceBId = sourceDao.insertSource(
            SourceEntity(scId = 102L, kind = "likes", title = "Source B", url = "https://soundcloud.com/sourceB", active = true)
        )

        // 2. Setup Crate 1
        val crateId = crateDao.insertCrate(CrateEntity(name = "Crate 1", createdAt = now))

        // 3. Track 1: Inbox, only Source A, has link
        val track1Id = trackDao.insertTrack(
            TrackEntity(scTrackId = 1001L, title = "Track 1", artist = "Artist 1", permalinkUrl = "url1", durationMs = 180000L, state = "inbox", addedAt = now, stateChangedAt = now)
        )
        trackDao.insertTrackSourceCrossRef(TrackSourceCrossRef(trackId = track1Id, sourceId = sourceAId, actedAt = now))
        val link1Id = linkDao.insertLink(
            LinkEntity(trackId = track1Id, url = "https://download.com/1", kind = "description", category = "download", host = "download.com", status = "alive")
        )

        // 4. Track 2: Inbox, Source A AND Source B (shared)
        val track2Id = trackDao.insertTrack(
            TrackEntity(scTrackId = 1002L, title = "Track 2", artist = "Artist 2", permalinkUrl = "url2", durationMs = 180000L, state = "inbox", addedAt = now, stateChangedAt = now)
        )
        trackDao.insertTrackSourceCrossRef(TrackSourceCrossRef(trackId = track2Id, sourceId = sourceAId, actedAt = now))
        trackDao.insertTrackSourceCrossRef(TrackSourceCrossRef(trackId = track2Id, sourceId = sourceBId, actedAt = now))

        // 5. Track 3: Queue, only Source A
        val track3Id = trackDao.insertTrack(
            TrackEntity(scTrackId = 1003L, title = "Track 3", artist = "Artist 3", permalinkUrl = "url3", durationMs = 180000L, state = "queue", addedAt = now, stateChangedAt = now)
        )
        trackDao.insertTrackSourceCrossRef(TrackSourceCrossRef(trackId = track3Id, sourceId = sourceAId, actedAt = now))

        // 6. Track 4: Library, only Source A, in Crate 1
        val track4Id = trackDao.insertTrack(
            TrackEntity(scTrackId = 1004L, title = "Track 4", artist = "Artist 4", permalinkUrl = "url4", durationMs = 180000L, state = "library", addedAt = now, stateChangedAt = now)
        )
        trackDao.insertTrackSourceCrossRef(TrackSourceCrossRef(trackId = track4Id, sourceId = sourceAId, actedAt = now))
        crateDao.insertCrateTrackCrossRef(CrateTrackCrossRef(crateId = crateId, trackId = track4Id, addedAt = now))

        // Perform deletion of Source A and its inbox-only tracks
        repository.deleteSourceAndInboxTracks(sourceAId)

        // Verify Source A is deleted, Source B is still present
        assertNull(sourceDao.getSourceById(sourceAId))
        assertNotNull(sourceDao.getSourceById(sourceBId))

        // Track 1 (inbox-only of Source A) must be deleted along with its links
        assertNull(trackDao.getTrackById(track1Id))
        val linksForTrack1 = linkDao.getLinksForTrack(track1Id).first()
        assertTrue(linksForTrack1.isEmpty())

        // Track 2 (inbox, but also belongs to Source B) must NOT be deleted
        val remainingTrack2 = trackDao.getTrackById(track2Id)
        assertNotNull(remainingTrack2)
        assertEquals("inbox", remainingTrack2?.state)

        // Track 3 (Queue) must NOT be deleted
        val remainingTrack3 = trackDao.getTrackById(track3Id)
        assertNotNull(remainingTrack3)
        assertEquals("queue", remainingTrack3?.state)

        // Track 4 (Library) must NOT be deleted, and its crate mapping must be intact
        val remainingTrack4 = trackDao.getTrackById(track4Id)
        assertNotNull(remainingTrack4)
        assertEquals("library", remainingTrack4?.state)
        val crateTracks = crateDao.getTracksForCrate(crateId).first()
        assertEquals(1, crateTracks.size)
        assertEquals(track4Id, crateTracks[0].id)
    }

    @Test
    fun cancelAllScansAndJoin_stopsScanAllActiveSourcesAndClearsError() = runBlocking {
        val latch = CompletableDeferred<Unit>()
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                runBlocking {
                    withTimeout(30_000) {
                        latch.await()
                    }
                }
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("""{"collection":[],"next_href":null}""".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val source = SourceEntity(scId = 201L, kind = "likes", title = "Active Source", url = "url", active = true)
        sourceDao.insertSource(source)

        val client = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, client, LinkExtractor())

        val job = scanner.scanAllActiveSources()
        // Wait until scanning starts
        withTimeout(30_000) {
            while (!scanner.scanProgress.value.isScanning) {
                kotlinx.coroutines.delay(10)
            }
        }

        scanner.cancelAllScansAndJoin()
        latch.complete(Unit)

        assertFalse(scanner.scanProgress.value.isScanning)
        assertNull(scanner.scanProgress.value.error)
        assertTrue(job.isCancelled)
    }

    @Test
    fun cancelAllScansAndJoin_stopsScanOneSourceAndClearsError() = runBlocking {
        val latch = CompletableDeferred<Unit>()
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                runBlocking {
                    withTimeout(30_000) {
                        latch.await()
                    }
                }
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("""{"collection":[],"next_href":null}""".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val source = SourceEntity(scId = 202L, kind = "likes", title = "Single Source", url = "url", active = true)
        val sId = sourceDao.insertSource(source)
        val insertedSource = source.copy(id = sId)

        val client = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, client, LinkExtractor())

        val job = scanner.scanOneSource(insertedSource)
        // Wait until scanning starts
        withTimeout(30_000) {
            while (!scanner.scanProgress.value.isScanning) {
                kotlinx.coroutines.delay(10)
            }
        }

        scanner.cancelAllScansAndJoin()
        latch.complete(Unit)

        assertFalse(scanner.scanProgress.value.isScanning)
        assertNull(scanner.scanProgress.value.error)
        assertTrue(job.isCancelled)
    }
}
