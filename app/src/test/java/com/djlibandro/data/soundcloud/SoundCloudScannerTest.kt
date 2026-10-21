package com.djlibandro.data.soundcloud

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.links.LinkExtractor
import com.djlibandro.data.repo.DjRepository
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
class SoundCloudScannerTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: DjRepository
    private lateinit var linkExtractor: LinkExtractor

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DjRepository(db)
        linkExtractor = LinkExtractor()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun processTrackItem_insertsTrackAndLinks() = runBlocking {
        val scanner = SoundCloudScanner(
            repository = repository,
            soundCloudClient = SoundCloudClient(),
            linkExtractor = linkExtractor
        )

        val source = SourceEntity(
            id = 1L,
            scId = 999L,
            kind = "likes",
            title = "Test Likes",
            url = "https://soundcloud.com/testuser"
        )
        val sourceId = repository.insertSource(source)

        val trackDto = SoundCloudTrackDto(
            id = 777L,
            title = "Midnight Drive",
            user = SoundCloudUserDto(id = 88L, username = "NightArtist"),
            artwork_url = "https://example.com/art.jpg",
            permalink_url = "https://soundcloud.com/nightartist/midnight-drive",
            duration = 240000L,
            downloadable = true,
            download_url = "https://api-v2.soundcloud.com/tracks/777/download",
            purchase_url = "https://hypeddit.com/nightartist/midnight",
            description = "Download here: https://hypeddit.com/nightartist/midnight"
        )

        val inserted = scanner.saveTrackItem(trackDto, sourceId)
        assertEquals(true, inserted)

        val tracks = repository.getInboxTracks().first()
        assertEquals(1, tracks.size)
        assertEquals("Midnight Drive", tracks[0].title)
        assertEquals(777L, tracks[0].scTrackId)

        // Check track_sources
        val sourcesForTrack = repository.getSourcesForTrack(tracks[0].id).first()
        assertEquals(1, sourcesForTrack.size)
        assertEquals(sourceId, sourcesForTrack[0].id)

        // Check links
        val links = repository.getLinksForTrack(tracks[0].id).first()
        assertEquals(2, links.size) // download_button + buy_link (hypeddit deduplicated)
    }

    @Test
    fun processTrackItem_existingTrackInQueue_keepsQueueStateAndAddsSourceRelation() = runBlocking {
        val scanner = SoundCloudScanner(
            repository = repository,
            soundCloudClient = SoundCloudClient(),
            linkExtractor = linkExtractor
        )

        val source1Id = repository.insertSource(SourceEntity(scId = 1L, kind = "likes", title = "Source 1", url = "https://soundcloud.com/1"))
        val source2Id = repository.insertSource(SourceEntity(scId = 2L, kind = "reposts", title = "Source 2", url = "https://soundcloud.com/2"))

        // Track already exists in queue
        val existingTrack = TrackEntity(
            scTrackId = 888L,
            title = "Already Queued Track",
            artist = "Producer Y",
            permalinkUrl = "https://soundcloud.com/producery/track",
            durationMs = 180000L,
            state = "queue",
            addedAt = 1000L,
            stateChangedAt = 1000L
        )
        val trackId = repository.insertTrack(existingTrack)
        repository.addTrackToSource(trackId, source1Id)

        val trackDto = SoundCloudTrackDto(
            id = 888L,
            title = "Already Queued Track",
            user = SoundCloudUserDto(id = 2L, username = "Producer Y"),
            permalink_url = "https://soundcloud.com/producery/track",
            duration = 180000L
        )

        val inserted = scanner.saveTrackItem(trackDto, source2Id)
        // Should not count as newly inserted track row
        assertEquals(false, inserted)

        // State remains queue
        val track = repository.getTrackById(trackId)
        assertNotNull(track)
        assertEquals("queue", track?.state)

        // But source relation is added
        val sources = repository.getSourcesForTrack(trackId).first()
        assertEquals(2, sources.size)
    }

    @Test
    fun saveTrackItem_sharedTrackFromAnotherSource_linksWithoutStoppingOrDuplicating() = runBlocking {
        val scanner = SoundCloudScanner(
            repository = repository,
            soundCloudClient = SoundCloudClient(),
            linkExtractor = linkExtractor
        )

        val source1Id = repository.insertSource(SourceEntity(scId = 10L, kind = "likes", title = "Source 1", url = "https://soundcloud.com/s1"))
        val source2Id = repository.insertSource(SourceEntity(scId = 20L, kind = "likes", title = "Source 2", url = "https://soundcloud.com/s2"))

        // Track 200 was scanned from Source 1
        val track200 = TrackEntity(
            scTrackId = 200L,
            title = "Shared Track",
            artist = "Artist A",
            permalinkUrl = "https://soundcloud.com/a/200",
            durationMs = 120000L,
            state = "inbox",
            addedAt = 1000L,
            stateChangedAt = 1000L
        )
        val track200Id = repository.insertTrack(track200)
        repository.addTrackToSource(track200Id, source1Id)

        // Source 2's scan encounters track 200 (shared, but never seen by Source 2 yet)
        val isLinkedBefore = repository.isTrackLinkedToSource(track200Id, source2Id)
        assertEquals(false, isLinkedBefore)

        val trackDto = SoundCloudTrackDto(
            id = 200L,
            title = "Shared Track",
            permalink_url = "https://soundcloud.com/a/200",
            duration = 120000L
        )
        val saved = scanner.saveTrackItem(trackDto, source2Id)
        assertEquals(false, saved) // not a new track row, but linked

        val isLinkedAfter = repository.isTrackLinkedToSource(track200Id, source2Id)
        assertEquals(true, isLinkedAfter)
    }

    @Test
    fun parseIsoInstant_parsesIsoAndLegacyFormats() {
        val scanner = SoundCloudScanner(repository, SoundCloudClient(), linkExtractor)
        val isoMs = scanner.parseIsoInstant("2023-02-17T20:06:24Z")
        assertNotNull(isoMs)
        assertEquals(1676664384000L, isoMs)

        val legacySlashMs = scanner.parseIsoInstant("2023/02/17 20:06:24 +0000")
        assertNotNull(legacySlashMs)
        assertEquals(1676664384000L, legacySlashMs)

        val legacyDashMs = scanner.parseIsoInstant("2023-02-17 20:06:24 +0000")
        assertNotNull(legacyDashMs)
        assertEquals(1676664384000L, legacyDashMs)

        assertEquals(null, scanner.parseIsoInstant(null))
        assertEquals(null, scanner.parseIsoInstant(""))
        assertEquals(null, scanner.parseIsoInstant("invalid-timestamp"))
    }

    @Test
    fun saveTrackItem_savesLikedAt_andUpdatesNewerLikedAt() = runBlocking {
        val scanner = SoundCloudScanner(repository, SoundCloudClient(), linkExtractor)
        val sourceId = repository.insertSource(SourceEntity(scId = 1L, kind = "likes", title = "Likes", url = "https://soundcloud.com/1"))

        val trackDto = SoundCloudTrackDto(
            id = 555L,
            title = "Track with LikedAt",
            permalink_url = "https://soundcloud.com/t/555",
            duration = 100000L
        )

        val inserted = scanner.saveTrackItem(trackDto, sourceId, likedAt = 10000L)
        assertTrue(inserted)

        var track = repository.getTrackByScId(555L)
        assertNotNull(track)
        assertEquals(10000L, track?.likedAt)

        // Same track scanned from another source with newer likedAt
        val source2Id = repository.insertSource(SourceEntity(scId = 2L, kind = "likes", title = "Likes 2", url = "https://soundcloud.com/2"))
        val reSaved = scanner.saveTrackItem(trackDto, source2Id, likedAt = 25000L)
        assertFalse(reSaved)

        track = repository.getTrackByScId(555L)
        assertNotNull(track)
        assertEquals(25000L, track?.likedAt)

        // Resaved with older likedAt - should NOT overwrite newer
        scanner.saveTrackItem(trackDto, source2Id, likedAt = 5000L)
        track = repository.getTrackByScId(555L)
        assertEquals(25000L, track?.likedAt)
    }

    @Test
    fun scanSource_networkFailure_preservesResumeCursorInDatabase() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(
                id = 99L,
                scId = 99L,
                kind = "likes",
                title = "Likes",
                url = "https://soundcloud.com/99"
            )
        )
        repository.updateScanProgress(sourceId, "https://api-v2.soundcloud.com/users/99/likes?cursor=page2", 12345L)

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(500)
                    .message("Server Error")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val sourceInDb = db.sourceDao().getSourceById(sourceId)!!
        try {
            scanner.scanSource(sourceInDb)
        } catch (_: Exception) {}

        val updatedSource = db.sourceDao().getSourceById(sourceId)
        assertNotNull(updatedSource)
        assertEquals("https://api-v2.soundcloud.com/users/99/likes?cursor=page2", updatedSource?.resumeCursor)
        assertEquals(12345L, updatedSource?.pendingNewestScTrackId)
    }

    @Test
    fun reconcileRecentUnlikes_unlikedTrackInInbox_deletedFromDbAndCascadeLinks() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(scId = 10L, kind = "likes", title = "Likes", url = "https://soundcloud.com/10")
        )
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 101L,
                title = "To Be Unliked",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/unliked",
                durationMs = 120000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(trackId, sourceId, actedAt = 2000L)
        repository.insertLink(
            LinkEntity(
                trackId = trackId,
                url = "https://hypeddit.com/unliked",
                kind = "download_button",
                category = "download",
                host = "hypeddit.com"
            )
        )

        assertNotNull(repository.getTrackById(trackId))
        assertEquals(1, repository.getLinksForTrack(trackId).first().size)

        // SoundCloud likes returned do not contain 101L. minActedAt is 1000L, so 2000L is in range.
        val deleted = repository.reconcileRecentUnlikes(
            sourceId = sourceId,
            activeScTrackIds = setOf(201L, 202L),
            minActedAt = 1000L,
            isCompleteCollection = false
        )

        assertEquals(1, deleted)
        assertNull(repository.getTrackById(trackId))
        assertEquals(0, repository.getLinksForTrack(trackId).first().size)
    }

    @Test
    fun reconcileRecentUnlikes_unlikedTrackInQueue_deletedFromDb() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(scId = 11L, kind = "likes", title = "Likes", url = "https://soundcloud.com/11")
        )
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 102L,
                title = "Queue Track Unliked",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/q-unliked",
                durationMs = 150000L,
                state = "queue",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(trackId, sourceId, actedAt = 2000L)

        val deleted = repository.reconcileRecentUnlikes(
            sourceId = sourceId,
            activeScTrackIds = setOf(999L),
            minActedAt = 1000L
        )

        assertEquals(1, deleted)
        assertNull(repository.getTrackById(trackId))
    }

    @Test
    fun reconcileRecentUnlikes_unlikedTrackInLibrary_is100PercentPreserved() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(scId = 12L, kind = "likes", title = "Likes", url = "https://soundcloud.com/12")
        )
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 103L,
                title = "Library Track Preserved",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/lib-preserved",
                durationMs = 180000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(trackId, sourceId, actedAt = 2000L)
        repository.insertLink(
            LinkEntity(
                trackId = trackId,
                url = "https://hypeddit.com/lib",
                kind = "download_button",
                category = "download",
                host = "hypeddit.com"
            )
        )

        val deleted = repository.reconcileRecentUnlikes(
            sourceId = sourceId,
            activeScTrackIds = setOf(999L),
            minActedAt = 1000L
        )

        assertEquals(0, deleted)
        val track = repository.getTrackById(trackId)
        assertNotNull(track)
        assertEquals("library", track?.state)
        assertEquals(1, repository.getLinksForTrack(trackId).first().size)
        assertTrue(repository.isTrackLinkedToSource(trackId, sourceId))
    }

    @Test
    fun reconcileRecentUnlikes_olderTracksBelowMinActedAt_areNotDeleted() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(scId = 13L, kind = "likes", title = "Likes", url = "https://soundcloud.com/13")
        )
        val now = System.currentTimeMillis()
        val oldTrackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 104L,
                title = "Older Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/older",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(oldTrackId, sourceId, actedAt = 500L) // older than minActedAt 1000L

        val recentTrackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 105L,
                title = "Recent Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/recent",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(recentTrackId, sourceId, actedAt = 1500L) // in top 50 window

        val deleted = repository.reconcileRecentUnlikes(
            sourceId = sourceId,
            activeScTrackIds = setOf(999L),
            minActedAt = 1000L
        )

        assertEquals(1, deleted)
        assertNotNull(repository.getTrackById(oldTrackId)) // preserved!
        assertNull(repository.getTrackById(recentTrackId)) // deleted!
    }

    @Test
    fun reconcileRecentUnlikes_multipleSources_removesSourceOnlyIfNotLastSource() = runBlocking {
        val source1Id = repository.insertSource(
            SourceEntity(scId = 21L, kind = "likes", title = "Likes 1", url = "https://soundcloud.com/21")
        )
        val source2Id = repository.insertSource(
            SourceEntity(scId = 22L, kind = "likes", title = "Likes 2", url = "https://soundcloud.com/22")
        )
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 106L,
                title = "Multi-source Track",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/multi",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(trackId, source1Id, actedAt = 2000L)
        repository.addTrackToSource(trackId, source2Id, actedAt = 2000L)

        val deleted = repository.reconcileRecentUnlikes(
            sourceId = source1Id,
            activeScTrackIds = setOf(999L),
            minActedAt = 1000L
        )

        assertEquals(1, deleted)
        // Track still exists because source2 is still linked
        assertNotNull(repository.getTrackById(trackId))
        assertFalse(repository.isTrackLinkedToSource(trackId, source1Id))
        assertTrue(repository.isTrackLinkedToSource(trackId, source2Id))
    }

    @Test
    fun reconcileRecentUnlikes_withNullActedAtFallsBackToLikedAt() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(scId = 30L, kind = "likes", title = "Likes", url = "https://soundcloud.com/30")
        )
        val now = System.currentTimeMillis()
        val trackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 301L,
                title = "Legacy Track With Null ActedAt",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/301",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        // Set liked_at in tracks table but actedAt = null in track_sources
        repository.updateTrackLikedAt(trackId, 5000L)
        repository.addTrackToSource(trackId, sourceId, actedAt = null)

        val deleted = repository.reconcileRecentUnlikes(
            sourceId = sourceId,
            activeScTrackIds = setOf(999L), // track 301 is unliked
            minActedAt = 1000L
        )

        assertEquals(1, deleted)
        assertNull(repository.getTrackById(trackId)) // Successfully deleted via likedAt fallback!
    }

    @Test
    fun scanSource_likesFirstPage_reconcilesUnlikesInScanPipeline() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(
                id = 50L,
                scId = 50L,
                kind = "likes",
                title = "Scan Likes",
                url = "https://soundcloud.com/50",
                newestSeenScTrackId = 888L
            )
        )
        val now = System.currentTimeMillis()
        val unlikedTrackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 888L,
                title = "Was Liked Now Unliked",
                artist = "Artist",
                permalinkUrl = "https://soundcloud.com/888",
                durationMs = 180000L,
                state = "inbox",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(unlikedTrackId, sourceId, actedAt = 1680000000000L)

        // Mock response: SC returns a different track (999L), unlikedTrack 888L is absent
        val responseJson = """
            {
                "collection": [
                    {
                        "created_at": "2023-04-01T12:00:00Z",
                        "track": {
                            "id": 999,
                            "title": "Still Liked Track",
                            "user": {"id": 1, "username": "artist"},
                            "permalink_url": "https://soundcloud.com/999",
                            "duration": 200000
                        }
                    }
                ],
                "next_href": null
            }
        """.trimIndent()

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(responseJson.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val sourceInDb = db.sourceDao().getSourceById(sourceId)!!
        val count = scanner.scanSource(sourceInDb)

        assertEquals(1, count)
        assertNull(repository.getTrackById(unlikedTrackId)) // Unliked track was deleted!
        assertNotNull(repository.getTrackByScId(999L)) // New track was added!
    }

    @Test
    fun scanSource_page1With47TracksAndNextHref_preservesTracksBeyondTop50() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(
                id = 70L,
                scId = 70L,
                kind = "likes",
                title = "Zaveino Likes",
                url = "https://soundcloud.com/70",
                newestSeenScTrackId = null
            )
        )

        // Seed 100 tracks in local database for this source
        val baseTime = 1700000000000L
        for (i in 1..100) {
            val trackId = repository.insertTrack(
                TrackEntity(
                    scTrackId = 10000L + i,
                    title = "Track $i",
                    artist = "Artist $i",
                    permalinkUrl = "https://soundcloud.com/artist/track-$i",
                    durationMs = 180000L,
                    state = "inbox",
                    addedAt = baseTime + (100 - i) * 10000L,
                    stateChangedAt = baseTime + (100 - i) * 10000L
                )
            )
            // Track 1 is the most recent (highest timestamp), Track 100 is the oldest
            val actedAt = baseTime + (100 - i) * 10000L
            repository.addTrackToSource(trackId, sourceId, actedAt = actedAt)
        }

        // Verify that 100 tracks are in inbox for this source initially
        val initialTracks = repository.getTracksForSource(sourceId).first()
        assertEquals(100, initialTracks.size)

        // Mock SoundCloud response:
        // Page 1 returns 47 tracks (e.g. tracks 1 to 47 are still active likes)
        // next_href is NOT null (there are subsequent pages)
        val itemsJson = (1..47).joinToString(",") { i ->
            val timestampSec = (baseTime + (100 - i) * 10000L) / 1000L
            val isoTime = java.time.Instant.ofEpochSecond(timestampSec).toString()
            """
            {
                "created_at": "$isoTime",
                "track": {
                    "id": ${10000L + i},
                    "title": "Track $i",
                    "user": {"id": $i, "username": "Artist $i"},
                    "permalink_url": "https://soundcloud.com/artist/track-$i",
                    "duration": 180000
                }
            }
            """.trimIndent()
        }

        val page1Json = """
            {
                "collection": [
                    $itemsJson
                ],
                "next_href": "https://api-v2.soundcloud.com/users/70/likes?limit=50&offset=50"
            }
        """.trimIndent()

        val emptyPage2Json = """
            {
                "collection": [],
                "next_href": null
            }
        """.trimIndent()

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val requestUrl = chain.request().url.toString()
                val responseBody = if (requestUrl.contains("offset=50")) {
                    emptyPage2Json
                } else {
                    page1Json
                }
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(responseBody.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val sourceInDb = db.sourceDao().getSourceById(sourceId)!!
        scanner.scanSource(sourceInDb)

        // Crucial verification: Tracks 51 to 100 MUST NOT BE DELETED!
        for (i in 51..100) {
            val scTrackId = 10000L + i
            val track = repository.getTrackByScId(scTrackId)
            assertNotNull("Track $i (scTrackId=$scTrackId) must still exist in DB!", track)
            assertTrue("Track $i must still be linked to source!", repository.isTrackLinkedToSource(track!!.id, sourceId))
        }

        // Tracks 1 to 47 also exist
        for (i in 1..47) {
            val scTrackId = 10000L + i
            val track = repository.getTrackByScId(scTrackId)
            assertNotNull("Track $i (scTrackId=$scTrackId) must still exist!", track)
        }

        // Tracks 48 to 50: Since their actedAt is older than minActedAt (Track 47),
        // they were not in the scanned window of page 1, so they also must NOT be deleted!
        for (i in 48..50) {
            val scTrackId = 10000L + i
            val track = repository.getTrackByScId(scTrackId)
            assertNotNull("Track $i (scTrackId=$scTrackId) must not be deleted as it is below minActedAt!", track)
        }
    }

    @Test
    fun scanSource_unlikedTrackInTop50_isDeletedWhileTracks51To100AreNeverDeleted() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(
                id = 71L,
                scId = 71L,
                kind = "likes",
                title = "Zaveino Likes 2",
                url = "https://soundcloud.com/71"
            )
        )

        val baseTime = 1700000000000L
        for (i in 1..100) {
            val trackId = repository.insertTrack(
                TrackEntity(
                    scTrackId = 20000L + i,
                    title = "Track $i",
                    artist = "Artist $i",
                    permalinkUrl = "https://soundcloud.com/artist/track-$i",
                    durationMs = 180000L,
                    state = "inbox",
                    addedAt = baseTime + (100 - i) * 10000L,
                    stateChangedAt = baseTime + (100 - i) * 10000L
                )
            )
            val actedAt = baseTime + (100 - i) * 10000L
            repository.addTrackToSource(trackId, sourceId, actedAt = actedAt)
        }

        // Page 1 returns 47 tracks: tracks 1..9 and 11..48 (Track 10 was unliked!)
        val returnedTrackIndices = (1..9) + (11..48) // exactly 47 tracks
        val itemsJson = returnedTrackIndices.joinToString(",") { i ->
            val timestampSec = (baseTime + (100 - i) * 10000L) / 1000L
            val isoTime = java.time.Instant.ofEpochSecond(timestampSec).toString()
            """
            {
                "created_at": "$isoTime",
                "track": {
                    "id": ${20000L + i},
                    "title": "Track $i",
                    "user": {"id": $i, "username": "Artist $i"},
                    "permalink_url": "https://soundcloud.com/artist/track-$i",
                    "duration": 180000
                }
            }
            """.trimIndent()
        }

        val page1Json = """
            {
                "collection": [
                    $itemsJson
                ],
                "next_href": "https://api-v2.soundcloud.com/users/71/likes?limit=50&offset=50"
            }
        """.trimIndent()

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val requestUrl = chain.request().url.toString()
                val responseBody = if (requestUrl.contains("offset=50")) {
                    """{"collection": [], "next_href": null}"""
                } else {
                    page1Json
                }
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(responseBody.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val sourceInDb = db.sourceDao().getSourceById(sourceId)!!
        scanner.scanSource(sourceInDb)

        // Track 10 was in top 50 within minActedAt window and unliked -> DELETED
        assertNull("Track 10 should have been deleted because it was unliked in the scanned window", repository.getTrackByScId(20010L))

        // Tracks 51 to 100 MUST NEVER BE DELETED
        for (i in 51..100) {
            val scTrackId = 20000L + i
            assertNotNull("Track $i must NOT be deleted!", repository.getTrackByScId(scTrackId))
        }
    }

    @Test
    fun scanSource_emptyCollection_doesNotDeleteAnyTracks() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(
                id = 72L,
                scId = 72L,
                kind = "likes",
                title = "Zaveino Likes 3",
                url = "https://soundcloud.com/72"
            )
        )

        for (i in 1..20) {
            val trackId = repository.insertTrack(
                TrackEntity(
                    scTrackId = 30000L + i,
                    title = "Track $i",
                    artist = "Artist $i",
                    permalinkUrl = "https://soundcloud.com/artist/track-$i",
                    durationMs = 180000L,
                    state = "inbox",
                    addedAt = 1000L * i,
                    stateChangedAt = 1000L * i
                )
            )
            repository.addTrackToSource(trackId, sourceId, actedAt = 1000L * i)
        }

        val emptyJson = """{"collection": [], "next_href": null}"""
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(emptyJson.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val sourceInDb = db.sourceDao().getSourceById(sourceId)!!
        scanner.scanSource(sourceInDb)

        // All 20 tracks must still exist!
        for (i in 1..20) {
            assertNotNull(repository.getTrackByScId(30000L + i))
        }
    }

    @Test
    fun reconcileRecentUnlikes_with100TracksInDb_neverDeletesTracksBeyondTop50EvenIfCompleteCollectionIsTrue() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(scId = 73L, kind = "likes", title = "Likes 73", url = "https://soundcloud.com/73")
        )
        val baseTime = 1700000000000L
        for (i in 1..100) {
            val trackId = repository.insertTrack(
                TrackEntity(
                    scTrackId = 40000L + i,
                    title = "Track $i",
                    artist = "Artist",
                    permalinkUrl = "https://soundcloud.com/t/$i",
                    durationMs = 180000L,
                    state = "inbox",
                    addedAt = baseTime + (100 - i) * 1000L,
                    stateChangedAt = baseTime + (100 - i) * 1000L
                )
            )
            repository.addTrackToSource(trackId, sourceId, actedAt = baseTime + (100 - i) * 1000L)
        }

        // Even with isCompleteCollection = true, candidates are limited to top 50 in DAO!
        val deleted = repository.reconcileRecentUnlikes(
            sourceId = sourceId,
            activeScTrackIds = (1..10).map { 40000L + it }.toSet(), // only tracks 1..10 are active
            isCompleteCollection = true
        )

        // Tracks 11..50 in top 50 were deleted (40 tracks)
        assertEquals(40, deleted)

        // Tracks 51..100 were OUTSIDE top 50 and must NOT be deleted!
        for (i in 51..100) {
            assertNotNull("Track $i must still exist in DB!", repository.getTrackByScId(40000L + i))
        }
    }

    @Test
    fun scanSource_resumableScanPastPage1_skipsUnlikesReconciliationAndPreservesAllTracks() = runBlocking {
        val sourceId = repository.insertSource(
            SourceEntity(
                id = 74L,
                scId = 74L,
                kind = "likes",
                title = "Resume Source",
                url = "https://soundcloud.com/74",
                resumeCursor = "https://api-v2.soundcloud.com/users/74/likes?limit=50&offset=50"
            )
        )

        val baseTime = 1700000000000L
        for (i in 1..100) {
            val trackId = repository.insertTrack(
                TrackEntity(
                    scTrackId = 50000L + i,
                    title = "Track $i",
                    artist = "Artist $i",
                    permalinkUrl = "https://soundcloud.com/artist/track-$i",
                    durationMs = 180000L,
                    state = "inbox",
                    addedAt = baseTime + (100 - i) * 1000L,
                    stateChangedAt = baseTime + (100 - i) * 1000L
                )
            )
            repository.addTrackToSource(trackId, sourceId, actedAt = baseTime + (100 - i) * 1000L)
        }

        // Mock SC response for page 2 (offset=50). None of the top 50 local tracks (50001..50050) are in page 2 response!
        // If unlikes reconciliation mistakenly ran on page 2, all top 50 tracks would be wiped out.
        val page2Json = """
            {
                "collection": [
                    {
                        "created_at": "2023-01-01T12:00:00Z",
                        "track": {
                            "id": 99999,
                            "title": "Page 2 Track",
                            "user": {"id": 1, "username": "Artist"},
                            "permalink_url": "https://soundcloud.com/artist/99999",
                            "duration": 180000
                        }
                    }
                ],
                "next_href": null
            }
        """.trimIndent()

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(page2Json.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        val sourceInDb = db.sourceDao().getSourceById(sourceId)!!
        val newTracksCount = scanner.scanSource(sourceInDb)

        assertEquals(1, newTracksCount)
        assertNotNull(repository.getTrackByScId(99999L))

        // All 100 existing tracks must still exist! Unlikes reconciliation was skipped on resumed scan!
        for (i in 1..100) {
            assertNotNull("Track $i must NOT be deleted when resuming from page 2!", repository.getTrackByScId(50000L + i))
        }
    }

    @Test
    fun scanAllActiveSources_performsFix3RescanResetOnFirstRun() = runBlocking {
        val source = SourceEntity(
            scId = 999999L,
            kind = "likes",
            title = "Test Likes",
            url = "https://soundcloud.com/testlikes",
            newestSeenScTrackId = 12345L,
            resumeCursor = "cursor_old"
        )
        val sourceId = repository.insertSource(source)

        // Existing library track that was previously the newest track
        val now = System.currentTimeMillis()
        val existingTrackId = repository.insertTrack(
            TrackEntity(
                scTrackId = 12345L,
                title = "Newest Track In Library",
                artist = "Artist A",
                permalinkUrl = "https://soundcloud.com/test/12345",
                durationMs = 200000L,
                state = "library",
                addedAt = now,
                stateChangedAt = now
            )
        )
        repository.addTrackToSource(existingTrackId, sourceId, actedAt = 1680000000000L)

        // Mark backfills as done so we only test scanner flow
        repository.setSetting("liked_at_backfilled", "true")
        repository.setSetting("acted_at_backfilled", "true")

        val page1Json = """
            {
                "collection": [
                    {
                        "created_at": "2023-04-01T12:00:00Z",
                        "track": {
                            "id": 12345,
                            "title": "Newest Track In Library",
                            "user": {"id": 1, "username": "Artist A"},
                            "permalink_url": "https://soundcloud.com/test/12345",
                            "duration": 200000
                        }
                    }
                ],
                "next_href": "https://api-v2.soundcloud.com/users/999999/likes?cursor=page_2"
            }
        """.trimIndent()

        val page2Json = """
            {
                "collection": [
                    {
                        "created_at": "2023-01-01T12:00:00Z",
                        "track": {
                            "id": 9999,
                            "title": "Recovered Deleted Track",
                            "user": {"id": 2, "username": "Artist B"},
                            "permalink_url": "https://soundcloud.com/test/9999",
                            "duration": 180000
                        }
                    }
                ],
                "next_href": null
            }
        """.trimIndent()

        val requestedUrls = java.util.Collections.synchronizedList(mutableListOf<String>())
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                requestedUrls.add(url)
                val body = if (url.contains("cursor=page_2")) page2Json else page1Json
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val scClient = SoundCloudClient(mockClient, "fake_client_id")
        val scanner = SoundCloudScanner(repository, scClient, linkExtractor)

        // Prior to scan: track 9999 does not exist
        assertNull(repository.getTrackByScId(9999L))

        val job = scanner.scanAllActiveSources()
        withTimeout(30_000) {
            job.join()
        }

        // 1. Setting must be marked done
        assertEquals("true", repository.getSetting("fix3_rescan_sources_done"))

        // 2. Both pages were fetched (did NOT stop at track 12345 on page 1) and did NOT use cursor_old
        assertEquals(2, requestedUrls.size)
        assertFalse("First request must ignore old resume cursor", requestedUrls[0].contains("cursor_old"))
        assertTrue("Second request must fetch page 2", requestedUrls[1].contains("cursor=page_2"))

        // 3. Track 9999 was restored into Inbox
        val recoveredTrack = repository.getTrackByScId(9999L)
        assertNotNull(recoveredTrack)
        assertEquals("inbox", recoveredTrack?.state)
        assertEquals("Recovered Deleted Track", recoveredTrack?.title)

        // 4. Existing library track 12345 was preserved in library without modification
        val libraryTrack = repository.getTrackByScId(12345L)
        assertNotNull(libraryTrack)
        assertEquals("library", libraryTrack?.state)

        // 5. Source entity markers finalized properly
        val sourceInDb = db.sourceDao().getSourceById(sourceId)!!
        assertNull(sourceInDb.resumeCursor)
        assertEquals(12345L, sourceInDb.newestSeenScTrackId)

        // 6. Subsequent scan: setting is already "true", so scanner performs normal incremental scan
        requestedUrls.clear()
        val secondJob = scanner.scanAllActiveSources()
        withTimeout(30_000) {
            secondJob.join()
        }

        // Stopped at track 12345 on page 1 without fetching page 2
        assertEquals(1, requestedUrls.size)
        assertFalse(requestedUrls[0].contains("cursor=page_2"))
    }
}

