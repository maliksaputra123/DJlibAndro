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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class Migration2To3Test {

    private lateinit var context: Context
    private val dbName = "test_migration_2_3.db"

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
    fun testMigration2To3PreservesDataAndUpdatesSchema() = runBlocking {
        // Step 1: Create database with Room v2 schema directly via SQLite
        val factory = FrameworkSQLiteOpenHelperFactory()
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(2) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    createV2Schema(db)
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()

        val helper = factory.create(config)
        val v2Db = helper.writableDatabase

        // Step 2: Insert sample v2 data
        // Two active sources (different accounts/sources)
        v2Db.execSQL(
            "INSERT INTO sources (id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at) " +
                    "VALUES (1, 1001, 'likes', 'Account A — Likes', 'https://soundcloud.com/acc_a/likes', 1, 500, 1600000000000)"
        )
        v2Db.execSQL(
            "INSERT INTO sources (id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at) " +
                    "VALUES (2, 1002, 'likes', 'Account B — Likes', 'https://soundcloud.com/acc_b/likes', 1, 600, 1600000000000)"
        )

        // Track 1: Unedited library track -> should be reset to 'pending' by MIGRATION_2_3
        v2Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note) " +
                    "VALUES (1, 101, 'Track 1', 'Artist A', 'https://art/1.jpg', 'https://sc/1', 180000, 'library', 1000, 1000, 120.0, 0, '8A', 'A min', 0, 'done', 1600000001000, NULL)"
        )
        v2Db.execSQL("INSERT INTO track_sources (track_id, source_id) VALUES (1, 1)")

        // Track 2: Manual edit preserved (bpm_manual = 1, key_manual = 1) -> must NOT be reset to pending
        v2Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note) " +
                    "VALUES (2, 102, 'Track 2', 'Artist B', 'https://art/2.jpg', 'https://sc/2', 200000, 'library', 2000, 2000, 130.0, 1, '5A', 'C min', 1, 'done', 1600000002000, 'Custom')"
        )
        v2Db.execSQL("INSERT INTO track_sources (track_id, source_id) VALUES (2, 1)")

        // Track 3: Shared track in inbox liked by both sources
        v2Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, liked_at, analysis_note) " +
                    "VALUES (3, 103, 'Shared Track', 'Artist C', 'https://art/3.jpg', 'https://sc/3', 220000, 'inbox', 3000, 3000, NULL, 0, NULL, NULL, 0, 'pending', 1600000003000, NULL)"
        )
        v2Db.execSQL("INSERT INTO track_sources (track_id, source_id) VALUES (3, 1)")
        v2Db.execSQL("INSERT INTO track_sources (track_id, source_id) VALUES (3, 2)")

        // Crates, links, settings in v2
        v2Db.execSQL("INSERT INTO crates (id, name, created_at) VALUES (1, 'House Crate', 5000)")
        v2Db.execSQL("INSERT INTO crate_tracks (crate_id, track_id, added_at) VALUES (1, 1, 5500)")
        v2Db.execSQL("INSERT INTO links (id, track_id, url, kind, category, host, status, checked_at) VALUES (1, 1, 'https://toneden.io/track1', 'buy_link', 'download', 'toneden.io', 'alive', 6000)")

        v2Db.close()
        helper.close()

        // Step 3: Run MIGRATION_2_3 by opening with Room
        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5, AppDatabase.MIGRATION_5_6)
            .build()

        // Step 4: Verify schema changes and data preservation
        // 1. Verify sources table now has resume_cursor and pending_newest_sc_track_id
        val sources = roomDb.sourceDao().getAllSources().first()
        assertEquals(2, sources.size)
        val source1 = sources.find { it.id == 1L }
        assertNotNull(source1)
        assertNull(source1?.resumeCursor)
        assertNull(source1?.pendingNewestScTrackId)

        // 2. Verify track 1 (unedited library track) was reset to pending for FIX 2 reanalysis
        val track1 = roomDb.trackDao().getTrackById(1L)
        assertNotNull(track1)
        assertEquals("pending", track1?.analysisStatus)
        assertEquals(1600000001000L, track1?.likedAt)

        // 3. Verify track 2 (manual edits) was NOT reset
        val track2 = roomDb.trackDao().getTrackById(2L)
        assertNotNull(track2)
        assertEquals("done", track2?.analysisStatus)
        assertEquals(130.0f, track2?.bpm ?: 0f, 0.01f)
        assertEquals(true, track2?.bpmManual)
        assertEquals("5A", track2?.keyCamelot)
        assertEquals(true, track2?.keyManual)

        // 4. Verify acted_at backfill on track_sources for likes sources
        val cursor = roomDb.openHelper.readableDatabase.query(
            "SELECT track_id, source_id, acted_at FROM track_sources WHERE track_id = 3 ORDER BY source_id ASC"
        )
        assertTrue(cursor.moveToFirst())
        assertEquals(3L, cursor.getLong(0))
        assertEquals(1L, cursor.getLong(1))
        assertEquals(1600000003000L, cursor.getLong(2))

        assertTrue(cursor.moveToNext())
        assertEquals(3L, cursor.getLong(0))
        assertEquals(2L, cursor.getLong(1))
        assertEquals(1600000003000L, cursor.getLong(2))
        cursor.close()

        // 5. Verify fix2_reanalyze_done setting flag was set
        val reanalyzeFlag = roomDb.settingsDao().get("fix2_reanalyze_done")
        assertEquals("true", reanalyzeFlag)

        // 6. Verify crates and links preserved
        val crates = roomDb.crateDao().getAllCrates().first()
        assertEquals(1, crates.size)
        assertEquals("House Crate", crates[0].name)

        val links = roomDb.linkDao().getLinksForTrack(1L).first()
        assertEquals(1, links.size)
        assertEquals("toneden.io", links[0].host)

        roomDb.close()
    }

    @Test
    fun testUserAccountInboxCounts_distinctCountWhenTrackInMultipleSources() = runBlocking {
        val roomDb = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        // Account with two sources: likes and reposts
        roomDb.sourceDao().insertSource(
            com.djlibandro.data.db.entity.SourceEntity(id = 10, scId = 999, kind = "likes", title = "User — Likes", url = "http://sc/1")
        )
        roomDb.sourceDao().insertSource(
            com.djlibandro.data.db.entity.SourceEntity(id = 20, scId = 999, kind = "reposts", title = "User — Reposts", url = "http://sc/2")
        )

        // Track in inbox linked to BOTH sources
        val trackId = roomDb.trackDao().insertTrack(
            com.djlibandro.data.db.entity.TrackEntity(
                id = 1,
                scTrackId = 555,
                title = "Duplicated in Sources",
                artist = "Artist",
                permalinkUrl = "http://sc/track",
                durationMs = 120000,
                state = "inbox",
                addedAt = 1000,
                stateChangedAt = 1000
            )
        )
        roomDb.trackDao().insertTrackSourceCrossRef(
            com.djlibandro.data.db.entity.TrackSourceCrossRef(trackId, 10, 1000)
        )
        roomDb.trackDao().insertTrackSourceCrossRef(
            com.djlibandro.data.db.entity.TrackSourceCrossRef(trackId, 20, 2000)
        )

        // Distinct count for scId 999 must be 1, NOT 2
        val userCounts = roomDb.trackDao().getUserAccountInboxCounts().first()
        assertEquals(1, userCounts.size)
        assertEquals(999L, userCounts[0].scId)
        assertEquals(1, userCounts[0].inboxCount)

        roomDb.close()
    }

    private fun createV2Schema(db: SupportSQLiteDatabase) {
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
                last_scan_at INTEGER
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
                PRIMARY KEY(track_id, source_id),
                FOREIGN KEY(track_id) REFERENCES tracks(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(source_id) REFERENCES sources(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_track_sources_track_id ON track_sources(track_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_track_sources_source_id ON track_sources(source_id)")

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
        db.execSQL("CREATE INDEX IF NOT EXISTS index_crate_tracks_crate_id ON crate_tracks(crate_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_crate_tracks_track_id ON crate_tracks(track_id)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS settings (
                key TEXT PRIMARY KEY NOT NULL,
                value TEXT NOT NULL
            )
            """.trimIndent()
        )
    }
}
