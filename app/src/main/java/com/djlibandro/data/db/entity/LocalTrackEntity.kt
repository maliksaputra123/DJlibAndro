package com.djlibandro.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "local_tracks",
    indices = [
        Index(value = ["audio_hash"], unique = true, name = "index_local_tracks_audio_hash"),
        Index(value = ["relative_path"], name = "index_local_tracks_relative_path")
    ]
)
data class LocalTrackEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "track_uuid")
    val trackUuid: String,

    @ColumnInfo(name = "audio_hash")
    val audioHash: String,

    @ColumnInfo(name = "relative_path")
    val relativePath: String,

    @ColumnInfo(name = "absolute_path")
    val absolutePath: String,

    @ColumnInfo(name = "content_uri")
    val contentUri: String? = null,

    val title: String,

    val artist: String,

    @ColumnInfo(name = "duration_ms", defaultValue = "0")
    val durationMs: Long = 0L,

    @ColumnInfo(name = "source_type", defaultValue = "'phone'")
    val sourceType: String = "phone",

    @ColumnInfo(name = "source_url")
    val sourceUrl: String? = null,

    @ColumnInfo(name = "tag_genre")
    val tagGenre: String? = null,

    @ColumnInfo(name = "tag_energy")
    val tagEnergy: String? = null,

    @ColumnInfo(name = "tag_vocal")
    val tagVocal: String? = null,

    @ColumnInfo(name = "tag_status", defaultValue = "'Untested'")
    val tagStatus: String = "Untested",

    @ColumnInfo(name = "missing", defaultValue = "0")
    val missing: Boolean = false,

    @ColumnInfo(name = "added_at")
    val addedAt: Long,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
) {
    /** Adapts to TrackEntity for reusing existing Media3 AudioPreviewPlayer & MyTagSheet. */
    fun toPlaybackTrackEntity(): TrackEntity = TrackEntity(
        id = -id.coerceAtLeast(1L),
        scTrackId = -id.coerceAtLeast(1L),
        title = title,
        artist = artist,
        artworkUrl = null,
        permalinkUrl = sourceUrl.orEmpty(),
        durationMs = durationMs,
        state = "library",
        addedAt = addedAt,
        stateChangedAt = updatedAt,
        tagGenre = tagGenre,
        tagEnergy = tagEnergy,
        tagVocal = tagVocal,
        tagStatus = tagStatus
    )
}
