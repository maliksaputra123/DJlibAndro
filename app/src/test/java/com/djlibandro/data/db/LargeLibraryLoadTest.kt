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
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackSourceCrossRef
import com.djlibandro.data.repo.DjRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.system.measureTimeMillis

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LargeLibraryLoadTest {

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
    fun testLargeLibraryLoad_5000Tracks() = runBlocking {
        val now = System.currentTimeMillis()
        // 1. Insert 20 sources
        val sourceIds = mutableListOf<Long>()
        val insertSourcesTimeMs = measureTimeMillis {
            for (i in 1..20) {
                val sId = sourceDao.insertSource(
                    SourceEntity(
                        scId = 1000L + i,
                        kind = if (i % 2 == 0) "likes" else "playlist",
                        title = "SoundCloud Source $i",
                        url = "https://soundcloud.com/user$i",
                        active = true
                    )
                )
                sourceIds.add(sId)
            }
        }

        // 2. Insert 100 crates
        val crateIds = mutableListOf<Long>()
        val insertCratesTimeMs = measureTimeMillis {
            for (i in 1..100) {
                val cId = crateDao.insertCrate(CrateEntity(name = "Crate $i", createdAt = now))
                crateIds.add(cId)
            }
        }

        // 3. Insert 5000 tracks (2500 inbox, 1000 queue, 1500 library)
        val insertTracksTimeMs = measureTimeMillis {
            db.runInTransaction {
                runBlocking {
                    for (i in 1..5000) {
                        val state = when {
                            i <= 2500 -> "inbox"
                            i <= 3500 -> "queue"
                            else -> "library"
                        }
                        val isSpecial = (i % 100 == 0)
                        val artist = if (isSpecial) "SpecialArtist $i" else "Artist ${i % 300}"
                        val title = if (isSpecial) "Acoustic Banger $i" else "Track $i"

                        val track = TrackEntity(
                            scTrackId = 100_000L + i,
                            title = title,
                            artist = artist,
                            permalinkUrl = "https://soundcloud.com/artist/track-$i",
                            durationMs = 180000L + (i * 10),
                            state = state,
                            addedAt = now - (5000 - i) * 1000L,
                            stateChangedAt = now - (5000 - i) * 1000L
                        )
                        val trackId = trackDao.insertTrack(track)

                        // Link track to 1 or 2 sources
                        val primarySourceId = sourceIds[(i % sourceIds.size)]
                        trackDao.insertTrackSourceCrossRef(
                            TrackSourceCrossRef(
                                trackId = trackId,
                                sourceId = primarySourceId,
                                actedAt = now - i * 1000L
                            )
                        )
                        if (i % 5 == 0) {
                            val secondarySourceId = sourceIds[((i + 1) % sourceIds.size)]
                            trackDao.insertTrackSourceCrossRef(
                                TrackSourceCrossRef(
                                    trackId = trackId,
                                    sourceId = secondarySourceId,
                                    actedAt = now - i * 1000L
                                )
                            )
                        }

                        // Add library tracks to crates
                        if (state == "library") {
                            val crateId = crateIds[(i % crateIds.size)]
                            crateDao.insertCrateTrackCrossRef(
                                CrateTrackCrossRef(
                                    crateId = crateId,
                                    trackId = trackId,
                                    addedAt = now
                                )
                            )
                        }

                        // Add download link to some tracks
                        if (i % 3 == 0) {
                            linkDao.insertLink(
                                LinkEntity(
                                    trackId = trackId,
                                    url = "https://hypeddit.com/track$i",
                                    kind = "description",
                                    category = "download",
                                    host = "hypeddit.com",
                                    status = "alive"
                                )
                            )
                        }
                    }
                }
            }
        }

        // Measure query times & verify correctness
        var totalInbox: Int
        val countInboxTimeMs = measureTimeMillis {
            totalInbox = trackDao.getTotalInboxCount().first()
        }
        assertEquals(2500, totalInbox)

        var queueTracks: List<TrackEntity>
        val queryQueueTimeMs = measureTimeMillis {
            queueTracks = trackDao.getTracksByState("queue").first()
        }
        assertEquals(1000, queueTracks.size)

        var libraryTracks: List<TrackEntity>
        val queryLibraryTimeMs = measureTimeMillis {
            libraryTracks = trackDao.getTracksByState("library").first()
        }
        assertEquals(1500, libraryTracks.size)

        var searchResults: List<TrackEntity>
        val searchTracksTimeMs = measureTimeMillis {
            searchResults = trackDao.searchTracksByState("library", "SpecialArtist").first()
        }
        // Library has 1500 tracks (3501..5000), i % 100 == 0 -> 3600, 3700, 3800, ..., 5000 => 15 tracks
        assertEquals(15, searchResults.size)
        assertTrue(searchResults.all { it.artist.contains("SpecialArtist") })

        // Verify deleting a source does NOT delete the tracks themselves
        val targetSourceId = sourceIds[0]
        val deleteSourceTimeMs = measureTimeMillis {
            sourceDao.deleteSourceById(targetSourceId)
        }
        // Check that tracks count is still 5000
        val remainingInbox = trackDao.getTotalInboxCount().first()
        val remainingQueue = trackDao.getTracksByState("queue").first().size
        val remainingLibrary = trackDao.getTracksByState("library").first().size
        assertEquals(5000, remainingInbox + remainingQueue + remainingLibrary)

        // Log times for reporting
        println("=== LargeLibraryLoadTest Performance Record (Informational Only) ===")
        println("Insert 20 sources: ${insertSourcesTimeMs}ms")
        println("Insert 100 crates: ${insertCratesTimeMs}ms")
        println("Insert 5000 tracks + crossrefs + links: ${insertTracksTimeMs}ms")
        println("Query Total Inbox Count (2500 tracks): ${countInboxTimeMs}ms")
        println("Query Queue Tracks Flow.first() (1000 tracks): ${queryQueueTimeMs}ms")
        println("Query Library Tracks Flow.first() (1500 tracks): ${queryLibraryTimeMs}ms")
        println("Search Tracks in Library (query 'SpecialArtist'): ${searchTracksTimeMs}ms")
        println("Delete Source (CASCADE only crossrefs, tracks preserved): ${deleteSourceTimeMs}ms")
    }
}
