package com.djlibandro.data.db.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.djlibandro.data.db.entity.DownloadCrateEntity
import com.djlibandro.data.db.entity.DownloadCrateTrackCrossRef
import com.djlibandro.data.db.entity.TrackWithLinks
import kotlinx.coroutines.flow.Flow

data class DownloadCrateWithCount(
    val id: Long,
    val uuid: String,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "track_count") val trackCount: Int
)

@Dao
interface DownloadCrateDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrate(crate: DownloadCrateEntity): Long

    @Query("DELETE FROM download_crates WHERE id = :id")
    suspend fun deleteCrate(id: Long)

    @Query("SELECT * FROM download_crates WHERE id = :id LIMIT 1")
    suspend fun getCrateById(id: Long): DownloadCrateEntity?

    @Query("SELECT * FROM download_crates WHERE uuid = :uuid LIMIT 1")
    suspend fun getCrateByUuid(uuid: String): DownloadCrateEntity?

    @Query("""
        SELECT c.id, c.uuid, c.name, c.created_at, COUNT(ct.track_id) AS track_count
        FROM download_crates c
        LEFT JOIN download_crate_tracks ct ON c.id = ct.crate_id
        GROUP BY c.id
        ORDER BY c.created_at DESC
    """)
    fun getCratesWithCount(): Flow<List<DownloadCrateWithCount>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addTrack(crossRef: DownloadCrateTrackCrossRef): Long

    @Query("DELETE FROM download_crate_tracks WHERE crate_id = :crateId AND track_id = :trackId")
    suspend fun removeTrack(crateId: Long, trackId: Long)

    @Transaction
    @Query("""
        SELECT t.* FROM tracks t
        INNER JOIN download_crate_tracks ct ON t.id = ct.track_id
        WHERE ct.crate_id = :crateId
        ORDER BY ct.added_at ASC
    """)
    fun getCrateTracksWithLinks(crateId: Long): Flow<List<TrackWithLinks>>

    @Query("SELECT crate_id FROM download_crate_tracks WHERE track_id = :trackId")
    fun getCrateIdsForTrack(trackId: Long): Flow<List<Long>>

    @Query("SELECT crate_id FROM download_crate_tracks WHERE track_id = :trackId")
    suspend fun getCrateIdsForTrackSync(trackId: Long): List<Long>

    @Query("SELECT track_id, COUNT(crate_id) AS crate_count FROM download_crate_tracks GROUP BY track_id")
    fun getTrackCrateCounts(): Flow<List<TrackCrateCount>>
}

data class TrackCrateCount(
    @ColumnInfo(name = "track_id") val trackId: Long,
    @ColumnInfo(name = "crate_count") val crateCount: Int
)
