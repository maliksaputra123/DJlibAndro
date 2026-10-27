package com.djlibandro.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "download_crates", indices = [Index("uuid", unique = true)])
data class DownloadCrateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)
