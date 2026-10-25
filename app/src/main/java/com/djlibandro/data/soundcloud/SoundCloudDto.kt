package com.djlibandro.data.soundcloud

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json

val soundCloudJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
}

object SafeResolveTrackListSerializer : KSerializer<List<SoundCloudTrackDto>> {
    override val descriptor: SerialDescriptor = ListSerializer(SoundCloudPlaylistTrackDto.serializer()).descriptor

    override fun serialize(encoder: Encoder, value: List<SoundCloudTrackDto>) {
        ListSerializer(SoundCloudTrackDto.serializer()).serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): List<SoundCloudTrackDto> {
        val list = decoder.decodeSerializableValue(ListSerializer(SoundCloudPlaylistTrackDto.serializer()))
        return list.mapNotNull { it.toTrackDto() }
    }
}

@Serializable
data class SoundCloudUserDto(
    val id: Long = 0,
    val username: String = "",
    val permalink_url: String? = null,
    val avatar_url: String? = null
)

@Serializable
data class SoundCloudFormatDto(
    val protocol: String? = null,
    val mime_type: String? = null
)

@Serializable
data class SoundCloudTranscodingDto(
    val url: String,
    val preset: String? = null,
    val duration: Long? = null,
    val snipped: Boolean? = false,
    val format: SoundCloudFormatDto? = null
)

@Serializable
data class SoundCloudMediaDto(
    val transcodings: List<SoundCloudTranscodingDto> = emptyList()
)

@Serializable
data class SoundCloudTrackDto(
    val id: Long,
    val title: String,
    val user: SoundCloudUserDto? = null,
    val artwork_url: String? = null,
    val permalink_url: String? = null,
    val duration: Long = 0L,
    val downloadable: Boolean? = false,
    val download_url: String? = null,
    val purchase_url: String? = null,
    val description: String? = null,
    val media: SoundCloudMediaDto? = null,
    val track_authorization: String? = null,
    val policy: String? = null,
    val full_duration: Long? = null
)

@Serializable
data class SoundCloudCollectionItemDto(
    val track: SoundCloudTrackDto? = null,
    val id: Long? = null,
    val title: String? = null,
    val user: SoundCloudUserDto? = null,
    val artwork_url: String? = null,
    val permalink_url: String? = null,
    val duration: Long? = null,
    val downloadable: Boolean? = null,
    val download_url: String? = null,
    val purchase_url: String? = null,
    val description: String? = null,
    val media: SoundCloudMediaDto? = null,
    val track_authorization: String? = null,
    val policy: String? = null,
    val full_duration: Long? = null,
    val created_at: String? = null
) {
    fun toTrack(): SoundCloudTrackDto? {
        if (track != null) {
            return if (track.track_authorization == null && track_authorization != null) {
                track.copy(track_authorization = track_authorization)
            } else {
                track
            }
        }
        if (id != null && title != null) {
            return SoundCloudTrackDto(
                id = id,
                title = title,
                user = user,
                artwork_url = artwork_url,
                permalink_url = permalink_url,
                duration = duration ?: 0L,
                downloadable = downloadable,
                download_url = download_url,
                purchase_url = purchase_url,
                description = description,
                media = media,
                track_authorization = track_authorization,
                policy = policy,
                full_duration = full_duration
            )
        }
        return null
    }
}

@Serializable
data class SoundCloudCollectionDto(
    val collection: List<SoundCloudCollectionItemDto> = emptyList(),
    val next_href: String? = null
)

@Serializable
data class SoundCloudPlaylistTrackDto(
    val id: Long,
    val title: String? = null,
    val user: SoundCloudUserDto? = null,
    val artwork_url: String? = null,
    val permalink_url: String? = null,
    val duration: Long = 0L,
    val downloadable: Boolean? = false,
    val download_url: String? = null,
    val purchase_url: String? = null,
    val description: String? = null,
    val media: SoundCloudMediaDto? = null,
    val track_authorization: String? = null,
    val policy: String? = null,
    val full_duration: Long? = null
) {
    fun toTrackDto(): SoundCloudTrackDto? {
        val t = title ?: return null
        return SoundCloudTrackDto(
            id = id,
            title = t,
            user = user,
            artwork_url = artwork_url,
            permalink_url = permalink_url,
            duration = duration,
            downloadable = downloadable,
            download_url = download_url,
            purchase_url = purchase_url,
            description = description,
            media = media,
            track_authorization = track_authorization,
            policy = policy,
            full_duration = full_duration
        )
    }
}

@Serializable
data class SoundCloudPlaylistDto(
    val id: Long,
    val title: String,
    val permalink_url: String? = null,
    val tracks: List<SoundCloudPlaylistTrackDto> = emptyList()
)

@Serializable
data class SoundCloudResolveDto(
    val kind: String, // user | playlist | track
    val id: Long,
    val username: String? = null,
    val title: String? = null,
    val permalink_url: String? = null,
    val avatar_url: String? = null,
    val artwork_url: String? = null,
    @Serializable(with = SafeResolveTrackListSerializer::class)
    val tracks: List<SoundCloudTrackDto>? = null,
    val media: SoundCloudMediaDto? = null,
    val track_authorization: String? = null,
    val policy: String? = null,
    val full_duration: Long? = null,
    val duration: Long? = null
)

@Serializable
data class SoundCloudStreamResponseDto(
    val url: String
)
