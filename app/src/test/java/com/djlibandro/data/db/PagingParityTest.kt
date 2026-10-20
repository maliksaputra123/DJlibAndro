package com.djlibandro.data.db

import android.content.Context
import androidx.paging.testing.asSnapshot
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
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.ui.library.LibrarySortOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PagingParityTest {

    private lateinit var db: AppDatabase
    private lateinit var sourceDao: SourceDao
    private lateinit var trackDao: TrackDao
    private lateinit var linkDao: LinkDao
    private lateinit var crateDao: CrateDao
    private lateinit var repository: DjRepository

    private val sourceIds = mutableListOf<Long>()
    private val crateIds = mutableListOf<Long>()
    private val now = 1_700_000_000_000L

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        sourceDao = db.sourceDao()
        trackDao = db.trackDao()
        linkDao = db.linkDao()
        crateDao = db.crateDao()
        repository = DjRepository(db)

        populateDataset()
    }

    @After
    fun teardown() {
        db.close()
    }

    private suspend fun populateDataset() {
        // 3 Sources
        val s1 = sourceDao.insertSource(SourceEntity(scId = 101L, kind = "likes", title = "Likes Source", url = "url1", active = true))
        val s2 = sourceDao.insertSource(SourceEntity(scId = 102L, kind = "reposts", title = "Reposts Source", url = "url2", active = true))
        val s3 = sourceDao.insertSource(SourceEntity(scId = 103L, kind = "playlist", title = "Playlist Source", url = "url3", active = true))
        sourceIds.addAll(listOf(s1, s2, s3))

        // 3 Crates
        val c1 = crateDao.insertCrate(CrateEntity(name = "House Crate", createdAt = now))
        val c2 = crateDao.insertCrate(CrateEntity(name = "Techno Crate", createdAt = now))
        val c3 = crateDao.insertCrate(CrateEntity(name = "Disco Crate", createdAt = now))
        crateIds.addAll(listOf(c1, c2, c3))

        // Populate ~300 tracks:
        // 1..120: inbox
        // 121..180: queue
        // 181..300: library
        for (i in 1..300) {
            val state = when {
                i <= 120 -> "inbox"
                i <= 180 -> "queue"
                else -> "library"
            }

            val title = when (i) {
                185 -> "100% Pure Acid"
                186 -> "Underground_Rhythm"
                187 -> "Back\\slash Beat"
                188 -> "Café De Paris"
                else -> "Track $i Subtitle"
            }

            val artist = when (i) {
                185 -> "DJ 100%"
                186 -> "Producer_One"
                187 -> "Artist\\Slash"
                188 -> "CAFÉ ARTIST"
                else -> "Artist ${i % 25}"
            }

            val track = TrackEntity(
                scTrackId = 100_000L + i,
                title = title,
                artist = artist,
                permalinkUrl = "https://soundcloud.com/track/$i",
                durationMs = 200_000L + i,
                state = state,
                addedAt = now + (i * 1000L),
                stateChangedAt = now + (i * 1000L),
                likedAt = if (i % 2 == 0) now + (i * 1000L) else null
            )
            val trackId = trackDao.insertTrack(track)

            // Links to sources for Inbox
            if (state == "inbox") {
                val sId = sourceIds[i % sourceIds.size]
                val actedAt = now + (i * 500L)
                trackDao.insertTrackSourceCrossRef(TrackSourceCrossRef(trackId = trackId, sourceId = sId, actedAt = actedAt))

                if (i % 3 == 0) {
                    linkDao.insertLink(
                        LinkEntity(
                            trackId = trackId,
                            url = "https://hypeddit.com/$i",
                            kind = "description",
                            category = "download",
                            host = "hypeddit.com",
                            status = "alive"
                        )
                    )
                }
            }

            // Assign library tracks to crates
            if (state == "library") {
                val cId = crateIds[i % crateIds.size]
                crateDao.insertCrateTrackCrossRef(CrateTrackCrossRef(crateId = cId, trackId = trackId, addedAt = now))
            }
        }
    }

    @Test
    fun inboxParity_allInboxTracks() = runBlocking {
        val pagedSnapshot = repository.getInboxTracksPaged().asSnapshot()
        val oldQueryList = trackDao.getFilteredInboxTracksWithLinks().first()

        assertEquals(oldQueryList.size, pagedSnapshot.size)
        for (i in oldQueryList.indices) {
            assertEquals(oldQueryList[i].track.id, pagedSnapshot[i].track.id)
            assertEquals(oldQueryList[i].track.title, pagedSnapshot[i].track.title)
        }

        val pagedIds = repository.getInboxTrackIds().first()
        assertEquals(pagedSnapshot.map { it.track.id }, pagedIds)
    }

    @Test
    fun inboxParity_withHasLinkFilter() = runBlocking {
        val pagedSnapshot = repository.getInboxTracksPaged(hasLink = 1).asSnapshot()
        val oldQueryList = trackDao.getFilteredInboxTracksWithLinks(hasLink = 1).first()

        assertEquals(oldQueryList.size, pagedSnapshot.size)
        assertTrue(pagedSnapshot.isNotEmpty())
        for (i in oldQueryList.indices) {
            assertEquals(oldQueryList[i].track.id, pagedSnapshot[i].track.id)
        }

        val pagedIds = repository.getInboxTrackIds(hasLink = 1).first()
        assertEquals(pagedSnapshot.map { it.track.id }, pagedIds)
    }

    @Test
    fun inboxParity_withSourceAndKindFilters() = runBlocking {
        val sourceScId = 101L
        val pagedSnapshot = repository.getInboxTracksPaged(scId = sourceScId, kind = "likes").asSnapshot()
        val oldQueryList = trackDao.getFilteredInboxTracksWithLinks(scId = sourceScId, kind = "likes").first()

        assertEquals(oldQueryList.size, pagedSnapshot.size)
        assertTrue(pagedSnapshot.isNotEmpty())
        for (i in oldQueryList.indices) {
            assertEquals(oldQueryList[i].track.id, pagedSnapshot[i].track.id)
        }
    }

    @Test
    fun inboxParity_withDateFilter() = runBlocking {
        val min = now + 10_000L
        val max = now + 50_000L
        val pagedSnapshot = repository.getInboxTracksPaged(actedAtMin = min, actedAtMax = max).asSnapshot()
        val oldQueryList = trackDao.getFilteredInboxTracksWithLinks(actedAtMin = min, actedAtMax = max).first()

        assertEquals(oldQueryList.size, pagedSnapshot.size)
        assertTrue(pagedSnapshot.isNotEmpty())
        for (i in oldQueryList.indices) {
            assertEquals(oldQueryList[i].track.id, pagedSnapshot[i].track.id)
        }
    }

    @Test
    fun queueParity_matchesOldQuery() = runBlocking {
        val pagedSnapshot = repository.getQueueTracksPaged().asSnapshot()
        val oldQueryList = trackDao.getTracksWithLinksByState("queue").first()

        assertEquals(oldQueryList.size, pagedSnapshot.size)
        assertEquals(60, pagedSnapshot.size)
        for (i in oldQueryList.indices) {
            assertEquals(oldQueryList[i].track.id, pagedSnapshot[i].track.id)
        }

        val pagedIds = repository.getQueueTrackIds().first()
        assertEquals(pagedSnapshot.map { it.track.id }, pagedIds)
    }

    @Test
    fun libraryParity_allSortingOrders() = runBlocking {
        val rawLibrary = repository.getLibraryTracks().first()

        // 1. DATE_ADDED
        val expectedDateAdded = rawLibrary.sortedWith(
            compareByDescending<TrackEntity> { it.stateChangedAt }.thenByDescending { it.id }
        )
        val pagedDateAdded = repository.getLibraryTracksPaged(sort = LibrarySortOrder.DATE_ADDED).asSnapshot()
        assertEquals(expectedDateAdded.map { it.id }, pagedDateAdded.map { it.id })
        assertEquals(expectedDateAdded.map { it.id }, repository.getLibraryTrackIds(sort = LibrarySortOrder.DATE_ADDED).first())

        // 2. TITLE
        val expectedTitle = rawLibrary.sortedWith(
            compareBy<TrackEntity> { it.title.lowercase() }
                .thenBy { it.artist.lowercase() }
                .thenByDescending { it.stateChangedAt }
                .thenByDescending { it.id }
        )
        val pagedTitle = repository.getLibraryTracksPaged(sort = LibrarySortOrder.TITLE).asSnapshot()
        assertEquals(expectedTitle.map { it.id }, pagedTitle.map { it.id })
        assertEquals(expectedTitle.map { it.id }, repository.getLibraryTrackIds(sort = LibrarySortOrder.TITLE).first())

        // 3. ARTIST
        val expectedArtist = rawLibrary.sortedWith(
            compareBy<TrackEntity> { it.artist.lowercase() }
                .thenBy { it.title.lowercase() }
                .thenByDescending { it.stateChangedAt }
                .thenByDescending { it.id }
        )
        val pagedArtist = repository.getLibraryTracksPaged(sort = LibrarySortOrder.ARTIST).asSnapshot()
        assertEquals(expectedArtist.map { it.id }, pagedArtist.map { it.id })
        assertEquals(expectedArtist.map { it.id }, repository.getLibraryTrackIds(sort = LibrarySortOrder.ARTIST).first())
    }

    @Test
    fun libraryParity_searchSingleAndMultiToken() = runBlocking {
        val rawLibrary = repository.getLibraryTracks().first()

        // Single token "Subtitle"
        val expectedSingle = rawLibrary.filter { "${it.artist} ${it.title}".lowercase().contains("subtitle") }
            .sortedWith(compareByDescending<TrackEntity> { it.stateChangedAt }.thenByDescending { it.id })
        val pagedSingle = repository.getLibraryTracksPaged(query = "Subtitle").asSnapshot()
        assertEquals(expectedSingle.map { it.id }, pagedSingle.map { it.id })

        // Multi token "Track 190"
        val expectedMulti = rawLibrary.filter {
            val s = "${it.artist} ${it.title}".lowercase()
            s.contains("track") && s.contains("190")
        }.sortedWith(compareByDescending<TrackEntity> { it.stateChangedAt }.thenByDescending { it.id })
        val pagedMulti = repository.getLibraryTracksPaged(query = "Track 190").asSnapshot()
        assertEquals(expectedMulti.map { it.id }, pagedMulti.map { it.id })
    }

    @Test
    fun libraryParity_searchSpecialCharactersPercentUnderscoreBackslash() = runBlocking {
        // Track with %
        val pagedPercent = repository.getLibraryTracksPaged(query = "100%").asSnapshot()
        assertTrue(pagedPercent.any { it.title.contains("100%") })

        // Track with _
        val pagedUnderscore = repository.getLibraryTracksPaged(query = "Underground_").asSnapshot()
        assertTrue(pagedUnderscore.any { it.title.contains("Underground_") })

        // Track with \
        val pagedBackslash = repository.getLibraryTracksPaged(query = "Back\\slash").asSnapshot()
        assertTrue(pagedBackslash.any { it.title.contains("Back\\slash") })
    }

    @Test
    fun libraryParity_crateFilterAndCombination() = runBlocking {
        val targetCrateId = crateIds[0]
        val crateTracks = crateDao.getTracksForCrate(targetCrateId).first().map { it.id }.toSet()
        val rawLibrary = repository.getLibraryTracks().first()

        val expected = rawLibrary.filter { it.id in crateTracks && "${it.artist} ${it.title}".lowercase().contains("subtitle") }
            .sortedWith(compareBy<TrackEntity> { it.artist.lowercase() }.thenBy { it.title.lowercase() }.thenByDescending { it.stateChangedAt }.thenByDescending { it.id })

        val paged = repository.getLibraryTracksPaged(crateId = targetCrateId, query = "subtitle", sort = LibrarySortOrder.ARTIST).asSnapshot()
        assertEquals(expected.map { it.id }, paged.map { it.id })
    }

    @Test
    fun libraryParity_knownLimitation_nonAsciiCaseSensitivityDocumented() = runBlocking {
        // SQLite standard LIKE and LOWER() do not handle non-ASCII case folding (e.g., 'é' vs 'É').
        // Malik's decision: acceptable because non-Latin/accented characters are rare in his DJ library.
        val pagedLower = repository.getLibraryTracksPaged(query = "café").asSnapshot()
        val pagedUpper = repository.getLibraryTracksPaged(query = "CAFÉ").asSnapshot()
        // In SQLite: 'café' (lowercase) will match 'Café' if 'é' matches 'é', but may not match 'CAFÉ' if 'é' != 'É'
        // This test documents the behavior without failing
        assertTrue(pagedLower.isNotEmpty() || pagedUpper.isNotEmpty())
    }
}
