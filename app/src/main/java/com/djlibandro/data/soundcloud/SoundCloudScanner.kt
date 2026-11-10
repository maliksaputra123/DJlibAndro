package com.djlibandro.data.soundcloud

import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.links.LinkExtractor
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.repo.DjRepository
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class ScanProgress(
    val isScanning: Boolean = false,
    val currentSourceTitle: String? = null,
    val totalFound: Int = 0,
    val error: String? = null,
    val wasCancelled: Boolean = false
)

class SoundCloudScanner(
    private val repository: DjRepository,
    private val soundCloudClient: SoundCloudClient,
    private val linkExtractor: LinkExtractor,
    private val linkValidator: LinkValidator? = null,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {

    private val _scanProgress = MutableStateFlow(ScanProgress())
    val scanProgress: StateFlow<ScanProgress> = _scanProgress.asStateFlow()

    private val scanMutex = Mutex()
    private var activeScanJob: Job? = null
    private val oneSourceJobs = java.util.Collections.synchronizedSet(mutableSetOf<Job>())

    /**
     * Triggers scan for all active sources sequentially.
     */
    fun scanAllActiveSources(): Job {
        activeScanJob?.takeIf { it.isActive }?.let { return it }
        val job = scope.launch { scanMutex.withLock { runAllSources() } }
        activeScanJob = job
        return job
    }

    /**
     * Scans a single source (e.g. newly added).
     */
    fun scanOneSource(source: SourceEntity): Job {
        val job = scope.launch { scanMutex.withLock { runSingleSource(source) } }
        oneSourceJobs += job
        job.invokeOnCompletion { oneSourceJobs -= job }
        return job
    }

    fun clearScanError() {
        _scanProgress.value = _scanProgress.value.copy(error = null)
    }

    suspend fun cancelAllScansAndJoin() {
        activeScanJob?.cancel()
        val jobsToCancel: List<Job>
        synchronized(oneSourceJobs) {
            jobsToCancel = oneSourceJobs.toList()
        }
        jobsToCancel.forEach { it.cancel() }
        activeScanJob?.join()
        jobsToCancel.forEach { it.join() }
        clearScanError()
    }

    private suspend fun runSingleSource(source: SourceEntity) {
        _scanProgress.value = _scanProgress.value.copy(
            isScanning = true,
            currentSourceTitle = source.title
        )
        try {
            val count = scanSource(source)
            _scanProgress.value = _scanProgress.value.copy(
                totalFound = _scanProgress.value.totalFound + count
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            _scanProgress.value = _scanProgress.value.copy(
                error = SoundCloudUrlHelper.toFriendlyErrorMessage(e)
            )
        } finally {
            val hasOtherJobs = synchronized(oneSourceJobs) {
                oneSourceJobs.any { it.isActive && it != kotlin.coroutines.coroutineContext[Job] }
            }
            if (!hasOtherJobs && activeScanJob?.isActive != true) {
                _scanProgress.value = _scanProgress.value.copy(isScanning = false)
            }
        }
    }

    private suspend fun runAllSources() {
        _scanProgress.value = ScanProgress(isScanning = true, totalFound = 0)
        try {
            // One-time marker reset for Fix 3 (rescan sources to restore deleted inbox tracks)
            repository.checkAndPerformFix3RescanReset()

            // One-time backfill of liked_at and acted_at for existing tracks
            try {
                backfillLikesTimestampsIfNeeded()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w("SoundCloudScanner", "Backfill likes failed: ${e.message}", e)
            }

            try {
                backfillActedAtIfNeeded()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w("SoundCloudScanner", "Backfill acted_at failed: ${e.message}", e)
            }

            val activeSources = repository.getActiveSources().first()
            var totalFound = 0
            for (source in activeSources) {
                _scanProgress.value = _scanProgress.value.copy(
                    currentSourceTitle = source.title
                )
                try {
                    val count = scanSource(source)
                    totalFound += count
                    _scanProgress.value = _scanProgress.value.copy(
                        totalFound = totalFound
                    )
                } catch (ce: CancellationException) {
                    throw ce
                } catch (e: Exception) {
                    _scanProgress.value = _scanProgress.value.copy(
                        error = SoundCloudUrlHelper.toFriendlyErrorMessage(e)
                    )
                    val msg = e.message ?: ""
                    if (msg.contains("HTTP 429", ignoreCase = true) || msg.contains("HTTP 503", ignoreCase = true)) {
                        break
                    }
                }
            }
            val hasOtherJobs = synchronized(oneSourceJobs) {
                oneSourceJobs.any { it.isActive }
            }
            if (!hasOtherJobs) {
                _scanProgress.value = _scanProgress.value.copy(isScanning = false)
            }
        } catch (ce: CancellationException) {
            _scanProgress.value = ScanProgress(isScanning = false, error = "Scan cancelled", wasCancelled = true)
            throw ce
        } catch (e: Exception) {
            _scanProgress.value = ScanProgress(
                isScanning = false,
                error = SoundCloudUrlHelper.toFriendlyErrorMessage(e)
            )
        }
    }

    /**
     * One-time backfill of liked_at timestamps for existing tracks.
     * Pages through active likes sources and updates liked_at without inserting or deleting tracks.
     * Marks completed in settings table. If network fails, retries on next scan.
     */
    suspend fun backfillLikesTimestampsIfNeeded() = withContext(Dispatchers.IO) {
        if (repository.getSetting("liked_at_backfilled") == "true") return@withContext

        val activeSources = repository.getActiveSources().first()
        val likesSources = activeSources.filter { it.kind == "likes" }
        if (likesSources.isEmpty()) {
            repository.setSetting("liked_at_backfilled", "true")
            return@withContext
        }

        for (source in likesSources) {
            _scanProgress.value = _scanProgress.value.copy(
                currentSourceTitle = "Updating likes dates (${source.title})…"
            )
            var nextUrl: String? = "/users/${source.scId}/likes?limit=50"
            while (!nextUrl.isNullOrBlank()) {
                val collection = soundCloudClient.getCollection(nextUrl)
                if (collection.collection.isEmpty()) break

                for (item in collection.collection) {
                    val trackDto = item.toTrack() ?: continue
                    val likedAt = parseIsoInstant(item.created_at) ?: continue
                    val existing = repository.getTrackByScId(trackDto.id)
                    if (existing != null) {
                        if (existing.likedAt == null || likedAt > existing.likedAt) {
                            repository.updateTrackLikedAt(existing.id, likedAt)
                        }
                    }
                }
                nextUrl = collection.next_href
            }
        }
        repository.setSetting("liked_at_backfilled", "true")
    }

    /**
     * One-time gradual backfill of acted_at on track_sources for likes and reposts.
     * Pages through active likes and reposts sources and updates acted_at per source without altering tracks.
     */
    suspend fun backfillActedAtIfNeeded() = withContext(Dispatchers.IO) {
        if (repository.getSetting("acted_at_backfilled") == "true") return@withContext

        val activeSources = repository.getActiveSources().first()
        val targetSources = activeSources.filter { it.kind == "likes" || it.kind == "reposts" }
        if (targetSources.isEmpty()) {
            repository.setSetting("acted_at_backfilled", "true")
            return@withContext
        }

        for (source in targetSources) {
            _scanProgress.value = _scanProgress.value.copy(
                currentSourceTitle = "Updating action dates (${source.title})…"
            )
            val baseEndpoint = if (source.kind == "likes") {
                "/users/${source.scId}/likes?limit=50"
            } else {
                "/stream/users/${source.scId}/reposts?limit=50"
            }
            var nextUrl: String? = baseEndpoint
            while (!nextUrl.isNullOrBlank()) {
                val collection = soundCloudClient.getCollection(nextUrl)
                if (collection.collection.isEmpty()) break

                for (item in collection.collection) {
                    val trackDto = item.toTrack() ?: continue
                    val actedAt = parseIsoInstant(item.created_at) ?: continue
                    val existing = repository.getTrackByScId(trackDto.id)
                    if (existing != null) {
                        repository.updateTrackSourceActedAt(existing.id, source.id, actedAt)
                    }
                }
                nextUrl = collection.next_href
            }
        }
        repository.setSetting("acted_at_backfilled", "true")
    }

    /**
     * Parses an ISO-8601 or SoundCloud formatted date string to epoch milliseconds.
     */
    fun parseIsoInstant(dateString: String?): Long? {
        if (dateString.isNullOrBlank()) return null
        val trimmed = dateString.trim()
        // Sequential parse ladder across supported ISO-8601 and date-time variants
        try {
            return java.time.Instant.parse(trimmed).toEpochMilli()
        } catch (_: Exception) {
            // Fall through to next pattern
        }
        try {
            val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss Z", java.util.Locale.US)
            return java.time.ZonedDateTime.parse(trimmed, formatter).toInstant().toEpochMilli()
        } catch (_: Exception) {
            // Fall through to next pattern
        }
        try {
            val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z", java.util.Locale.US)
            return java.time.ZonedDateTime.parse(trimmed, formatter).toInstant().toEpochMilli()
        } catch (_: Exception) {
            // Fall through to next pattern
        }
        try {
            val sdf = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm:ss Z", java.util.Locale.US)
            sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            return sdf.parse(trimmed)?.time
        } catch (_: Exception) {
            // Fall through to next pattern
        }
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", java.util.Locale.US)
            sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            return sdf.parse(trimmed)?.time
        } catch (_: Exception) {
            // Fall through to next pattern
        }
        return null
    }

    /**
     * Scans a single source (incremental or full).
     * Stops pagination when finding a previously seen track on subsequent scans.
     */
    suspend fun scanSource(source: SourceEntity): Int = withContext(Dispatchers.IO) {
        var newTracksCount = 0
        var newestTrackIdInRun: Long? = source.pendingNewestScTrackId

        try {
            if (source.kind == "playlist") {
                val playlist = soundCloudClient.getPlaylist(source.scId)
                val stubTracks = playlist.tracks.filter { it.title == null }
                val hydratedMap = if (stubTracks.isNotEmpty()) {
                    val stubIds = stubTracks.map { it.id }
                    try {
                        soundCloudClient.getTracksByIds(stubIds).associateBy { it.id }
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to hydrate ${stubIds.size} stubs for playlist ${source.scId}: ${e.message}")
                        emptyMap()
                    }
                } else {
                    emptyMap()
                }

                for (item in playlist.tracks) {
                    val trackDto = item.toTrackDto() ?: hydratedMap[item.id]
                    if (trackDto != null) {
                        if (newestTrackIdInRun == null) {
                            newestTrackIdInRun = trackDto.id
                        }
                        if (saveTrackItem(trackDto, source.id, likedAt = null, actedAt = null)) {
                            newTracksCount++
                        }
                    } else {
                        Log.w(TAG, "Playlist track stub ${item.id} could not be hydrated")
                    }
                }
                repository.completeScan(source.id, newestTrackIdInRun ?: source.newestSeenScTrackId)
            } else {
                val baseEndpoint = when (source.kind) {
                    "likes" -> "/users/${source.scId}/likes?limit=50"
                    "reposts" -> "/stream/users/${source.scId}/reposts?limit=50"
                    "tracks" -> "/users/${source.scId}/tracks?limit=50"
                    else -> "/users/${source.scId}/likes?limit=50"
                }

                var nextUrl: String? = source.resumeCursor ?: baseEndpoint
                var stopIncremental = false
                var isFirstPage = (nextUrl == baseEndpoint)

                while (!nextUrl.isNullOrBlank() && !stopIncremental) {
                    val collection = soundCloudClient.getCollection(nextUrl)

                    if (source.kind == "likes" && isFirstPage) {
                        if (collection.collection.isNotEmpty()) {
                            val top50ScTrackIds = collection.collection.mapNotNull { it.toTrack()?.id }.toSet()
                            val minActedAt = collection.collection.mapNotNull { parseIsoInstant(it.created_at) }.minOrNull()
                            val isComplete = collection.next_href.isNullOrBlank()
                            repository.reconcileRecentUnlikes(
                                sourceId = source.id,
                                activeScTrackIds = top50ScTrackIds,
                                minActedAt = minActedAt,
                                isCompleteCollection = isComplete
                            )
                            if (source.newestSeenScTrackId != null && !top50ScTrackIds.contains(source.newestSeenScTrackId)) {
                                newestTrackIdInRun = collection.collection.firstOrNull()?.toTrack()?.id
                            }
                        }
                    }
                    isFirstPage = false

                    if (collection.collection.isEmpty()) {
                        break
                    }

                    for (item in collection.collection) {
                        val trackDto = item.toTrack() ?: continue
                        val actedAt = if (source.kind == "likes" || source.kind == "reposts") {
                            parseIsoInstant(item.created_at)
                        } else null
                        val likedAt = if (source.kind == "likes") actedAt else null

                        if (newestTrackIdInRun == null) {
                            newestTrackIdInRun = trackDto.id
                        }

                        // PRD 8.2: If incremental scan, check if we reached the track where this source previously stopped
                        if (source.newestSeenScTrackId != null && trackDto.id == source.newestSeenScTrackId) {
                            stopIncremental = true
                            break
                        }

                        val existing = repository.getTrackByScId(trackDto.id)
                        if (existing != null) {
                            val alreadyLinked = repository.isTrackLinkedToSource(existing.id, source.id)
                            if (alreadyLinked && actedAt != null) {
                                repository.updateTrackSourceActedAt(existing.id, source.id, actedAt)
                            } else if (!alreadyLinked) {
                                repository.addTrackToSource(existing.id, source.id, actedAt)
                            }

                            if (likedAt != null && (existing.likedAt == null || likedAt > existing.likedAt)) {
                                repository.updateTrackLikedAt(existing.id, likedAt)
                            }
                            if (source.newestSeenScTrackId != null && alreadyLinked) {
                                stopIncremental = true
                                break
                            }
                        } else {
                            if (saveTrackItem(trackDto, source.id, likedAt, actedAt)) {
                                newTracksCount++
                            }
                        }
                    }

                    nextUrl = collection.next_href
                    // Persist progress immediately per page
                    if (!stopIncremental && !nextUrl.isNullOrBlank()) {
                        repository.updateScanProgress(source.id, nextUrl, newestTrackIdInRun)
                    }
                }

                // Finalize scan marker on completion
                val finalNewest = newestTrackIdInRun ?: source.newestSeenScTrackId
                repository.completeScan(source.id, finalNewest)
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            // Update last scan timestamp even if partial, strictly preserving resume cursor in DB
            repository.updateSourceLastScanAt(source.id, System.currentTimeMillis())
            throw e
        }

        newTracksCount
    }

    /**
     * Saves a track and its links, ensuring no duplicate tracks are created.
     * Returns true if a new track was created, false if existing track was reused.
     */
    suspend fun saveTrackItem(
        trackDto: SoundCloudTrackDto,
        sourceId: Long,
        likedAt: Long? = null,
        actedAt: Long? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val existing = repository.getTrackByScId(trackDto.id)
        if (existing != null) {
            repository.addTrackToSource(existing.id, sourceId, actedAt)
            if (likedAt != null && (existing.likedAt == null || likedAt > existing.likedAt)) {
                repository.updateTrackLikedAt(existing.id, likedAt)
            }
            return@withContext false
        }

        val now = System.currentTimeMillis()
        val trackEntity = TrackEntity(
            scTrackId = trackDto.id,
            title = trackDto.title,
            artist = trackDto.user?.username ?: "Unknown Artist",
            artworkUrl = trackDto.artwork_url.toThumbnailUrl() ?: trackDto.user?.avatar_url.toThumbnailUrl(),
            permalinkUrl = trackDto.permalink_url ?: "https://soundcloud.com",
            durationMs = trackDto.duration,
            state = "inbox",
            likedAt = likedAt,
            addedAt = now,
            stateChangedAt = now
        )

        // Extract links before transaction (pure CPU, no network)
        val links = linkExtractor.extractLinks(
            trackId = 0L,
            downloadable = trackDto.downloadable ?: false,
            downloadUrl = trackDto.download_url,
            purchaseUrl = trackDto.purchase_url,
            description = trackDto.description,
            permalinkUrl = trackEntity.permalinkUrl
        )

        repository.inTransaction {
            val trackId = repository.insertTrack(trackEntity)
            if (trackId > 0) {
                repository.addTrackToSource(trackId, sourceId, actedAt)
                for (link in links) {
                    repository.insertLink(link.copy(trackId = trackId))
                }
                true
            } else {
                false
            }
        }
    }

    companion object {
        private const val TAG = "SoundCloudScanner"
    }
}
