package com.djlibandro.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "links",
    foreignKeys = [
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["track_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["track_id", "url"], unique = true),
        Index("track_id")
    ]
)
data class LinkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "track_id")
    val trackId: Long,

    val url: String,

    val kind: String, // download_button | buy_link | description

    @ColumnInfo(defaultValue = "'download'")
    val category: String = "download", // download | social

    val host: String,

    @ColumnInfo(defaultValue = "'unchecked'")
    val status: String = "unchecked", // unchecked | alive | dead | blocked | error

    @ColumnInfo(name = "http_code")
    val httpCode: Int? = null,

    @ColumnInfo(name = "final_url")
    val finalUrl: String? = null,

    @ColumnInfo(name = "checked_at")
    val checkedAt: Long? = null
)
