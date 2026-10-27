package com.djlibandro.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.mytag.TrackTags
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.StreamResolutionResult
import com.djlibandro.data.soundcloud.StreamResolver
import com.djlibandro.player.AudioPlayer
import com.djlibandro.player.PlayerState
import com.djlibandro.player.TrackPlaybackLauncher
import com.djlibandro.player.nextPlayIndex
import com.djlibandro.player.previousPlayIndex
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QueueViewModel(
    private val repository: DjRepository,
    val player: AudioPlayer,
    private val soundCloudClient: SoundCloudClient,
    private val linkValidator: LinkValidator,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val streamResolver: StreamResolver = StreamResolver(soundCloudClient)
) : ViewModel() {

    val pagedTracks: Flow<PagingData<TrackWithLinks>> = repository.getQueueTracksPaged()
        .cachedIn(viewModelScope)

    val orderedIds: StateFlow<List<Long>> = repository.getQueueTrackIds()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val playerState: StateFlow<PlayerState> = player.playerState

    private val playbackLauncher = TrackPlaybackLauncher(player, streamResolver, viewModelScope, ioDispatcher)
    private var lastIndex: Int = -1
    private var lastTrackId: Long? = null

    fun playPreview(track: TrackEntity) {
        val idx = orderedIds.value.indexOf(track.id)
        if (idx != -1) {
            lastIndex = idx
            lastTrackId = track.id
        }
        playbackLauncher.play(track)
    }

    fun playNext() {
        val currentIds = orderedIds.value
        if (currentIds.isEmpty()) return
        val currentId = player.playerState.value.currentTrack?.id
        val effectiveLastIndex = if (currentId != null && currentId == lastTrackId) lastIndex else -1
        val nextIdx = nextPlayIndex(currentIds, currentId, effectiveLastIndex) ?: return
        lastIndex = nextIdx
        val nextId = currentIds[nextIdx]
        lastTrackId = nextId
        viewModelScope.launch(ioDispatcher) {
            val nextTrack = repository.getTrackById(nextId) ?: return@launch
            playbackLauncher.play(nextTrack)
        }
    }

    fun playPrevious() {
        val currentIds = orderedIds.value
        if (currentIds.isEmpty()) return
        val currentId = player.playerState.value.currentTrack?.id
        val effectiveLastIndex = if (currentId != null && currentId == lastTrackId) lastIndex else -1
        val prevIdx = previousPlayIndex(currentIds, currentId, effectiveLastIndex) ?: return
        lastIndex = prevIdx
        val prevId = currentIds[prevIdx]
        lastTrackId = prevId
        viewModelScope.launch(ioDispatcher) {
            val prevTrack = repository.getTrackById(prevId) ?: return@launch
            playbackLauncher.play(prevTrack)
        }
    }

    fun markDone(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTrackState(trackId, "library")
        }
    }

    fun markNotDone(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTrackState(trackId, "inbox")
        }
    }

    fun undoMove(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTrackState(trackId, "queue")
        }
    }

    fun saveTags(trackId: Long, tags: TrackTags) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTags(trackId, tags)
        }
    }

    val downloadCrates: StateFlow<List<com.djlibandro.data.db.dao.DownloadCrateWithCount>> =
        repository.getDownloadCratesWithCount()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val trackCrateCounts: StateFlow<Map<Long, Int>> =
        repository.getTrackCrateCounts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyMap()
            )

    suspend fun addTrackToDownloadCrate(crateId: Long, trackId: Long): Boolean {
        val existingCrateIds = repository.getDownloadCrateIdsForTrackSync(trackId)
        if (existingCrateIds.contains(crateId)) {
            return false
        }
        val insertResult = repository.addTrackToDownloadCrate(crateId, trackId)
        return insertResult > 0 || repository.getDownloadCrateIdsForTrackSync(trackId).contains(crateId)
    }

    suspend fun createDownloadCrateAndAddTrack(crateName: String, trackId: Long): Long {
        val newCrateId = repository.insertDownloadCrate(crateName)
        if (newCrateId > 0) {
            repository.addTrackToDownloadCrate(newCrateId, trackId)
        }
        return newCrateId
    }

    fun onTrackExpanded(trackWithLinks: TrackWithLinks) {
        val sevenDaysMs = 7L * 24 * 60 * 60 * 1000L
        val now = System.currentTimeMillis()
        for (link in trackWithLinks.links) {
            if (link.category == "download") {
                val isStale = link.checkedAt == null || (now - link.checkedAt > sevenDaysMs)
                val needsCheck = link.status == "unchecked" || link.status == "error" || isStale
                if (needsCheck) {
                    viewModelScope.launch(ioDispatcher) {
                        repository.updateLinkStatus(link.id, "unchecked", null, null, now)
                        linkValidator.validateLink(link) { id, status, code, finalUrl, checkedAt ->
                            repository.updateLinkStatus(id, status, code, finalUrl, checkedAt)
                        }
                    }
                }
            }
        }
    }
}
