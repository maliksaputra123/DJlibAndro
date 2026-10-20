package com.djlibandro.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.StreamResolutionResult
import com.djlibandro.data.soundcloud.StreamResolver
import com.djlibandro.player.AudioPlayer
import com.djlibandro.player.PlayerState
import com.djlibandro.player.TrackPlaybackLauncher
import com.djlibandro.player.nextPlayIndex
import com.djlibandro.player.previousPlayIndex
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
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

    val tracks: StateFlow<List<TrackWithLinks>> = repository.getQueueTracksWithLinks()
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
        val idx = tracks.value.indexOfFirst { it.track.id == track.id }
        if (idx != -1) {
            lastIndex = idx
            lastTrackId = track.id
        }
        playbackLauncher.play(track)
    }

    fun playNext() {
        val currentList = tracks.value
        if (currentList.isEmpty()) return
        val currentId = player.playerState.value.currentTrack?.id
        val effectiveLastIndex = if (currentId != null && currentId == lastTrackId) lastIndex else -1
        val nextIdx = nextPlayIndex(currentList.map { it.track.id }, currentId, effectiveLastIndex) ?: return
        lastIndex = nextIdx
        lastTrackId = currentList[nextIdx].track.id
        playPreview(currentList[nextIdx].track)
    }

    fun playPrevious() {
        val currentList = tracks.value
        if (currentList.isEmpty()) return
        val currentId = player.playerState.value.currentTrack?.id
        val effectiveLastIndex = if (currentId != null && currentId == lastTrackId) lastIndex else -1
        val prevIdx = previousPlayIndex(currentList.map { it.track.id }, currentId, effectiveLastIndex) ?: return
        lastIndex = prevIdx
        lastTrackId = currentList[prevIdx].track.id
        playPreview(currentList[prevIdx].track)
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
