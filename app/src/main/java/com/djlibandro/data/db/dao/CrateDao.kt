package com.djlibandro.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.CrateTrackCrossRef
import com.djlibandro.data.db.entity.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CrateDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrate(crate: CrateEntity): Long

    @Update
    suspend fun updateCrate(crate: CrateEntity)

    @Delete
    suspend fun deleteCrate(crate: CrateEntity)

    @Query("DELETE FROM crates WHERE id = :id")
    suspend fun deleteCrateById(id: Long)

    @Query("SELECT * FROM crates ORDER BY name ASC")
    fun getAllCrates(): Flow<List<CrateEntity>>

    @Query("SELECT * FROM crates WHERE id = :id LIMIT 1")
    suspend fun getCrateById(id: Long): CrateEntity?

    @Query("SELECT * FROM crates WHERE name = :name LIMIT 1")
    suspend fun getCrateByName(name: String): CrateEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrateTrackCrossRef(crossRef: CrateTrackCrossRef)

    @Query("DELETE FROM crate_tracks WHERE crate_id = :crateId AND track_id = :trackId")
    suspend fun removeTrackFromCrate(crateId: Long, trackId: Long)

    @Query("""
        SELECT t.* FROM tracks t
        INNER JOIN crate_tracks ct ON t.id = ct.track_id
        WHERE ct.crate_id = :crateId
        ORDER BY ct.added_at DESC
    """)
    fun getTracksForCrate(crateId: Long): Flow<List<TrackEntity>>

    @Query("""
        SELECT c.* FROM crates c
        INNER JOIN crate_tracks ct ON c.id = ct.crate_id
        WHERE ct.track_id = :trackId
        ORDER BY c.name ASC
    """)
    fun getCratesForTrack(trackId: Long): Flow<List<CrateEntity>>

    @Query("UPDATE crates SET name = :name WHERE id = :id")
    suspend fun renameCrate(id: Long, name: String)

    @Query("SELECT track_id FROM crate_tracks WHERE crate_id = :crateId")
    fun getTrackIdsForCrate(crateId: Long): Flow<List<Long>>

    @Query("SELECT crate_id FROM crate_tracks WHERE track_id = :trackId")
    fun getCrateIdsForTrack(trackId: Long): Flow<List<Long>>

    @Query("SELECT crate_id FROM crate_tracks WHERE track_id = :trackId")
    suspend fun getCrateIdsForTrackSync(trackId: Long): List<Long>

    @Query("SELECT * FROM crate_tracks")
    fun getAllCrateTracks(): Flow<List<CrateTrackCrossRef>>

    @Query("SELECT COUNT(*) FROM crate_tracks WHERE crate_id = :crateId")
    fun getTrackCountForCrate(crateId: Long): Flow<Int>
}
