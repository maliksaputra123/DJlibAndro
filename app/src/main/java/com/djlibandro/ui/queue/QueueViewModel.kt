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

    fun playPreview(track: TrackEntity) {
        val currentState = player.playerState.value
        if (currentState.currentTrack?.id == track.id) {
            player.togglePlayPause()
            return
        }

        viewModelScope.launch(ioDispatcher) {
            when (val res = streamResolver.resolveStream(track)) {
                is StreamResolutionResult.Success -> {
                    player.playPreview(track, res.streamUrl, res.isSnippet, res.snippetNotice)
                }
                is StreamResolutionResult.NotStreamable,
                is StreamResolutionResult.NetworkError -> {
                    player.playError(track, "Can't play this track right now")
                }
            }
        }
    }

    fun playNext() {
        val current = player.playerState.value.currentTrack
        val currentList = tracks.value.map { it.track }
        if (currentList.isEmpty()) return

        if (current == null) {
            playPreview(currentList.first())
            return
        }

        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex != -1 && currentIndex + 1 < currentList.size) {
            playPreview(currentList[currentIndex + 1])
        } else if (currentIndex == -1) {
            playPreview(currentList.first())
        }
    }

    fun playPrevious() {
        val current = player.playerState.value.currentTrack
        val currentList = tracks.value.map { it.track }
        if (currentList.isEmpty()) return

        if (current == null) {
            playPreview(currentList.first())
            return
        }

        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex > 0) {
            playPreview(currentList[currentIndex - 1])
        } else if (currentIndex == -1) {
            playPreview(currentList.first())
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
