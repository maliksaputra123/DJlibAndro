package com.djlibandro.data.db

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.entity.DownloadCrateEntity
import com.djlibandro.data.db.entity.DownloadCrateTrackCrossRef
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class Migration4To5Test {

    private lateinit var context: Context
    private val dbName = "test_migration_4_5.db"

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(dbName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(dbName)
    }

    @Test
    fun testMigration4To5PreservesDataAndCreatesDownloadCrateTables() = runBlocking {
        // Step 1: Create database with Room v4 schema directly via SQLite
        val factory = FrameworkSQLiteOpenHelperFactory()
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(4) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    createV4Schema(db)
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()

        val helper = factory.create(config)
        val v4Db = helper.writableDatabase

        // Step 2: Insert sample v4 data
        v4Db.execSQL(
            "INSERT INTO sources (id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at, resume_cursor, pending_newest_sc_track_id) " +
                    "VALUES (1, 1001, 'likes', 'Account A — Likes', 'https://soundcloud.com/acc_a/likes', 1, 500, 1600000000000, 'cursor_abc', 505)"
        )

        // Track 1: Inbox track with tags
        v4Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note, tag_genre, tag_energy, tag_vocal, tag_status) " +
                    "VALUES (1, 101, 'Inbox Track', 'Artist A', 'https://art/1.jpg', 'https://sc/1', 180000, 'inbox', 1000, 1000, 120.0, 0, '8A', 'A min', 0, 'done', 1600000001000, 'Note 1', 'House', 'Mid', 'Pop', 'Untested')"
        )
        v4Db.execSQL("INSERT INTO track_sources (track_id, source_id, acted_at) VALUES (1, 1, 1600000001000)")

        // Track 2: Queue track with tags
        v4Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note, tag_genre, tag_energy, tag_vocal, tag_status) " +
                    "VALUES (2, 102, 'Queue Track', 'Artist B', 'https://art/2.jpg', 'https://sc/2', 200000, 'queue', 2000, 2000, 130.0, 1, '5A', 'C min', 1, 'done', 1600000002000, 'Custom', 'UK Garage', 'High', 'Rap', 'Proven')"
        )
        v4Db.execSQL("INSERT INTO track_sources (track_id, source_id, acted_at) VALUES (2, 1, 1600000002000)")

        // Track 3: Library track
        v4Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note, tag_genre, tag_energy, tag_vocal, tag_status) " +
                    "VALUES (3, 103, 'Library Track', 'Artist C', 'https://art/3.jpg', 'https://sc/3', 220000, 'library', 3000, 3000, NULL, 0, NULL, NULL, 0, 'pending', 1600000003000, NULL, NULL, NULL, NULL, 'Untested')"
        )
        v4Db.execSQL("INSERT INTO track_sources (track_id, source_id, acted_at) VALUES (3, 1, 1600000003000)")

        // Crates, links, settings in v4 (Library crates - must remain unchanged)
        v4Db.execSQL("INSERT INTO crates (id, name, created_at) VALUES (1, 'House Crate', 5000)")
        v4Db.execSQL("INSERT INTO crate_tracks (crate_id, track_id, added_at) VALUES (1, 3, 5500)")
        v4Db.execSQL("INSERT INTO links (id, track_id, url, kind, category, host, status, checked_at) VALUES (1, 1, 'https://toneden.io/track1', 'buy_link', 'download', 'toneden.io', 'alive', 6000)")
        v4Db.execSQL("INSERT INTO links (id, track_id, url, kind, category, host, status, checked_at) VALUES (2, 2, 'https://hypeddit.com/track2', 'download_button', 'download', 'hypeddit.com', 'alive', 7000)")
        v4Db.execSQL("INSERT INTO settings (key, value) VALUES ('some_key', 'some_val')")

        v4Db.close()
        helper.close()

        // Step 3: Run MIGRATION_4_5 by opening with Room
        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6
            )
            .build()

        // Step 4: Verify schema changes and data preservation
        val track1 = roomDb.trackDao().getTrackById(1L)
        assertNotNull(track1)
        assertEquals("Inbox Track", track1?.title)
        assertEquals("House", track1?.tagGenre)
        assertEquals("Mid", track1?.tagEnergy)
        assertEquals("Pop", track1?.tagVocal)
        assertEquals("Untested", track1?.tagStatus)

        val track2 = roomDb.trackDao().getTrackById(2L)
        assertNotNull(track2)
        assertEquals("Queue Track", track2?.title)
        assertEquals("UK Garage", track2?.tagGenre)
        assertEquals("High", track2?.tagEnergy)
        assertEquals("Rap", track2?.tagVocal)
        assertEquals("Proven", track2?.tagStatus)

        // Existing library crates intact
        val libCrates = roomDb.crateDao().getAllCrates().first()
        assertEquals(1, libCrates.size)
        assertEquals("House Crate", libCrates[0].name)

        // Download crates table is present and empty initially
        val initialDownloadCrates = roomDb.downloadCrateDao().getCratesWithCount().first()
        assertTrue(initialDownloadCrates.isEmpty())

        // Step 5: Test DownloadCrateDao operations
        val crate1Id = roomDb.downloadCrateDao().insertCrate(
            DownloadCrateEntity(uuid = "uuid-111", name = "Weekend Gig", createdAt = 10000L)
        )
        assertTrue(crate1Id > 0)

        val crate2Id = roomDb.downloadCrateDao().insertCrate(
            DownloadCrateEntity(uuid = "uuid-222", name = "Festival Prep", createdAt = 20000L)
        )
        assertTrue(crate2Id > 0)

        // Add track 1 and track 2 to crate 1
        roomDb.downloadCrateDao().addTrack(
            DownloadCrateTrackCrossRef(crateId = crate1Id, trackId = 1L, addedAt = 100L)
        )
        roomDb.downloadCrateDao().addTrack(
            DownloadCrateTrackCrossRef(crateId = crate1Id, trackId = 2L, addedAt = 200L)
        )

        // Duplicate track in same crate must be ignored
        val duplicateInsert = roomDb.downloadCrateDao().addTrack(
            DownloadCrateTrackCrossRef(crateId = crate1Id, trackId = 1L, addedAt = 300L)
        )
        assertEquals(-1L, duplicateInsert)

        // Same track can exist in a different crate
        val crate2Insert = roomDb.downloadCrateDao().addTrack(
            DownloadCrateTrackCrossRef(crateId = crate2Id, trackId = 1L, addedAt = 150L)
        )
        assertTrue(crate2Insert > 0)

        // Verify getCratesWithCount
        val cratesWithCount = roomDb.downloadCrateDao().getCratesWithCount().first()
        assertEquals(2, cratesWithCount.size)
        val c1Count = cratesWithCount.first { it.id == crate1Id }
        val c2Count = cratesWithCount.first { it.id == crate2Id }
        assertEquals(2, c1Count.trackCount)
        assertEquals(1, c2Count.trackCount)

        // Verify getCrateTracksWithLinks ordered by added_at ASC
        val c1Tracks = roomDb.downloadCrateDao().getCrateTracksWithLinks(crate1Id).first()
        assertEquals(2, c1Tracks.size)
        assertEquals(1L, c1Tracks[0].track.id) // addedAt = 100
        assertEquals(2L, c1Tracks[1].track.id) // addedAt = 200
        assertEquals(1, c1Tracks[0].links.size)
        assertEquals("https://toneden.io/track1", c1Tracks[0].links[0].url)

        // Verify getCrateIdsForTrack
        val crateIdsForTrack1 = roomDb.downloadCrateDao().getCrateIdsForTrack(1L).first()
        assertEquals(2, crateIdsForTrack1.size)
        assertTrue(crateIdsForTrack1.contains(crate1Id))
        assertTrue(crateIdsForTrack1.contains(crate2Id))

        // Verify removing single track
        roomDb.downloadCrateDao().removeTrack(crate1Id, 1L)
        val c1TracksAfterRemove = roomDb.downloadCrateDao().getCrateTracksWithLinks(crate1Id).first()
        assertEquals(1, c1TracksAfterRemove.size)
        assertEquals(2L, c1TracksAfterRemove[0].track.id)
        // Track 1 still exists in tracks table
        assertNotNull(roomDb.trackDao().getTrackById(1L))

        // Verify deleting crate cascades to download_crate_tracks WITHOUT deleting tracks
        roomDb.downloadCrateDao().deleteCrate(crate2Id)
        val cratesAfterDelete = roomDb.downloadCrateDao().getCratesWithCount().first()
        assertEquals(1, cratesAfterDelete.size)
        assertNotNull(roomDb.trackDao().getTrackById(1L))
        assertNotNull(roomDb.trackDao().getTrackById(2L))

        // Verify deleting a track from tracks table cascades to download_crate_tracks
        val track2Entity = roomDb.trackDao().getTrackById(2L)
        assertNotNull(track2Entity)
        roomDb.trackDao().deleteTrack(track2Entity!!)

        val c1TracksAfterTrackDelete = roomDb.downloadCrateDao().getCrateTracksWithLinks(crate1Id).first()
        assertTrue(c1TracksAfterTrackDelete.isEmpty())

        val c1CountAfterTrackDelete = roomDb.downloadCrateDao().getCratesWithCount().first().first { it.id == crate1Id }
        assertEquals(0, c1CountAfterTrackDelete.trackCount)

        roomDb.close()
    }

    private fun createV4Schema(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS sources (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                sc_id INTEGER NOT NULL,
                kind TEXT NOT NULL,
                title TEXT NOT NULL,
                url TEXT NOT NULL,
                active INTEGER NOT NULL DEFAULT 1,
                newest_seen_sc_track_id INTEGER,
                last_scan_at INTEGER,
                resume_cursor TEXT,
                pending_newest_sc_track_id INTEGER
            )
            """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_sources_sc_id_kind ON sources(sc_id, kind)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tracks` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `sc_track_id` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `artist` TEXT NOT NULL,
                `artwork_url` TEXT,
                `permalink_url` TEXT NOT NULL,
                `duration_ms` INTEGER NOT NULL,
                `state` TEXT NOT NULL DEFAULT 'inbox',
                `added_at` INTEGER NOT NULL,
                `state_changed_at` INTEGER NOT NULL,
                `bpm` REAL,
                `bpm_manual` INTEGER NOT NULL DEFAULT 0,
                `key_camelot` TEXT,
                `key_musical` TEXT,
                `key_manual` INTEGER NOT NULL DEFAULT 0,
                `analysis_status` TEXT NOT NULL DEFAULT 'pending',
                `liked_at` INTEGER,
                `analysis_note` TEXT,
                `tag_genre` TEXT,
                `tag_energy` TEXT,
                `tag_vocal` TEXT,
                `tag_status` TEXT NOT NULL DEFAULT 'Untested'
            )
            """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_tracks_sc_track_id` ON `tracks` (`sc_track_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `idx_tracks_state` ON `tracks` (`state` ASC, `state_changed_at` DESC)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS track_sources (
                track_id INTEGER NOT NULL,
                source_id INTEGER NOT NULL,
                acted_at INTEGER,
                PRIMARY KEY(track_id, source_id),
                FOREIGN KEY(track_id) REFERENCES tracks(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(source_id) REFERENCES sources(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_track_sources_source_id ON track_sources(source_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_track_sources_acted_at ON track_sources(acted_at)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS links (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                track_id INTEGER NOT NULL,
                url TEXT NOT NULL,
                kind TEXT NOT NULL,
                category TEXT NOT NULL DEFAULT 'download',
                host TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'unchecked',
                http_code INTEGER,
                final_url TEXT,
                checked_at INTEGER,
                FOREIGN KEY(track_id) REFERENCES tracks(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_links_track_id_url ON links(track_id, url)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_links_track_id ON links(track_id)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS crates (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS crate_tracks (
                crate_id INTEGER NOT NULL,
                track_id INTEGER NOT NULL,
                added_at INTEGER NOT NULL,
                PRIMARY KEY(crate_id, track_id),
                FOREIGN KEY(crate_id) REFERENCES crates(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(track_id) REFERENCES tracks(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_crate_tracks_track_id ON crate_tracks(track_id)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS settings (
                `key` TEXT NOT NULL,
                `value` TEXT NOT NULL,
                PRIMARY KEY(`key`)
            )
            """.trimIndent()
        )
    }
}
