package com.djlibandro.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.djlibandro.data.db.entity.SourceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SourceDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSource(source: SourceEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSources(sources: List<SourceEntity>): List<Long>

    @Update
    suspend fun updateSource(source: SourceEntity)

    @Delete
    suspend fun deleteSource(source: SourceEntity)

    @Query("DELETE FROM sources WHERE id = :id")
    suspend fun deleteSourceById(id: Long)

    @Query("SELECT * FROM sources ORDER BY id ASC")
    fun getAllSources(): Flow<List<SourceEntity>>

    @Query("SELECT * FROM sources WHERE active = 1 ORDER BY id ASC")
    fun getActiveSources(): Flow<List<SourceEntity>>

    @Query("SELECT * FROM sources WHERE id = :id LIMIT 1")
    suspend fun getSourceById(id: Long): SourceEntity?

    @Query("SELECT * FROM sources WHERE sc_id = :scId AND kind = :kind LIMIT 1")
    suspend fun getSourceByScIdAndKind(scId: Long, kind: String): SourceEntity?

    @Query("""
        SELECT s.* FROM sources s
        INNER JOIN track_sources ts ON s.id = ts.source_id
        WHERE ts.track_id = :trackId
        ORDER BY s.title ASC
    """)
    fun getSourcesForTrack(trackId: Long): Flow<List<SourceEntity>>

    @Query("SELECT COUNT(*) FROM track_sources WHERE source_id = :sourceId")
    fun getTrackCountForSource(sourceId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM track_sources WHERE source_id = :sourceId")
    suspend fun countTracksForSource(sourceId: Long): Int

    @Query("UPDATE sources SET resume_cursor = :resumeCursor, pending_newest_sc_track_id = :pendingNewestScTrackId, last_scan_at = :lastScanAt WHERE id = :id")
    suspend fun updateScanProgress(id: Long, resumeCursor: String?, pendingNewestScTrackId: Long?, lastScanAt: Long)

    @Query("UPDATE sources SET resume_cursor = NULL, pending_newest_sc_track_id = NULL, newest_seen_sc_track_id = :newestSeenScTrackId, last_scan_at = :lastScanAt WHERE id = :id")
    suspend fun completeScan(id: Long, newestSeenScTrackId: Long?, lastScanAt: Long)

    @Query("UPDATE sources SET last_scan_at = :lastScanAt WHERE id = :id")
    suspend fun updateSourceLastScanAt(id: Long, lastScanAt: Long)

    @Query("UPDATE sources SET resume_cursor = NULL, pending_newest_sc_track_id = NULL, newest_seen_sc_track_id = NULL")
    suspend fun resetAllSourceScanMarkers()
}
