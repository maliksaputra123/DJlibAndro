package com.djlibandro.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.djlibandro.data.db.entity.LocalTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalTrackDao {
    @Query("SELECT * FROM local_tracks WHERE missing = 0 ORDER BY updated_at DESC, title ASC")
    fun observeAvailableTracks(): Flow<List<LocalTrackEntity>>

    @Query("SELECT * FROM local_tracks ORDER BY updated_at DESC, title ASC")
    suspend fun getAllTracks(): List<LocalTrackEntity>

    @Query("SELECT * FROM local_tracks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): LocalTrackEntity?

    @Query("SELECT * FROM local_tracks WHERE audio_hash = :audioHash LIMIT 1")
    suspend fun getByAudioHash(audioHash: String): LocalTrackEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(track: LocalTrackEntity): Long

    @Update
    suspend fun update(track: LocalTrackEntity)

    @Query(
        """
        UPDATE local_tracks
        SET tag_genre = :genre,
            tag_energy = :energy,
            tag_vocal = :vocal,
            tag_status = :status,
            updated_at = :updatedAt
        WHERE id = :id
        """
    )
    suspend fun updateMyTags(
        id: Long,
        genre: String?,
        energy: String?,
        vocal: String?,
        status: String,
        updatedAt: Long
    )

    @Query("UPDATE local_tracks SET missing = :missing, updated_at = :updatedAt WHERE id = :id")
    suspend fun setMissing(id: Long, missing: Boolean, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM local_tracks WHERE missing = 0")
    fun observeCount(): Flow<Int>
}
