package com.djlibandro.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.djlibandro.data.db.entity.LinkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LinkDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLink(link: LinkEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLinks(links: List<LinkEntity>): List<Long>

    @Update
    suspend fun updateLink(link: LinkEntity)

    @Delete
    suspend fun deleteLink(link: LinkEntity)

    @Query("SELECT * FROM links WHERE track_id = :trackId ORDER BY id ASC")
    fun getLinksForTrack(trackId: Long): Flow<List<LinkEntity>>

    @Query("SELECT * FROM links WHERE track_id = :trackId AND category = 'download' ORDER BY id ASC")
    fun getDownloadLinksForTrack(trackId: Long): Flow<List<LinkEntity>>

    @Query("SELECT * FROM links WHERE track_id = :trackId AND category = 'social' ORDER BY id ASC")
    fun getSocialLinksForTrack(trackId: Long): Flow<List<LinkEntity>>

    @Query("""
        UPDATE links 
        SET status = :status, http_code = :httpCode, final_url = :finalUrl, checked_at = :checkedAt
        WHERE id = :id
    """)
    suspend fun updateLinkStatus(
        id: Long,
        status: String,
        httpCode: Int?,
        finalUrl: String?,
        checkedAt: Long
    )

    @Query("SELECT * FROM links WHERE category = 'download' AND status = 'unchecked' LIMIT :limit")
    suspend fun getUncheckedDownloadLinks(limit: Int): List<LinkEntity>
}
