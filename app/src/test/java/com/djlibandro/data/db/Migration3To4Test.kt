package com.djlibandro.data.db

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class Migration3To4Test {

    private lateinit var context: Context
    private val dbName = "test_migration_3_4.db"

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
    fun testMigration3To4PreservesDataAndAddsTagColumns() = runBlocking {
        // Step 1: Create database with Room v3 schema directly via SQLite
        val factory = FrameworkSQLiteOpenHelperFactory()
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(3) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    createV3Schema(db)
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()

        val helper = factory.create(config)
        val v3Db = helper.writableDatabase

        // Step 2: Insert sample v3 data (inbox, queue, library)
        v3Db.execSQL(
            "INSERT INTO sources (id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at, resume_cursor, pending_newest_sc_track_id) " +
                    "VALUES (1, 1001, 'likes', 'Account A — Likes', 'https://soundcloud.com/acc_a/likes', 1, 500, 1600000000000, 'cursor_abc', 505)"
        )

        // Track 1: Inbox track
        v3Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note) " +
                    "VALUES (1, 101, 'Inbox Track', 'Artist A', 'https://art/1.jpg', 'https://sc/1', 180000, 'inbox', 1000, 1000, 120.0, 0, '8A', 'A min', 0, 'done', 1600000001000, 'Note 1')"
        )
        v3Db.execSQL("INSERT INTO track_sources (track_id, source_id, acted_at) VALUES (1, 1, 1600000001000)")

        // Track 2: Queue track
        v3Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note) " +
                    "VALUES (2, 102, 'Queue Track', 'Artist B', 'https://art/2.jpg', 'https://sc/2', 200000, 'queue', 2000, 2000, 130.0, 1, '5A', 'C min', 1, 'done', 1600000002000, 'Custom')"
        )
        v3Db.execSQL("INSERT INTO track_sources (track_id, source_id, acted_at) VALUES (2, 1, 1600000002000)")

        // Track 3: Library track
        v3Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note) " +
                    "VALUES (3, 103, 'Library Track', 'Artist C', 'https://art/3.jpg', 'https://sc/3', 220000, 'library', 3000, 3000, NULL, 0, NULL, NULL, 0, 'pending', 1600000003000, NULL)"
        )
        v3Db.execSQL("INSERT INTO track_sources (track_id, source_id, acted_at) VALUES (3, 1, 1600000003000)")

        // Crates, links, settings in v3
        v3Db.execSQL("INSERT INTO crates (id, name, created_at) VALUES (1, 'House Crate', 5000)")
        v3Db.execSQL("INSERT INTO crate_tracks (crate_id, track_id, added_at) VALUES (1, 3, 5500)")
        v3Db.execSQL("INSERT INTO links (id, track_id, url, kind, category, host, status, checked_at) VALUES (1, 1, 'https://toneden.io/track1', 'buy_link', 'download', 'toneden.io', 'alive', 6000)")
        v3Db.execSQL("INSERT INTO settings (key, value) VALUES ('some_key', 'some_val')")

        v3Db.close()
        helper.close()

        // Step 3: Run MIGRATION_3_4 by opening with Room
        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5, AppDatabase.MIGRATION_5_6)
            .build()

        // Step 4: Verify schema changes and data preservation
        // Verify all 3 tracks exist with their original data
        val track1 = roomDb.trackDao().getTrackById(1L)
        assertNotNull(track1)
        assertEquals("Inbox Track", track1?.title)
        assertEquals("Artist A", track1?.artist)
        assertEquals("inbox", track1?.state)
        assertEquals(120.0f, track1?.bpm)
        assertEquals("Note 1", track1?.analysisNote)
        assertNull(track1?.tagGenre)
        assertNull(track1?.tagEnergy)
        assertNull(track1?.tagVocal)
        assertEquals("Untested", track1?.tagStatus)

        val track2 = roomDb.trackDao().getTrackById(2L)
        assertNotNull(track2)
        assertEquals("Queue Track", track2?.title)
        assertEquals("Artist B", track2?.artist)
        assertEquals("queue", track2?.state)
        assertNull(track2?.tagGenre)
        assertNull(track2?.tagEnergy)
        assertNull(track2?.tagVocal)
        assertEquals("Untested", track2?.tagStatus)

        val track3 = roomDb.trackDao().getTrackById(3L)
        assertNotNull(track3)
        assertEquals("Library Track", track3?.title)
        assertEquals("Artist C", track3?.artist)
        assertEquals("library", track3?.state)
        assertNull(track3?.tagGenre)
        assertNull(track3?.tagEnergy)
        assertNull(track3?.tagVocal)
        assertEquals("Untested", track3?.tagStatus)

        // Verify DAO updateTags works and accepts nulls
        roomDb.trackDao().updateTags(
            id = 2L,
            genre = "UK Garage",
            energy = "High",
            vocal = "Rap",
            status = "Untested"
        )
        val updatedTrack2 = roomDb.trackDao().getTrackById(2L)
        assertEquals("UK Garage", updatedTrack2?.tagGenre)
        assertEquals("High", updatedTrack2?.tagEnergy)
        assertEquals("Rap", updatedTrack2?.tagVocal)
        assertEquals("Untested", updatedTrack2?.tagStatus)

        // Test updating with nulls for genre, energy, vocal
        roomDb.trackDao().updateTags(
            id = 2L,
            genre = null,
            energy = null,
            vocal = null,
            status = "Proven"
        )
        val clearedTrack2 = roomDb.trackDao().getTrackById(2L)
        assertNull(clearedTrack2?.tagGenre)
        assertNull(clearedTrack2?.tagEnergy)
        assertNull(clearedTrack2?.tagVocal)
        assertEquals("Proven", clearedTrack2?.tagStatus)

        // Check sources, crates, links still intact
        val sources = roomDb.sourceDao().getAllSources().first()
        assertEquals(1, sources.size)
        assertEquals("cursor_abc", sources[0].resumeCursor)
        assertEquals(505L, sources[0].pendingNewestScTrackId)

        val crates = roomDb.crateDao().getAllCrates().first()
        assertEquals(1, crates.size)
        assertEquals("House Crate", crates[0].name)

        val setting = roomDb.settingsDao().get("some_key")
        assertEquals("some_val", setting)

        roomDb.close()
    }

    private fun createV3Schema(db: SupportSQLiteDatabase) {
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
                `analysis_note` TEXT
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
