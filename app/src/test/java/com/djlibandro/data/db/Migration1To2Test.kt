package com.djlibandro.data.db

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.entity.TrackEntity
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class Migration1To2Test {

    private lateinit var context: Context
    private val dbName = "test_migration_1_2.db"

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
    fun testMigration1To2PreservesDataAndUpdatesSchema() = runBlocking {
        // Step 1: Create database with Room v1 schema directly via SQLite
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        val factory = FrameworkSQLiteOpenHelperFactory()
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    createV1Schema(db)
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()

        val helper = factory.create(config)
        val v1Db = helper.writableDatabase

        // Step 2: Insert sample v1 data
        // Sources
        v1Db.execSQL(
            "INSERT INTO sources (id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at) " +
                    "VALUES (1, 856062, 'likes', 'Skrillex Likes', 'https://soundcloud.com/skrillex/likes', 1, 9999, 1600000000000)"
        )

        // Track 1: unavailable WITHOUT manual edit -> should be reset to pending
        v1Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status) " +
                    "VALUES (1, 101, 'Track 1', 'Artist A', 'https://art/1.jpg', 'https://sc/1', 180000, 'library', 1000, 1000, NULL, 0, NULL, NULL, 0, 'unavailable')"
        )

        // Track 2: unavailable WITH manual BPM edit (bpm_manual = 1) -> must NOT be reset, bpm must remain
        v1Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status) " +
                    "VALUES (2, 102, 'Track 2', 'Artist B', 'https://art/2.jpg', 'https://sc/2', 200000, 'library', 2000, 2000, 126.0, 1, NULL, NULL, 0, 'unavailable')"
        )

        // Track 3: done analysis with manual edit -> remains done across both migrations
        v1Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status) " +
                    "VALUES (3, 103, 'Track 3', 'Artist C', 'https://art/3.jpg', 'https://sc/3', 220000, 'library', 3000, 3000, 128.0, 1, '8A', 'A minor', 1, 'done')"
        )

        // Track 4: inbox pending -> remains pending
        v1Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status) " +
                    "VALUES (4, 104, 'Track 4', 'Artist D', 'https://art/4.jpg', 'https://sc/4', 240000, 'inbox', 4000, 4000, NULL, 0, NULL, NULL, 0, 'pending')"
        )

        // Crates, links, settings
        v1Db.execSQL("INSERT INTO crates (id, name, created_at) VALUES (1, 'Peak Time', 5000)")
        v1Db.execSQL("INSERT INTO crate_tracks (crate_id, track_id, added_at) VALUES (1, 1, 5500)")
        v1Db.execSQL("INSERT INTO links (id, track_id, url, kind, category, host, status, checked_at) VALUES (1, 1, 'https://toneden.io/dl', 'buy_link', 'download', 'toneden.io', 'alive', 6000)")
        v1Db.execSQL("INSERT INTO settings (key, value) VALUES ('last_active_tab', 'inbox')")

        v1Db.close()
        helper.close()

        // Step 3: Open database with Room v2 and MIGRATION_1_2
        val appDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5, AppDatabase.MIGRATION_5_6)
            .build()

        // Step 4: Verify DAO queries and data integrity
        val trackDao = appDb.trackDao()
        val crateDao = appDb.crateDao()
        val linkDao = appDb.linkDao()
        val settingsDao = appDb.settingsDao()

        // Verify Track 1: reset to pending, likedAt is null, analysisNote is null
        val track1 = trackDao.getTrackById(1)
        assertNotNull(track1)
        assertEquals("pending", track1?.analysisStatus)
        assertNull(track1?.likedAt)
        assertNull(track1?.analysisNote)

        // Verify Track 2: manual edit preserved! Still unavailable, bpm is 126.0
        val track2 = trackDao.getTrackById(2)
        assertNotNull(track2)
        assertEquals("unavailable", track2?.analysisStatus)
        assertEquals(126.0f, track2?.bpm)
        assertEquals(true, track2?.bpmManual)

        // Verify Track 3: done preserved
        val track3 = trackDao.getTrackById(3)
        assertNotNull(track3)
        assertEquals("done", track3?.analysisStatus)
        assertEquals(128.0f, track3?.bpm)
        assertEquals("8A", track3?.keyCamelot)

        // Verify Track 4: inbox pending preserved
        val track4 = trackDao.getTrackById(4)
        assertNotNull(track4)
        assertEquals("pending", track4?.analysisStatus)

        // Verify Crate, Link, Settings preserved
        val crates = crateDao.getAllCrates().first()
        assertEquals(1, crates.size)
        assertEquals("Peak Time", crates[0].name)

        val links = linkDao.getLinksForTrack(1).first()
        assertEquals(1, links.size)
        assertEquals("toneden.io", links[0].host)

        val setting = settingsDao.get("last_active_tab")
        assertEquals("inbox", setting)

        // Test updating liked_at and analysis_note
        trackDao.updateTrackLikedAt(1, 1700000000000L)
        trackDao.updateTrackAnalysisStatus(1, "unavailable", "Preview only")

        val updatedTrack1 = trackDao.getTrackById(1)
        assertEquals(1700000000000L, updatedTrack1?.likedAt)
        assertEquals("unavailable", updatedTrack1?.analysisStatus)
        assertEquals("Preview only", updatedTrack1?.analysisNote)

        appDb.close()
    }

    private fun createV1Schema(db: SupportSQLiteDatabase) {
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

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tracks (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                sc_track_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                artist TEXT NOT NULL,
                artwork_url TEXT,
                permalink_url TEXT NOT NULL,
                duration_ms INTEGER NOT NULL,
                state TEXT NOT NULL DEFAULT 'inbox',
                added_at INTEGER NOT NULL,
                state_changed_at INTEGER NOT NULL,
                bpm REAL,
                bpm_manual INTEGER NOT NULL DEFAULT 0,
                key_camelot TEXT,
                key_musical TEXT,
                key_manual INTEGER NOT NULL DEFAULT 0,
                analysis_status TEXT NOT NULL DEFAULT 'pending'
            )
            """.trimIndent()
        )

        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_tracks_sc_track_id ON tracks (sc_track_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tracks_state ON tracks (state, state_changed_at DESC)")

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
