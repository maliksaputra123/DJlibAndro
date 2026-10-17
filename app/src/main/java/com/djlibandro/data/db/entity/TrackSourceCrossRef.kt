package com.djlibandro.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "track_sources",
    primaryKeys = ["track_id", "source_id"],
    foreignKeys = [
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["track_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["source_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("track_id"),
        Index("source_id"),
        Index("acted_at")
    ]
)
data class TrackSourceCrossRef(
    @ColumnInfo(name = "track_id")
    val trackId: Long,

    @ColumnInfo(name = "source_id")
    val sourceId: Long,

    @ColumnInfo(name = "acted_at")
    val actedAt: Long? = null
)
