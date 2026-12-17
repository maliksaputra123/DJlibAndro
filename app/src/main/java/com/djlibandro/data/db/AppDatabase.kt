package com.djlibandro.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.djlibandro.data.db.dao.CrateDao
import com.djlibandro.data.db.dao.DownloadCrateDao
import com.djlibandro.data.db.dao.LinkDao
import com.djlibandro.data.db.dao.LocalTrackDao
import com.djlibandro.data.db.dao.SettingsDao
import com.djlibandro.data.db.dao.SourceDao
import com.djlibandro.data.db.dao.TrackDao
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.CrateTrackCrossRef
import com.djlibandro.data.db.entity.DownloadCrateEntity
import com.djlibandro.data.db.entity.DownloadCrateTrackCrossRef
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.LocalTrackEntity
import com.djlibandro.data.db.entity.SettingEntity
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackSourceCrossRef

@Database(
    entities = [
        SourceEntity::class,
        TrackEntity::class,
        TrackSourceCrossRef::class,
        LinkEntity::class,
        CrateEntity::class,
        CrateTrackCrossRef::class,
        SettingEntity::class,
        DownloadCrateEntity::class,
        DownloadCrateTrackCrossRef::class,
        LocalTrackEntity::class
    ],
    version = 6,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sourceDao(): SourceDao
    abstract fun trackDao(): TrackDao
    abstract fun linkDao(): LinkDao
    abstract fun crateDao(): CrateDao
    abstract fun settingsDao(): SettingsDao
    abstract fun downloadCrateDao(): DownloadCrateDao
    abstract fun localTrackDao(): LocalTrackDao

    companion object {
        const val DATABASE_NAME = "djlibandro.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tracks ADD COLUMN liked_at INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE tracks ADD COLUMN analysis_note TEXT DEFAULT NULL")
                db.execSQL(
                    """
                    UPDATE tracks 
                    SET analysis_status = 'pending' 
                    WHERE analysis_status = 'unavailable' 
                      AND (bpm_manual = 0 OR bpm_manual IS NULL) 
                      AND (key_manual = 0 OR key_manual IS NULL)
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Add resumable scan columns to sources
                db.execSQL("ALTER TABLE sources ADD COLUMN resume_cursor TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE sources ADD COLUMN pending_newest_sc_track_id INTEGER DEFAULT NULL")

                // 2. Add acted_at to track_sources
                db.execSQL("ALTER TABLE track_sources ADD COLUMN acted_at INTEGER DEFAULT NULL")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_track_sources_acted_at ON track_sources(acted_at)")

                // 3. Backfill acted_at from tracks.liked_at for likes sources
                db.execSQL(
                    """
                    UPDATE track_sources 
                    SET acted_at = (SELECT liked_at FROM tracks WHERE tracks.id = track_sources.track_id)
                    WHERE source_id IN (SELECT id FROM sources WHERE kind = 'likes')
                    """.trimIndent()
                )

                // 4. One-time re-analysis reset for unedited library tracks
                db.execSQL(
                    """
                    UPDATE tracks 
                    SET analysis_status = 'pending' 
                    WHERE state = 'library' 
                      AND (bpm_manual = 0 OR bpm_manual IS NULL) 
                      AND (key_manual = 0 OR key_manual IS NULL)
                    """.trimIndent()
                )
                db.execSQL("INSERT OR REPLACE INTO settings (key, value) VALUES ('fix2_reanalyze_done', 'true')")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tracks ADD COLUMN tag_genre TEXT")
                db.execSQL("ALTER TABLE tracks ADD COLUMN tag_energy TEXT")
                db.execSQL("ALTER TABLE tracks ADD COLUMN tag_vocal TEXT")
                db.execSQL("ALTER TABLE tracks ADD COLUMN tag_status TEXT NOT NULL DEFAULT 'Untested'")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS download_crates (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, uuid TEXT NOT NULL, name TEXT NOT NULL, created_at INTEGER NOT NULL)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_download_crates_uuid ON download_crates (uuid)")
                db.execSQL("CREATE TABLE IF NOT EXISTS download_crate_tracks (crate_id INTEGER NOT NULL, track_id INTEGER NOT NULL, added_at INTEGER NOT NULL, PRIMARY KEY(crate_id, track_id), FOREIGN KEY(crate_id) REFERENCES download_crates(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(track_id) REFERENCES tracks(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_download_crate_tracks_track_id ON download_crate_tracks (track_id)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_tracks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `track_uuid` TEXT NOT NULL,
                        `audio_hash` TEXT NOT NULL,
                        `relative_path` TEXT NOT NULL,
                        `absolute_path` TEXT NOT NULL,
                        `content_uri` TEXT,
                        `title` TEXT NOT NULL,
                        `artist` TEXT NOT NULL,
                        `duration_ms` INTEGER NOT NULL DEFAULT 0,
                        `source_type` TEXT NOT NULL DEFAULT 'phone',
                        `source_url` TEXT,
                        `tag_genre` TEXT,
                        `tag_energy` TEXT,
                        `tag_vocal` TEXT,
                        `tag_status` TEXT NOT NULL DEFAULT 'Untested',
                        `missing` INTEGER NOT NULL DEFAULT 0,
                        `added_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_local_tracks_audio_hash` ON `local_tracks` (`audio_hash`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_tracks_relative_path` ON `local_tracks` (`relative_path`)")
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
