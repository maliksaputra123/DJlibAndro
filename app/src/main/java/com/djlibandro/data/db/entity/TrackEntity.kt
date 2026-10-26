package com.djlibandro.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tracks",
    indices = [
        Index(value = ["sc_track_id"], unique = true),
        Index(
            value = ["state", "state_changed_at"],
            orders = [Index.Order.ASC, Index.Order.DESC],
            name = "idx_tracks_state"
        )
    ]
)
data class TrackEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "sc_track_id")
    val scTrackId: Long,

    val title: String,

    val artist: String,

    @ColumnInfo(name = "artwork_url")
    val artworkUrl: String? = null,

    @ColumnInfo(name = "permalink_url")
    val permalinkUrl: String,

    @ColumnInfo(name = "duration_ms")
    val durationMs: Long,

    @ColumnInfo(defaultValue = "'inbox'")
    val state: String = "inbox", // inbox | queue | library

    @ColumnInfo(name = "added_at")
    val addedAt: Long,

    @ColumnInfo(name = "state_changed_at")
    val stateChangedAt: Long,

    val bpm: Float? = null,

    @ColumnInfo(name = "bpm_manual", defaultValue = "0")
    val bpmManual: Boolean = false,

    @ColumnInfo(name = "key_camelot")
    val keyCamelot: String? = null,

    @ColumnInfo(name = "key_musical")
    val keyMusical: String? = null,

    @ColumnInfo(name = "key_manual", defaultValue = "0")
    val keyManual: Boolean = false,

    @ColumnInfo(name = "analysis_status", defaultValue = "'pending'")
    val analysisStatus: String = "pending", // pending | analyzing | done | unavailable

    @ColumnInfo(name = "liked_at")
    val likedAt: Long? = null,

    @ColumnInfo(name = "analysis_note")
    val analysisNote: String? = null,

    @ColumnInfo(name = "tag_genre")
    val tagGenre: String? = null,

    @ColumnInfo(name = "tag_energy")
    val tagEnergy: String? = null,

    @ColumnInfo(name = "tag_vocal")
    val tagVocal: String? = null,

    @ColumnInfo(name = "tag_status", defaultValue = "'Untested'")
    val tagStatus: String = "Untested"
)
