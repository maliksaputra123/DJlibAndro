package com.djlibandro.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sources",
    indices = [
        Index(value = ["sc_id", "kind"], unique = true)
    ]
)
data class SourceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "sc_id")
    val scId: Long,

    val kind: String, // likes | reposts | tracks | playlist

    val title: String,

    val url: String,

    @ColumnInfo(defaultValue = "1")
    val active: Boolean = true,

    @ColumnInfo(name = "newest_seen_sc_track_id")
    val newestSeenScTrackId: Long? = null,

    @ColumnInfo(name = "last_scan_at")
    val lastScanAt: Long? = null,

    @ColumnInfo(name = "resume_cursor")
    val resumeCursor: String? = null,

    @ColumnInfo(name = "pending_newest_sc_track_id")
    val pendingNewestScTrackId: Long? = null
)
