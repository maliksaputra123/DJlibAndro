package com.djlibandro.data.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.sqlite.db.SupportSQLiteQuery
import com.djlibandro.data.db.entity.CrateTrackCrossRef
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackSourceCrossRef
import com.djlibandro.data.db.entity.TrackWithLinks
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrack(track: TrackEntity): Long

    @Delete
    suspend fun deleteTrack(track: TrackEntity)

    @Query("SELECT * FROM tracks WHERE id = :id LIMIT 1")
    suspend fun getTrackById(id: Long): TrackEntity?

    @Query("SELECT * FROM tracks WHERE sc_track_id = :scTrackId LIMIT 1")
    suspend fun getTrackByScId(scTrackId: Long): TrackEntity?

    @Query("SELECT * FROM tracks WHERE state = :state ORDER BY state_changed_at DESC")
    fun getTracksByState(state: String): Flow<List<TrackEntity>>

    @Query("""
        SELECT * FROM tracks 
        WHERE state = 'inbox' 
        ORDER BY CASE WHEN liked_at IS NOT NULL THEN 0 ELSE 1 END, liked_at DESC, state_changed_at DESC, id DESC
    """)
    fun getInboxTracks(): Flow<List<TrackEntity>>

    @Transaction
    @Query("SELECT * FROM tracks WHERE state = :state ORDER BY state_changed_at DESC")
    fun getTracksWithLinksByState(state: String): Flow<List<TrackWithLinks>>

    @Query("""
        SELECT DISTINCT t.* FROM tracks t
        INNER JOIN links l ON t.id = l.track_id
        WHERE t.state = :state AND l.category = 'download' AND l.status != 'dead'
        ORDER BY t.state_changed_at DESC
    """)
    fun getTracksByStateHasLink(state: String): Flow<List<TrackEntity>>

    @Query("UPDATE tracks SET state = :newState, state_changed_at = :changedAt WHERE id = :id")
    suspend fun updateTrackState(id: Long, newState: String, changedAt: Long)

    @Query("UPDATE tracks SET bpm = :bpm, bpm_manual = 1 WHERE id = :id")
    suspend fun updateTrackBpmManual(id: Long, bpm: Float)

    @Query("UPDATE tracks SET key_camelot = :camelot, key_musical = :musical, key_manual = 1 WHERE id = :id")
    suspend fun updateTrackKeyManual(id: Long, camelot: String, musical: String)

    @Query("""
        UPDATE tracks 
        SET bpm = CASE WHEN bpm_manual = 1 THEN bpm ELSE :bpm END,
            key_camelot = CASE WHEN key_manual = 1 THEN key_camelot ELSE :camelot END,
            key_musical = CASE WHEN key_manual = 1 THEN key_musical ELSE :musical END,
            analysis_status = :status,
            analysis_note = :note
        WHERE id = :id
    """)
    suspend fun updateTrackAnalysisResult(
        id: Long,
        bpm: Float?,
        camelot: String?,
        musical: String?,
        status: String,
        note: String? = null
    )

    @Query("UPDATE tracks SET liked_at = :likedAt WHERE id = :id")
    suspend fun updateTrackLikedAt(id: Long, likedAt: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrackSourceCrossRef(crossRef: TrackSourceCrossRef)

    @Query("SELECT COUNT(*) > 0 FROM track_sources WHERE track_id = :trackId AND source_id = :sourceId")
    suspend fun isTrackLinkedToSource(trackId: Long, sourceId: Long): Boolean

    @Query("""
        SELECT t.* FROM tracks t
        INNER JOIN track_sources ts ON t.id = ts.track_id
        WHERE ts.source_id = :sourceId
        ORDER BY t.state_changed_at DESC
    """)
    fun getTracksForSource(sourceId: Long): Flow<List<TrackEntity>>

    @Query("""
        SELECT * FROM tracks 
        WHERE state = :state AND (title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%')
        ORDER BY state_changed_at DESC
    """)
    fun searchTracksByState(state: String, query: String): Flow<List<TrackEntity>>

    @Query("UPDATE tracks SET analysis_status = :status, analysis_note = :note WHERE id = :id")
    suspend fun updateTrackAnalysisStatus(id: Long, status: String, note: String? = null)

    @Query("SELECT COUNT(*) FROM tracks WHERE state = 'library' AND analysis_status = 'pending'")
    fun getPendingAnalysisCount(): Flow<Int>

    @Query("SELECT * FROM tracks WHERE state = 'library' AND analysis_status = 'pending' ORDER BY state_changed_at ASC LIMIT 1")
    suspend fun getNextPendingLibraryTrack(): TrackEntity?

    @Query("SELECT * FROM tracks WHERE state = 'library' AND analysis_status = 'pending' AND id NOT IN (:excludeIds) ORDER BY state_changed_at ASC LIMIT 1")
    suspend fun getNextPendingLibraryTrackExcluding(excludeIds: List<Long>): TrackEntity?

    @Query("SELECT * FROM tracks WHERE state = 'library' AND analysis_status = 'analyzing' LIMIT 1")
    suspend fun getCurrentlyAnalyzingTrack(): TrackEntity?

    @Query("UPDATE tracks SET analysis_status = 'pending' WHERE analysis_status = 'analyzing'")
    suspend fun resetAnalyzingToPending(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateTrackSourceCrossRef(crossRef: TrackSourceCrossRef)

    @Query("UPDATE track_sources SET acted_at = :actedAt WHERE track_id = :trackId AND source_id = :sourceId AND (acted_at IS NULL OR acted_at < :actedAt)")
    suspend fun updateTrackSourceActedAt(trackId: Long, sourceId: Long, actedAt: Long)

    @Query("""
        SELECT 
            s.id AS id,
            s.sc_id AS scId,
            s.kind AS kind,
            s.title AS title,
            COUNT(DISTINCT CASE WHEN t.state = 'inbox' THEN t.id END) AS inboxCount
        FROM sources s
        LEFT JOIN track_sources ts ON s.id = ts.source_id
        LEFT JOIN tracks t ON ts.track_id = t.id
        WHERE s.active = 1
        GROUP BY s.id
        ORDER BY s.title ASC
    """)
    fun getActiveSourcesWithInboxCount(): Flow<List<SourceWithInboxCount>>

    @Query("SELECT COUNT(*) FROM tracks WHERE state = 'inbox'")
    fun getTotalInboxCount(): Flow<Int>

    @Transaction
    @Query("""
        SELECT t.* FROM tracks t
        LEFT JOIN track_sources ts ON t.id = ts.track_id
        LEFT JOIN sources s ON ts.source_id = s.id
        LEFT JOIN links l ON t.id = l.track_id
        WHERE t.state = 'inbox'
          AND (:scId IS NULL OR (s.kind = 'playlist' AND s.id = :scId) OR (s.kind != 'playlist' AND s.sc_id = :scId))
          AND (:kind IS NULL OR s.kind = :kind)
          AND (:actedAtMin IS NULL OR ts.acted_at >= :actedAtMin)
          AND (:actedAtMax IS NULL OR ts.acted_at <= :actedAtMax)
          AND (:hasLink = 0 OR (l.category = 'download' AND l.status != 'dead'))
        GROUP BY t.id
        ORDER BY CASE WHEN MAX(ts.acted_at) IS NOT NULL THEN 0 ELSE 1 END, MAX(ts.acted_at) DESC, t.state_changed_at DESC, t.id DESC
    """)
    fun getFilteredInboxTracksWithLinks(
        scId: Long? = null,
        kind: String? = null,
        actedAtMin: Long? = null,
        actedAtMax: Long? = null,
        hasLink: Int = 0
    ): Flow<List<TrackWithLinks>>

    @Transaction
    @Query("""
        SELECT t.* FROM tracks t
        LEFT JOIN track_sources ts ON t.id = ts.track_id
        LEFT JOIN sources s ON ts.source_id = s.id
        LEFT JOIN links l ON t.id = l.track_id
        WHERE t.state = 'inbox'
          AND (:scId IS NULL OR (s.kind = 'playlist' AND s.id = :scId) OR (s.kind != 'playlist' AND s.sc_id = :scId))
          AND (:kind IS NULL OR s.kind = :kind)
          AND (:actedAtMin IS NULL OR ts.acted_at >= :actedAtMin)
          AND (:actedAtMax IS NULL OR ts.acted_at <= :actedAtMax)
          AND (:hasLink = 0 OR (l.category = 'download' AND l.status != 'dead'))
        GROUP BY t.id
        ORDER BY CASE WHEN MAX(ts.acted_at) IS NOT NULL THEN 0 ELSE 1 END, MAX(ts.acted_at) DESC, t.state_changed_at DESC, t.id DESC
    """)
    fun getFilteredInboxTracksWithLinksPaged(
        scId: Long? = null,
        kind: String? = null,
        actedAtMin: Long? = null,
        actedAtMax: Long? = null,
        hasLink: Int = 0
    ): PagingSource<Int, TrackWithLinks>

    @Query("""
        SELECT t.id FROM tracks t
        LEFT JOIN track_sources ts ON t.id = ts.track_id
        LEFT JOIN sources s ON ts.source_id = s.id
        LEFT JOIN links l ON t.id = l.track_id
        WHERE t.state = 'inbox'
          AND (:scId IS NULL OR (s.kind = 'playlist' AND s.id = :scId) OR (s.kind != 'playlist' AND s.sc_id = :scId))
          AND (:kind IS NULL OR s.kind = :kind)
          AND (:actedAtMin IS NULL OR ts.acted_at >= :actedAtMin)
          AND (:actedAtMax IS NULL OR ts.acted_at <= :actedAtMax)
          AND (:hasLink = 0 OR (l.category = 'download' AND l.status != 'dead'))
        GROUP BY t.id
        ORDER BY CASE WHEN MAX(ts.acted_at) IS NOT NULL THEN 0 ELSE 1 END, MAX(ts.acted_at) DESC, t.state_changed_at DESC, t.id DESC
    """)
    fun getFilteredInboxTrackIds(
        scId: Long? = null,
        kind: String? = null,
        actedAtMin: Long? = null,
        actedAtMax: Long? = null,
        hasLink: Int = 0
    ): Flow<List<Long>>

    @Transaction
    @Query("SELECT * FROM tracks WHERE state = 'queue' ORDER BY state_changed_at DESC")
    fun getQueueTracksWithLinksPaged(): PagingSource<Int, TrackWithLinks>

    @Query("SELECT id FROM tracks WHERE state = 'queue' ORDER BY state_changed_at DESC")
    fun getQueueTrackIds(): Flow<List<Long>>

    @RawQuery(observedEntities = [TrackEntity::class, CrateTrackCrossRef::class])
    fun getLibraryTracksPaged(query: SupportSQLiteQuery): PagingSource<Int, TrackEntity>

    @RawQuery(observedEntities = [TrackEntity::class, CrateTrackCrossRef::class])
    fun getLibraryTrackIds(query: SupportSQLiteQuery): Flow<List<Long>>

    @Query("""
        SELECT COUNT(*) FROM tracks 
        WHERE state = 'library' 
          AND (bpm_manual = 0 OR bpm_manual IS NULL) 
          AND (key_manual = 0 OR key_manual IS NULL)
    """)
    suspend fun countUneditedLibraryTracks(): Int

    @Query("""
        UPDATE tracks 
        SET analysis_status = 'pending' 
        WHERE state = 'library' 
          AND (bpm_manual = 0 OR bpm_manual IS NULL) 
          AND (key_manual = 0 OR key_manual IS NULL)
    """)
    suspend fun resetUneditedLibraryTracksToPending(): Int

    @Query("""
        SELECT 
            s.sc_id AS scId,
            COUNT(DISTINCT CASE WHEN t.state = 'inbox' THEN t.id END) AS inboxCount
        FROM sources s
        LEFT JOIN track_sources ts ON s.id = ts.source_id
        LEFT JOIN tracks t ON ts.track_id = t.id
        WHERE s.active = 1 AND s.kind != 'playlist'
        GROUP BY s.sc_id
    """)
    fun getUserAccountInboxCounts(): Flow<List<UserAccountInboxCount>>

    @Query("""
        SELECT t.id, t.sc_track_id, t.state, COALESCE(ts.acted_at, t.liked_at) AS acted_at FROM tracks t
        INNER JOIN track_sources ts ON t.id = ts.track_id
        WHERE ts.source_id = :sourceId AND t.state IN ('inbox', 'queue')
        ORDER BY CASE WHEN COALESCE(ts.acted_at, t.liked_at) IS NOT NULL THEN 0 ELSE 1 END, COALESCE(ts.acted_at, t.liked_at) DESC, t.id DESC
        LIMIT :limit
    """)
    suspend fun getInboxAndQueueTracksForSource(sourceId: Long, limit: Int = 50): List<TrackIdStateScId>

    @Query("DELETE FROM track_sources WHERE track_id = :trackId AND source_id = :sourceId")
    suspend fun deleteTrackSource(trackId: Long, sourceId: Long): Int

    @Query("SELECT COUNT(*) FROM track_sources WHERE track_id = :trackId")
    suspend fun countTrackSourcesForTrack(trackId: Long): Int

    @Query("DELETE FROM links WHERE track_id = :trackId")
    suspend fun deleteLinksForTrack(trackId: Long): Int

    @Query("DELETE FROM tracks WHERE id = :trackId AND state IN ('inbox', 'queue')")
    suspend fun deleteInboxOrQueueTrack(trackId: Long): Int
}

data class TrackIdStateScId(
    val id: Long,
    @androidx.room.ColumnInfo(name = "sc_track_id") val scTrackId: Long,
    val state: String,
    @androidx.room.ColumnInfo(name = "acted_at") val actedAt: Long?
)

data class SourceWithInboxCount(
    val id: Long,
    val scId: Long,
    val kind: String,
    val title: String,
    val inboxCount: Int
)

data class UserAccountInboxCount(
    val scId: Long,
    val inboxCount: Int
)
