package com.djlibandro.data.db.entity

import androidx.room.Embedded
import androidx.room.Relation

data class TrackWithLinks(
    @Embedded
    val track: TrackEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "track_id"
    )
    val links: List<LinkEntity> = emptyList()
)
