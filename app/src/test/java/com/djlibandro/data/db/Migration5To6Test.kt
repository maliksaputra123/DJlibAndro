package com.djlibandro.data.db

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.djlibandro.data.db.entity.LocalTrackEntity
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
class Migration5To6Test {

    private lateinit var context: Context
    private val dbName = "test_migration_5_6.db"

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
    fun migration5To6PreservesAllV5DataAndCreatesLocalTracksTable() = runBlocking {
        val factory = FrameworkSQLiteOpenHelperFactory()
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(5) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    createV5Schema(db)
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()

        val helper = factory.create(config)
        val v5Db = helper.writableDatabase
        v5Db.execSQL(
            "INSERT INTO sources (id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at) " +
                "VALUES (1, 1001, 'likes', 'Account A', 'https://soundcloud.com/a/likes', 1, 500, 1700000000000)"
        )
        v5Db.execSQL(
            "INSERT INTO tracks (id, sc_track_id, title, artist, permalink_url, duration_ms, state, added_at, state_changed_at, tag_genre, tag_energy, tag_vocal, tag_status) " +
                "VALUES (1, 101, 'Existing Track', 'Existing Artist', 'https://sc/1', 180000, 'library', 1000, 1000, 'Tech House', 'High', 'Pop', 'Proven')"
        )
        v5Db.execSQL("INSERT INTO download_crates (id, uuid, name, created_at) VALUES (1, 'dc-uuid-1', 'Gig Crate', 5000)")
        v5Db.execSQL("INSERT INTO download_crate_tracks (crate_id, track_id, added_at) VALUES (1, 1, 5500)")
        v5Db.execSQL("INSERT INTO settings (key, value) VALUES ('haptics_enabled', 'true')")
        v5Db.close()
        helper.close()

        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6
            )
            .build()

        // 1. Existing v5 data untouched
        val preserved = roomDb.trackDao().getTrackById(1L)
        assertNotNull(preserved)
        assertEquals("Existing Track", preserved?.title)
        assertEquals("Tech House", preserved?.tagGenre)
        assertEquals("Proven", preserved?.tagStatus)

        val preservedCrates = roomDb.downloadCrateDao().getCratesWithCount().first()
        assertEquals(1, preservedCrates.size)
        assertEquals("Gig Crate", preservedCrates[0].name)

        // 2. New local_tracks table works cleanly
        val insertedId = roomDb.localTrackDao().insert(
            LocalTrackEntity(
                trackUuid = "uuid-local-1",
                audioHash = "p1:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                relativePath = "FILE LAGU/_BARU/Fisher - Losing It.mp3",
                absolutePath = "/storage/emulated/0/Music/DJLIB/FILE LAGU/_BARU/Fisher - Losing It.mp3",
                title = "Losing It",
                artist = "Fisher",
                durationMs = 240000L,
                sourceType = "phone",
                tagGenre = "Tech House",
                tagEnergy = "Peak",
                tagVocal = "Instrumental",
                tagStatus = "Proven",
                addedAt = 10000L,
                updatedAt = 10000L
            )
        )
        assertTrue(insertedId > 0L)

        // Duplicate audio_hash ignored (non-destructive)
        val dupId = roomDb.localTrackDao().insert(
            LocalTrackEntity(
                trackUuid = "uuid-local-dup",
                audioHash = "p1:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                relativePath = "FILE LAGU/dup.mp3",
                absolutePath = "/storage/emulated/0/Music/DJLIB/FILE LAGU/dup.mp3",
                title = "Dup",
                artist = "Dup",
                addedAt = 11000L,
                updatedAt = 11000L
            )
        )
        assertEquals(-1L, dupId)

        val available = roomDb.localTrackDao().observeAvailableTracks().first()
        assertEquals(1, available.size)
        assertEquals("Tech House", available[0].tagGenre)

        // Marking missing hides from available list without deleting row (AMD-008)
        roomDb.localTrackDao().setMissing(insertedId, missing = true, updatedAt = 12000L)
        assertTrue(roomDb.localTrackDao().observeAvailableTracks().first().isEmpty())
        assertEquals(1, roomDb.localTrackDao().getAllTracks().size)

        roomDb.close()
    }

    private fun createV5Schema(db: SupportSQLiteDatabase) {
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
        db.execSQL("CREATE TABLE IF NOT EXISTS crates (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, created_at INTEGER NOT NULL)")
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
        db.execSQL("CREATE TABLE IF NOT EXISTS download_crates (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, uuid TEXT NOT NULL, name TEXT NOT NULL, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_download_crates_uuid ON download_crates (uuid)")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS download_crate_tracks (
                crate_id INTEGER NOT NULL,
                track_id INTEGER NOT NULL,
                added_at INTEGER NOT NULL,
                PRIMARY KEY(crate_id, track_id),
                FOREIGN KEY(crate_id) REFERENCES download_crates(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(track_id) REFERENCES tracks(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_download_crate_tracks_track_id ON download_crate_tracks (track_id)")
        db.execSQL("CREATE TABLE IF NOT EXISTS settings (`key` TEXT NOT NULL, `value` TEXT NOT NULL, PRIMARY KEY(`key`))")
    }
}
