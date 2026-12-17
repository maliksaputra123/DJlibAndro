package com.djlibandro.data.local

import android.content.ContentResolver
import android.net.Uri
import android.os.Environment
import com.djlibandro.data.db.dao.LocalTrackDao
import com.djlibandro.data.db.entity.LocalTrackEntity
import com.djlibandro.libcore.AudioPayloadHash
import com.djlibandro.libcore.EventStore
import com.djlibandro.libcore.FilenameFormatter
import com.djlibandro.libcore.UnsupportedAudioFormatError
import com.djlibandro.mytag.TrackTags
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.util.UUID

data class LocalScanSummary(
    val scannedCount: Int,
    val addedCount: Int,
    val missingCount: Int,
    val skippedUnsupported: Int
)

sealed interface AddLocalTrackResult {
    data class Added(val track: LocalTrackEntity) : AddLocalTrackResult
    data class Duplicate(val existingPath: String) : AddLocalTrackResult
    data class Error(val message: String) : AddLocalTrackResult
}

data class SaveLocalMyTagResult(
    val writeResult: TagWriteResult,
    val eventsWritten: Int
)

class LocalLibraryRepository(
    private val localTrackDao: LocalTrackDao,
    private val tagWriter: AudioTagWriter = TagLibAudioTagWriter(),
    private val libraryRootProvider: () -> File = { defaultLibraryRoot() },
    private val deviceIdProvider: () -> String = { DEFAULT_DEVICE_ID }
) {
    fun observeAvailableTracks(): Flow<List<LocalTrackEntity>> = localTrackDao.observeAvailableTracks()

    fun observeCount(): Flow<Int> = localTrackDao.observeCount()

    fun currentLibraryRoot(): File = libraryRootProvider()

    suspend fun scanLibrary(): LocalScanSummary = withContext(Dispatchers.IO) {
        val root = libraryRootProvider()
        if (!root.exists() || !root.isDirectory) {
            return@withContext LocalScanSummary(0, 0, 0, 0)
        }

        val eventStore = EventStore(root, deviceIdProvider())
        val mergedEvents = EventStore.reconcileMerge(eventStore.readAllEvents())

        val seenHashes = mutableSetOf<String>()
        var scanned = 0
        var added = 0
        var skipped = 0
        val now = System.currentTimeMillis()

        val audioFiles = collectAudioFiles(root)
        for (file in audioFiles) {
            val hash = try {
                AudioPayloadHash.compute(file)
            } catch (_: UnsupportedAudioFormatError) {
                skipped++
                continue
            } catch (_: Exception) {
                skipped++
                continue
            }

            scanned++
            seenHashes.add(hash)
            val relPath = relativeUnixPath(root, file)
            val existing = localTrackDao.getByAudioHash(hash)
            val tagsFromFile = tagWriter.readBasicTags(file)

            if (existing == null) {
                val trackUuid = UUID.randomUUID().toString()
                val evTags = mergedEvents.tags[trackUuid].orEmpty()
                localTrackDao.insert(
                    LocalTrackEntity(
                        trackUuid = trackUuid,
                        audioHash = hash,
                        relativePath = relPath,
                        absolutePath = file.absolutePath,
                        title = tagsFromFile.title,
                        artist = tagsFromFile.artist,
                        durationMs = tagsFromFile.durationMs,
                        sourceType = "phone",
                        tagGenre = evTags["GENRE"] ?: tagsFromFile.genre,
                        tagEnergy = evTags["ENERGY"],
                        tagVocal = evTags["VOCAL"],
                        tagStatus = evTags["STATUS"] ?: "Untested",
                        missing = false,
                        addedAt = now,
                        updatedAt = now
                    )
                )
                added++
            } else {
                val evTags = mergedEvents.tags[existing.trackUuid].orEmpty()
                val updated = existing.copy(
                    relativePath = relPath,
                    absolutePath = file.absolutePath,
                    title = if (existing.title.isBlank()) tagsFromFile.title else existing.title,
                    artist = if (existing.artist.isBlank()) tagsFromFile.artist else existing.artist,
                    durationMs = if (existing.durationMs <= 0L) tagsFromFile.durationMs else existing.durationMs,
                    tagGenre = evTags["GENRE"] ?: existing.tagGenre ?: tagsFromFile.genre,
                    tagEnergy = evTags["ENERGY"] ?: existing.tagEnergy,
                    tagVocal = evTags["VOCAL"] ?: existing.tagVocal,
                    tagStatus = evTags["STATUS"] ?: existing.tagStatus,
                    missing = false,
                    updatedAt = now
                )
                localTrackDao.update(updated)
            }
        }

        // AMD-008: mark absent files locally as missing without deleting or emitting events
        var missingCount = 0
        for (row in localTrackDao.getAllTracks()) {
            if (row.audioHash !in seenHashes && !row.missing) {
                localTrackDao.setMissing(row.id, missing = true, updatedAt = now)
                missingCount++
            }
        }

        LocalScanSummary(
            scannedCount = scanned,
            addedCount = added,
            missingCount = missingCount,
            skippedUnsupported = skipped
        )
    }

    suspend fun updateMyTags(
        track: LocalTrackEntity,
        newTags: TrackTags
    ): SaveLocalMyTagResult = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        localTrackDao.updateMyTags(
            id = track.id,
            genre = newTags.genre,
            energy = newTags.energy,
            vocal = newTags.vocal,
            status = newTags.status,
            updatedAt = now
        )

        val root = libraryRootProvider()
        val eventStore = EventStore(root, deviceIdProvider())
        var eventsWritten = 0

        fun emitTagIfChanged(field: String, oldVal: String?, newVal: String?) {
            if (!newVal.isNullOrBlank() && newVal != oldVal) {
                eventStore.append(
                    type = "track.tagged",
                    payload = buildJsonObject {
                        put("id", track.trackUuid)
                        put("field", field)
                        put("value", newVal)
                    }
                )
                eventsWritten++
            }
        }

        emitTagIfChanged("GENRE", track.tagGenre, newTags.genre)
        emitTagIfChanged("ENERGY", track.tagEnergy, newTags.energy)
        emitTagIfChanged("VOCAL", track.tagVocal, newTags.vocal)
        emitTagIfChanged("STATUS", track.tagStatus, newTags.status)

        // Pre-V0 rule: ONLY GENRE is written to audio file; ENERGY/VOCAL/STATUS stay event-only.
        val writeResult = if (!newTags.genre.isNullOrBlank()) {
            tagWriter.writeGenre(File(track.absolutePath), newTags.genre)
        } else {
            TagWriteResult.FallbackEventOnly("No genre to write")
        }

        SaveLocalMyTagResult(writeResult = writeResult, eventsWritten = eventsWritten)
    }

    suspend fun addTrackFromUri(
        contentResolver: ContentResolver,
        uri: Uri,
        originalFileName: String,
        artistInput: String,
        titleInput: String,
        mixInput: String,
        sourceType: String = "browser"
    ): AddLocalTrackResult = withContext(Dispatchers.IO) {
        val ext = originalFileName.substringAfterLast('.', "").lowercase()
        if (ext !in AudioPayloadHash.SUPPORTED_EXTENSIONS) {
            return@withContext AddLocalTrackResult.Error(
                "Unsupported format '.$ext'. Supported: MP3, WAV, FLAC, AIFF, M4A."
            )
        }

        val root = libraryRootProvider()
        val placeDir = File(File(root, "FILE LAGU"), "_BARU")
        if (!placeDir.exists() && !placeDir.mkdirs()) {
            return@withContext AddLocalTrackResult.Error("Cannot create folder FILE LAGU/_BARU")
        }

        val tmpFile = File(placeDir, ".import_${System.nanoTime()}.$ext")
        try {
            val input = contentResolver.openInputStream(uri)
                ?: return@withContext AddLocalTrackResult.Error("Cannot open selected audio file")
            input.use { src ->
                tmpFile.outputStream().use { dst -> src.copyTo(dst) }
            }

            val hash = try {
                AudioPayloadHash.compute(tmpFile)
            } catch (e: UnsupportedAudioFormatError) {
                tmpFile.delete()
                return@withContext AddLocalTrackResult.Error(e.message ?: "Unsupported audio file")
            }

            val existing = localTrackDao.getByAudioHash(hash)
            if (existing != null) {
                tmpFile.delete()
                return@withContext AddLocalTrackResult.Duplicate(existing.relativePath)
            }

            val fileTags = tagWriter.readBasicTags(tmpFile)
            val resolvedArtist = artistInput.trim().ifEmpty { fileTags.artist }
            val resolvedTitle = titleInput.trim().ifEmpty { fileTags.title }

            val existingNames = placeDir.listFiles()?.map { it.name }.orEmpty()
            val finalName = FilenameFormatter.formatFilenameS4(
                artist = resolvedArtist,
                title = resolvedTitle,
                mix = mixInput.trim(),
                ext = ".$ext",
                audioHash = hash,
                existingNames = existingNames
            )
            val finalFile = File(placeDir, finalName)
            if (!tmpFile.renameTo(finalFile)) {
                tmpFile.copyTo(finalFile, overwrite = false)
                tmpFile.delete()
            }

            val relPath = relativeUnixPath(root, finalFile)
            val trackUuid = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            val entity = LocalTrackEntity(
                trackUuid = trackUuid,
                audioHash = hash,
                relativePath = relPath,
                absolutePath = finalFile.absolutePath,
                contentUri = uri.toString(),
                title = resolvedTitle,
                artist = resolvedArtist,
                durationMs = fileTags.durationMs,
                sourceType = sourceType,
                tagGenre = fileTags.genre,
                tagStatus = "Untested",
                missing = false,
                addedAt = now,
                updatedAt = now
            )
            val rowId = localTrackDao.insert(entity)

            val eventStore = EventStore(root, deviceIdProvider())
            eventStore.append(
                type = "track.added",
                payload = buildJsonObject {
                    put("id", trackUuid)
                    put("path", relPath)
                    put("audio_hash", hash)
                    put("source", buildJsonObject { put("type", sourceType) })
                    put(
                        "tags",
                        buildJsonObject {
                            put("artist", resolvedArtist)
                            put("title", resolvedTitle)
                            if (!fileTags.genre.isNullOrBlank()) {
                                put("GENRE", fileTags.genre)
                            }
                        }
                    )
                }
            )

            AddLocalTrackResult.Added(entity.copy(id = rowId))
        } catch (e: Exception) {
            tmpFile.delete()
            AddLocalTrackResult.Error(e.message ?: "Failed to add audio file")
        }
    }

    suspend fun addSoundCloudLink(url: String): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid SoundCloud URL"))
        }
        runCatching {
            val eventStore = EventStore(libraryRootProvider(), deviceIdProvider())
            eventStore.append(
                type = "source.linked",
                payload = buildJsonObject {
                    put("soundcloud_url", cleanUrl)
                    put("link_status", "unchecked")
                }
            )
            Unit
        }
    }

    companion object {
        const val DEFAULT_DEVICE_ID = "poco_x8_pro"

        private val EXCLUDED_TOP_DIRS = setOf(
            "_hub", "_karantina", "_masuk", "_stems", "_tools", ".djlib",
            "virtualdj", "sampler", "recording", "artwork",
            "file backup library", "test bajakan terbaik"
        )

        fun defaultLibraryRoot(): File =
            File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "DJLIB")

        internal fun collectAudioFiles(root: File): List<File> {
            val result = mutableListOf<File>()
            fun walk(dir: File, isRoot: Boolean) {
                val children = dir.listFiles() ?: return
                for (child in children.sortedBy { it.name.lowercase() }) {
                    if (child.isDirectory) {
                        val lower = child.name.lowercase()
                        if (isRoot && lower in EXCLUDED_TOP_DIRS) continue
                        if (lower.startsWith(".")) continue
                        walk(child, isRoot = false)
                    } else if (child.isFile) {
                        val lowerName = child.name.lowercase()
                        // AMD-012: never catalog .serato-stems or .vdjstems
                        if (lowerName.endsWith(".serato-stems") || lowerName.endsWith(".vdjstems")) continue
                        if (child.extension.lowercase() in AudioPayloadHash.SUPPORTED_EXTENSIONS) {
                            result.add(child)
                        }
                    }
                }
            }
            walk(root, isRoot = true)
            return result
        }

        internal fun relativeUnixPath(root: File, file: File): String =
            file.relativeTo(root).path.replace('\\', '/')
    }
}
