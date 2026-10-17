package com.djlibandro.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "crate_tracks",
    primaryKeys = ["crate_id", "track_id"],
    foreignKeys = [
        ForeignKey(
            entity = CrateEntity::class,
            parentColumns = ["id"],
            childColumns = ["crate_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["track_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("crate_id"),
        Index("track_id")
    ]
)
data class CrateTrackCrossRef(
    @ColumnInfo(name = "crate_id")
    val crateId: Long,

    @ColumnInfo(name = "track_id")
    val trackId: Long,

    @ColumnInfo(name = "added_at")
    val addedAt: Long
)
