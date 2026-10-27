package com.djlibandro.data.repo

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.djlibandro.data.db.AppDatabase
import com.djlibandro.data.db.LibraryQueryBuilder
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.CrateTrackCrossRef
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.SettingEntity
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.ui.library.LibrarySortOrder
import androidx.room.withTransaction
import com.djlibandro.mytag.TrackTags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Thin repository bridging Room database and data layer components.
 */
class DjRepository(private val database: AppDatabase) {

    suspend fun <T> inTransaction(block: suspend () -> T): T = database.withTransaction { block() }

    private val sourceDao = database.sourceDao()
    private val trackDao = database.trackDao()
    private val linkDao = database.linkDao()
    private val crateDao = database.crateDao()
    private val settingsDao = database.settingsDao()
    private val downloadCrateDao = database.downloadCrateDao()

    // Sources
    fun getAllSources(): Flow<List<SourceEntity>> = sourceDao.getAllSources()
    fun getActiveSources(): Flow<List<SourceEntity>> = sourceDao.getActiveSources()
    fun getSourcesForTrack(trackId: Long): Flow<List<SourceEntity>> = sourceDao.getSourcesForTrack(trackId)
    fun getTrackCountForSource(sourceId: Long): Flow<Int> = sourceDao.getTrackCountForSource(sourceId)
    suspend fun countTracksForSource(sourceId: Long): Int = sourceDao.countTracksForSource(sourceId)
    suspend fun insertSource(source: SourceEntity): Long = sourceDao.insertSource(source)
    suspend fun updateSource(source: SourceEntity) = sourceDao.updateSource(source)
    suspend fun deleteSource(source: SourceEntity) = sourceDao.deleteSource(source)
    suspend fun deleteSourceById(id: Long) = sourceDao.deleteSourceById(id)
    suspend fun deleteSourceAndInboxTracks(id: Long) = inTransaction {
        sourceDao.deleteInboxOnlyTracksOfSource(id)
        sourceDao.deleteSourceById(id)
    }
    suspend fun updateScanProgress(sourceId: Long, resumeCursor: String?, pendingNewestScTrackId: Long?, lastScanAt: Long = System.currentTimeMillis()) =
        sourceDao.updateScanProgress(sourceId, resumeCursor, pendingNewestScTrackId, lastScanAt)
    suspend fun completeScan(sourceId: Long, newestSeenScTrackId: Long?, lastScanAt: Long = System.currentTimeMillis()) =
        sourceDao.completeScan(sourceId, newestSeenScTrackId, lastScanAt)
    suspend fun updateSourceLastScanAt(sourceId: Long, lastScanAt: Long = System.currentTimeMillis()) =
        sourceDao.updateSourceLastScanAt(sourceId, lastScanAt)

    // Tracks
    fun getInboxTracksPaged(
        scId: Long? = null,
        kind: String? = null,
        actedAtMin: Long? = null,
        actedAtMax: Long? = null,
        hasLink: Int = 0
    ): Flow<PagingData<TrackWithLinks>> = Pager(
        config = PagingConfig(pageSize = 40, initialLoadSize = 80, prefetchDistance = 40, enablePlaceholders = false)
    ) {
        trackDao.getFilteredInboxTracksWithLinksPaged(scId, kind, actedAtMin, actedAtMax, hasLink)
    }.flow

    fun getInboxTrackIds(
        scId: Long? = null,
        kind: String? = null,
        actedAtMin: Long? = null,
        actedAtMax: Long? = null,
        hasLink: Int = 0
    ): Flow<List<Long>> = trackDao.getFilteredInboxTrackIds(scId, kind, actedAtMin, actedAtMax, hasLink)

    fun getQueueTracksPaged(): Flow<PagingData<TrackWithLinks>> = Pager(
        config = PagingConfig(pageSize = 40, initialLoadSize = 80, prefetchDistance = 40, enablePlaceholders = false)
    ) {
        trackDao.getQueueTracksWithLinksPaged()
    }.flow

    fun getQueueTrackIds(): Flow<List<Long>> = trackDao.getQueueTrackIds()

    fun getLibraryTracksPaged(
        crateId: Long? = null,
        query: String = "",
        sort: LibrarySortOrder = LibrarySortOrder.DATE_ADDED
    ): Flow<PagingData<TrackEntity>> = Pager(
        config = PagingConfig(pageSize = 40, initialLoadSize = 80, prefetchDistance = 40, enablePlaceholders = false)
    ) {
        val sqliteQuery = LibraryQueryBuilder.build(crateId, query, sort, idsOnly = false)
        trackDao.getLibraryTracksPaged(sqliteQuery)
    }.flow

    fun getLibraryTrackIds(
        crateId: Long? = null,
        query: String = "",
        sort: LibrarySortOrder = LibrarySortOrder.DATE_ADDED
    ): Flow<List<Long>> {
        val sqliteQuery = LibraryQueryBuilder.build(crateId, query, sort, idsOnly = true)
        return trackDao.getLibraryTrackIds(sqliteQuery)
    }

    fun getInboxTracks(): Flow<List<TrackEntity>> = trackDao.getInboxTracks()
    fun getQueueTracksWithLinks(): Flow<List<com.djlibandro.data.db.entity.TrackWithLinks>> =
        trackDao.getTracksWithLinksByState("queue")
    fun getLibraryTracks(): Flow<List<TrackEntity>> = trackDao.getTracksByState("library")
    fun getLibraryTracksWithLinks(): Flow<List<com.djlibandro.data.db.entity.TrackWithLinks>> =
        trackDao.getTracksWithLinksByState("library")
    fun searchTracks(state: String, query: String): Flow<List<TrackEntity>> = trackDao.searchTracksByState(state, query)
    fun getTracksForSource(sourceId: Long): Flow<List<TrackEntity>> = trackDao.getTracksForSource(sourceId)
    suspend fun insertTrack(track: TrackEntity): Long = trackDao.insertTrack(track)
    suspend fun addTrackToSource(trackId: Long, sourceId: Long, actedAt: Long? = null) {
        trackDao.insertOrUpdateTrackSourceCrossRef(
            com.djlibandro.data.db.entity.TrackSourceCrossRef(trackId, sourceId, actedAt)
        )
    }
    suspend fun updateTrackSourceActedAt(trackId: Long, sourceId: Long, actedAt: Long) =
        trackDao.updateTrackSourceActedAt(trackId, sourceId, actedAt)

    fun getActiveSourcesWithInboxCount(): Flow<List<com.djlibandro.data.db.dao.SourceWithInboxCount>> =
        trackDao.getActiveSourcesWithInboxCount()

    fun getUserAccountInboxCounts(): Flow<List<com.djlibandro.data.db.dao.UserAccountInboxCount>> =
        trackDao.getUserAccountInboxCounts()

    fun getTotalInboxCount(): Flow<Int> = trackDao.getTotalInboxCount()

    suspend fun resetAllSourceScanMarkers() = sourceDao.resetAllSourceScanMarkers()

    suspend fun checkAndPerformFix3RescanReset() {
        if (getSetting("fix3_rescan_sources_done") == "true") return
        sourceDao.resetAllSourceScanMarkers()
        setSetting("fix3_rescan_sources_done", "true")
    }

    suspend fun isTrackLinkedToSource(trackId: Long, sourceId: Long): Boolean =
        trackDao.isTrackLinkedToSource(trackId, sourceId)
    suspend fun getTrackById(id: Long): TrackEntity? = trackDao.getTrackById(id)
    suspend fun getTrackByScId(scTrackId: Long): TrackEntity? = trackDao.getTrackByScId(scTrackId)
    suspend fun updateTrackState(trackId: Long, newState: String) {
        trackDao.updateTrackState(trackId, newState, System.currentTimeMillis())
    }

    suspend fun updateTags(trackId: Long, tags: TrackTags) =
        trackDao.updateTags(trackId, tags.genre, tags.energy, tags.vocal, tags.status)

    suspend fun updateTracksState(ids: Collection<Long>, newState: String, fromState: String): Int {
        if (ids.isEmpty()) return 0
        val now = System.currentTimeMillis()
        return inTransaction {
            var changed = 0
            ids.chunked(500).forEach { chunk ->
                changed += trackDao.updateTracksState(chunk, newState, fromState, now)
            }
            changed
        }
    }

    suspend fun reconcileRecentUnlikes(
        sourceId: Long,
        activeScTrackIds: Set<Long>,
        minActedAt: Long? = null,
        isCompleteCollection: Boolean = false
    ): Int {
        if (activeScTrackIds.isEmpty()) return 0
        val candidates = trackDao.getInboxAndQueueTracksForSource(sourceId, limit = 50)
        var deletedCount = 0
        for (candidate in candidates) {
            if (candidate.state != "inbox" && candidate.state != "queue") continue
            val inScannedWindow = isCompleteCollection || (minActedAt != null && candidate.actedAt != null && candidate.actedAt >= minActedAt)
            if (!inScannedWindow) continue

            if (!activeScTrackIds.contains(candidate.scTrackId)) {
                trackDao.deleteTrackSource(candidate.id, sourceId)
                val remainingSources = trackDao.countTrackSourcesForTrack(candidate.id)
                if (remainingSources == 0) {
                    trackDao.deleteLinksForTrack(candidate.id)
                    trackDao.deleteInboxOrQueueTrack(candidate.id)
                }
                deletedCount++
            }
        }
        return deletedCount
    }
    suspend fun updateTrackBpmManual(trackId: Long, bpm: Float) = trackDao.updateTrackBpmManual(trackId, bpm)
    suspend fun updateTrackKeyManual(trackId: Long, camelot: String, musical: String) =
        trackDao.updateTrackKeyManual(trackId, camelot, musical)
    suspend fun updateTrackAnalysisStatus(trackId: Long, status: String, note: String? = null) =
        trackDao.updateTrackAnalysisStatus(trackId, status, note)
    suspend fun updateTrackAnalysisResult(
        trackId: Long,
        bpm: Float?,
        camelot: String?,
        musical: String?,
        status: String,
        note: String? = null
    ) = trackDao.updateTrackAnalysisResult(trackId, bpm, camelot, musical, status, note)
    suspend fun updateTrackLikedAt(trackId: Long, likedAt: Long) =
        trackDao.updateTrackLikedAt(trackId, likedAt)
    fun getPendingAnalysisCount(): Flow<Int> = trackDao.getPendingAnalysisCount()
    suspend fun getNextPendingLibraryTrack(excludeIds: Collection<Long> = emptyList()): TrackEntity? {
        return if (excludeIds.isEmpty()) {
            trackDao.getNextPendingLibraryTrack()
        } else {
            trackDao.getNextPendingLibraryTrackExcluding(excludeIds.toList())
        }
    }
    suspend fun getCurrentlyAnalyzingTrack(): TrackEntity? = trackDao.getCurrentlyAnalyzingTrack()
    suspend fun resetAnalyzingToPending() = trackDao.resetAnalyzingToPending()

    // Links
    fun getLinksForTrack(trackId: Long): Flow<List<LinkEntity>> = linkDao.getLinksForTrack(trackId)
    fun getDownloadLinksForTrack(trackId: Long): Flow<List<LinkEntity>> = linkDao.getDownloadLinksForTrack(trackId)
    fun getSocialLinksForTrack(trackId: Long): Flow<List<LinkEntity>> = linkDao.getSocialLinksForTrack(trackId)
    suspend fun insertLink(link: LinkEntity): Long = linkDao.insertLink(link)
    suspend fun updateLinkStatus(id: Long, status: String, httpCode: Int?, finalUrl: String?, checkedAt: Long) =
        linkDao.updateLinkStatus(id, status, httpCode, finalUrl, checkedAt)

    // Crates
    fun getAllCrates(): Flow<List<CrateEntity>> = crateDao.getAllCrates()
    suspend fun insertCrate(name: String): Long {
        val trimmed = name.trim()
        val existing = crateDao.getCrateByName(trimmed)
        if (existing != null) return -1L
        return crateDao.insertCrate(CrateEntity(name = trimmed, createdAt = System.currentTimeMillis()))
    }
    suspend fun renameCrate(id: Long, newName: String): Boolean {
        val trimmed = newName.trim()
        val existing = crateDao.getCrateByName(trimmed)
        if (existing != null && existing.id != id) {
            return false
        }
        crateDao.renameCrate(id, trimmed)
        return true
    }
    suspend fun deleteCrateById(id: Long) = crateDao.deleteCrateById(id)
    fun getTracksForCrate(crateId: Long): Flow<List<TrackEntity>> = crateDao.getTracksForCrate(crateId)
    fun getTrackIdsForCrate(crateId: Long): Flow<List<Long>> = crateDao.getTrackIdsForCrate(crateId)
    fun getCratesForTrack(trackId: Long): Flow<List<CrateEntity>> = crateDao.getCratesForTrack(trackId)
    suspend fun getCrateIdsForTrackSync(trackId: Long): List<Long> = crateDao.getCrateIdsForTrackSync(trackId)
    fun getAllCrateTracks(): Flow<List<CrateTrackCrossRef>> = crateDao.getAllCrateTracks()
    fun getTrackCountForCrate(crateId: Long): Flow<Int> = crateDao.getTrackCountForCrate(crateId)
    suspend fun addTrackToCrate(crateId: Long, trackId: Long) {
        crateDao.insertCrateTrackCrossRef(CrateTrackCrossRef(crateId, trackId, System.currentTimeMillis()))
    }
    suspend fun removeTrackFromCrate(crateId: Long, trackId: Long) {
        crateDao.removeTrackFromCrate(crateId, trackId)
    }

    // Download Crates (Temporary download crates for .djcrate export)
    fun getDownloadCratesWithCount(): Flow<List<com.djlibandro.data.db.dao.DownloadCrateWithCount>> =
        downloadCrateDao.getCratesWithCount()

    suspend fun insertDownloadCrate(
        name: String,
        uuid: String = java.util.UUID.randomUUID().toString(),
        createdAt: Long = System.currentTimeMillis()
    ): Long {
        val trimmed = name.trim()
        return downloadCrateDao.insertCrate(
            com.djlibandro.data.db.entity.DownloadCrateEntity(
                uuid = uuid,
                name = trimmed,
                createdAt = createdAt
            )
        )
    }

    suspend fun deleteDownloadCrate(id: Long) = downloadCrateDao.deleteCrate(id)

    suspend fun getDownloadCrateById(id: Long): com.djlibandro.data.db.entity.DownloadCrateEntity? =
        downloadCrateDao.getCrateById(id)

    suspend fun getDownloadCrateByUuid(uuid: String): com.djlibandro.data.db.entity.DownloadCrateEntity? =
        downloadCrateDao.getCrateByUuid(uuid)

    suspend fun addTrackToDownloadCrate(
        crateId: Long,
        trackId: Long,
        addedAt: Long = System.currentTimeMillis()
    ): Long {
        return downloadCrateDao.addTrack(
            com.djlibandro.data.db.entity.DownloadCrateTrackCrossRef(
                crateId = crateId,
                trackId = trackId,
                addedAt = addedAt
            )
        )
    }

    suspend fun removeTrackFromDownloadCrate(crateId: Long, trackId: Long) =
        downloadCrateDao.removeTrack(crateId, trackId)

    fun getDownloadCrateTracksWithLinks(crateId: Long): Flow<List<com.djlibandro.data.db.entity.TrackWithLinks>> =
        downloadCrateDao.getCrateTracksWithLinks(crateId)

    fun getDownloadCrateIdsForTrack(trackId: Long): Flow<List<Long>> =
        downloadCrateDao.getCrateIdsForTrack(trackId)

    suspend fun getDownloadCrateIdsForTrackSync(trackId: Long): List<Long> =
        downloadCrateDao.getCrateIdsForTrackSync(trackId)

    fun getTrackCrateCounts(): Flow<Map<Long, Int>> =
        downloadCrateDao.getTrackCrateCounts().map { list -> list.associate { it.trackId to it.crateCount } }

    // Settings
    suspend fun getSetting(key: String): String? = settingsDao.get(key)
    fun getSettingFlow(key: String): Flow<String?> = settingsDao.getFlow(key)
    suspend fun setSetting(key: String, value: String) = settingsDao.set(SettingEntity(key, value))
}
