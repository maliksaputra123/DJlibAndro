package com.djlibandro.data.db.entity

import androidx.compose.runtime.Immutable
import androidx.room.Embedded
import androidx.room.Relation

@Immutable
data class TrackWithLinks(
    @Embedded
    val track: TrackEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "track_id"
    )
    val links: List<LinkEntity> = emptyList()
)

fun isDownloadLinkActive(category: String?, status: String?): Boolean {
    return category == "download" && status != "dead"
}

fun TrackWithLinks.hasActiveDownloadLink(): Boolean {
    return links.any { isDownloadLinkActive(it.category, it.status) }
}

fun Collection<LinkEntity>.hasActiveDownloadLink(): Boolean {
    return any { isDownloadLinkActive(it.category, it.status) }
}
