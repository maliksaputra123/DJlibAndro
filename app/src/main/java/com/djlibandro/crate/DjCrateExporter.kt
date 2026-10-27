package com.djlibandro.crate

import com.djlibandro.data.db.entity.DownloadCrateEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Serializable
data class DjCrateFile(
    val format: String = "djcrate",
    val schemaVersion: Int = 1,
    val crate: DjCrateMetadata,
    val app: DjCrateAppInfo,
    val tracks: List<DjCrateTrack>
)

@Serializable
data class DjCrateMetadata(
    val id: String,
    val name: String,
    val createdAt: String,
    val exportedAt: String
)

@Serializable
data class DjCrateAppInfo(
    val name: String = "djlibandro",
    val versionName: String
)

@Serializable
data class DjCrateTrack(
    val scTrackId: Long,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val permalinkUrl: String,
    val link: DjCrateTrackLink?,
    val tags: DjCrateTrackTags
)

@Serializable
data class DjCrateTrackLink(
    val url: String,
    val kind: String,
    val host: String,
    val status: String
)

@Serializable
data class DjCrateTrackTags(
    val genre: String?,
    val energy: String?,
    val vocal: String?,
    val status: String
)

@OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
object DjCrateExporter {

    private val json = Json {
        prettyPrint = true
        prettyPrintIndent = "  "
        encodeDefaults = true
    }

    private val fileDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm").withZone(ZoneOffset.UTC)

    fun exportToJson(
        crate: DownloadCrateEntity,
        tracks: List<TrackWithLinks>,
        appVersionName: String,
        exportedAtEpochMilli: Long = System.currentTimeMillis()
    ): String {
        val createdAtIso = Instant.ofEpochMilli(crate.createdAt).toString()
        val exportedAtIso = Instant.ofEpochMilli(exportedAtEpochMilli).toString()

        val djCrateTracks = tracks.map { trackWithLinks ->
            val t = trackWithLinks.track
            val firstDownloadLink = trackWithLinks.links.firstOrNull { it.category == "download" }
            val linkObj = firstDownloadLink?.let { dl ->
                DjCrateTrackLink(
                    url = dl.url,
                    kind = dl.kind,
                    host = dl.host,
                    status = dl.status
                )
            }
            val tagsObj = DjCrateTrackTags(
                genre = t.tagGenre?.takeIf { it.isNotBlank() },
                energy = t.tagEnergy?.takeIf { it.isNotBlank() },
                vocal = t.tagVocal?.takeIf { it.isNotBlank() },
                status = if (t.tagStatus.isBlank()) "Untested" else t.tagStatus
            )
            DjCrateTrack(
                scTrackId = t.scTrackId,
                title = t.title,
                artist = t.artist,
                artworkUrl = t.artworkUrl,
                permalinkUrl = t.permalinkUrl,
                link = linkObj,
                tags = tagsObj
            )
        }

        val djCrateFile = DjCrateFile(
            format = "djcrate",
            schemaVersion = 1,
            crate = DjCrateMetadata(
                id = crate.uuid,
                name = crate.name,
                createdAt = createdAtIso,
                exportedAt = exportedAtIso
            ),
            app = DjCrateAppInfo(
                name = "djlibandro",
                versionName = appVersionName
            ),
            tracks = djCrateTracks
        )

        return json.encodeToString(djCrateFile)
    }

    fun generateFileName(
        crateName: String,
        exportedAtEpochMilli: Long = System.currentTimeMillis()
    ): String {
        val dateStr = fileDateFormatter.format(Instant.ofEpochMilli(exportedAtEpochMilli))
        val suffix = "_$dateStr.djcrate"
        val maxBaseNameLength = 80 - suffix.length

        // Sanitize reserved characters: \ / : * ? " < > | and control characters (0x00-0x1F) -> _
        val sanitized = crateName.replace(Regex("""[\\/:*?"<>|\x00-\x1F]"""), "_")

        var baseName = if (sanitized.length > maxBaseNameLength) {
            sanitized.take(maxBaseNameLength)
        } else {
            sanitized
        }

        // Avoid splitting surrogate pairs at boundary
        if (baseName.isNotEmpty() && baseName.last().isHighSurrogate()) {
            baseName = baseName.dropLast(1)
        }

        if (baseName.isBlank()) {
            baseName = "Crate"
        }

        return baseName + suffix
    }
}
