package com.djlibandro.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.djlibandro.data.db.dao.CrateDao
import com.djlibandro.data.db.dao.LinkDao
import com.djlibandro.data.db.dao.SettingsDao
import com.djlibandro.data.db.dao.SourceDao
import com.djlibandro.data.db.dao.TrackDao
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.CrateTrackCrossRef
import com.djlibandro.data.db.entity.LinkEntity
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
        SettingEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sourceDao(): SourceDao
    abstract fun trackDao(): TrackDao
    abstract fun linkDao(): LinkDao
    abstract fun crateDao(): CrateDao
    abstract fun settingsDao(): SettingsDao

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

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
