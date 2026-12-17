package com.djlibandro.data.local

import android.os.ParcelFileDescriptor
import com.djlibandro.libcore.AudioPayloadHash
import com.djlibandro.libcore.WavListInfoMerger
import com.kyant.taglib.TagLib
import java.io.File

sealed interface TagWriteResult {
    data object Written : TagWriteResult
    data class FallbackEventOnly(val reason: String) : TagWriteResult
}

data class BasicAudioTags(
    val title: String,
    val artist: String,
    val genre: String?,
    val durationMs: Long
)

interface AudioTagWriter {
    /**
     * Writes ONLY GENRE to the audio file (pre-V0 rule; ENERGY/VOCAL/STATUS stay event-only).
     * On WAV files, writes to BOTH ID3 and LIST/INFO (IGNR) while keeping other subchunks intact (AMD-014).
     */
    fun writeGenre(file: File, genre: String): TagWriteResult

    fun readBasicTags(file: File): BasicAudioTags
}

/**
 * Pure policy helper: builds the merged property map changing ONLY GENRE (AMD-013 + pre-V0 rule).
 */
internal fun mergeOnlyGenrePropertyMap(
    existing: Map<String, Array<String>>,
    genre: String
): HashMap<String, Array<String>> {
    val map = HashMap<String, Array<String>>(existing.size + 1)
    for ((k, v) in existing) {
        map[k] = v.copyOf()
    }
    map["GENRE"] = arrayOf(genre)
    return map
}

class TagLibAudioTagWriter : AudioTagWriter {

    override fun writeGenre(file: File, genre: String): TagWriteResult {
        val trimmed = genre.trim()
        if (trimmed.isEmpty()) {
            return TagWriteResult.FallbackEventOnly("Genre is empty")
        }
        val ext = file.extension.lowercase()
        if (ext !in AudioPayloadHash.SUPPORTED_EXTENSIONS) {
            return TagWriteResult.FallbackEventOnly("Unsupported format: .$ext")
        }
        if (!file.isFile || !file.canRead() || !file.canWrite()) {
            return TagWriteResult.FallbackEventOnly("File is not writable on device")
        }

        return try {
            val isWav = ext == "wav"
            val origWavLists = if (isWav) WavListInfoMerger.extractRiffListChunks(file) else emptyList()

            val existing = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                TagLib.getMetadata(pfd.detachFd(), readPictures = false)
            } ?: return TagWriteResult.FallbackEventOnly("Invalid or unsupported audio container")

            val mergedMap = mergeOnlyGenrePropertyMap(existing.propertyMap, trimmed)
            val saved = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE).use { pfd ->
                TagLib.savePropertyMap(pfd.detachFd(), mergedMap)
            }
            if (!saved) {
                return TagWriteResult.FallbackEventOnly("TagLib could not save file tags")
            }
            if (isWav) {
                WavListInfoMerger.applyMergedListInfo(file, origWavLists, trimmed)
            }
            TagWriteResult.Written
        } catch (t: Throwable) {
            TagWriteResult.FallbackEventOnly(t.message ?: t.javaClass.simpleName)
        }
    }

    override fun readBasicTags(file: File): BasicAudioTags {
        val fallback = parseFilenameFallback(file.nameWithoutExtension)
        if (!file.isFile || !file.canRead()) return fallback
        return try {
            val meta = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                TagLib.getMetadata(pfd.detachFd(), readPictures = false)
            }
            val props = meta?.propertyMap ?: return fallback
            val title = props["TITLE"]?.firstOrNull()?.trim().orEmpty().ifEmpty { fallback.title }
            val artist = props["ARTIST"]?.firstOrNull()?.trim().orEmpty().ifEmpty { fallback.artist }
            val genre = props["GENRE"]?.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() }
            val audioProps = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                TagLib.getAudioProperties(pfd.detachFd())
            }
            val durationMs = (audioProps?.length ?: 0).toLong() * 1000L
            BasicAudioTags(title = title, artist = artist, genre = genre, durationMs = durationMs)
        } catch (_: Throwable) {
            fallback
        }
    }

    companion object {
        fun parseFilenameFallback(stem: String): BasicAudioTags {
            val parts = stem.split(" - ", limit = 2)
            return if (parts.size == 2) {
                BasicAudioTags(
                    artist = parts[0].trim().ifEmpty { "Unknown Artist" },
                    title = parts[1].trim().ifEmpty { stem },
                    genre = null,
                    durationMs = 0L
                )
            } else {
                BasicAudioTags(
                    artist = "Unknown Artist",
                    title = stem.trim().ifEmpty { "Untitled" },
                    genre = null,
                    durationMs = 0L
                )
            }
        }
    }
}
