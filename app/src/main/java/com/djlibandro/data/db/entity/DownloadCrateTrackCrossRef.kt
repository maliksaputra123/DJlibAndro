package com.djlibandro.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "download_crate_tracks",
    primaryKeys = ["crate_id", "track_id"],
    foreignKeys = [
        ForeignKey(DownloadCrateEntity::class, ["id"], ["crate_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(TrackEntity::class, ["id"], ["track_id"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("track_id")]
)
data class DownloadCrateTrackCrossRef(
    @ColumnInfo(name = "crate_id") val crateId: Long,
    @ColumnInfo(name = "track_id") val trackId: Long,
    @ColumnInfo(name = "added_at") val addedAt: Long
)
