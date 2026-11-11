package com.djlibandro.player

import com.djlibandro.data.db.entity.TrackEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAudioPlayer : AudioPlayer {

    private val _playerState = MutableStateFlow(PlayerState())
    override val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private var onNextCallback: (() -> Unit)? = null
    private var onPreviousCallback: (() -> Unit)? = null
    private var onPlaybackReadyCallback: (() -> Unit)? = null
    private var onPlaybackErrorCallback: ((TrackEntity) -> Unit)? = null

    override fun playError(track: TrackEntity, errorMessage: String) {
        _playerState.value = PlayerState(
            currentTrack = track,
            isPlaying = false,
            isBuffering = false,
            errorMessage = errorMessage
        )
    }

    override fun playPreview(track: TrackEntity, streamUrl: String, isSnippet: Boolean, snippetNotice: String?) {
        if (streamUrl.isBlank()) {
            _playerState.value = PlayerState(
                currentTrack = track,
                isPlaying = false,
                isBuffering = false,
                errorMessage = "Preview unavailable"
            )
            onPlaybackErrorCallback?.invoke(track)
            return
        }
        _playerState.value = PlayerState(
            currentTrack = track,
            isPlaying = true,
            durationMs = track.durationMs,
            isSnippet = isSnippet,
            snippetNotice = snippetNotice
        )
        onPlaybackReadyCallback?.invoke()
    }

    override fun togglePlayPause() {
        val current = _playerState.value
        _playerState.value = current.copy(isPlaying = !current.isPlaying)
    }

    override fun seekTo(positionMs: Long) {
        _playerState.value = _playerState.value.copy(currentPositionMs = positionMs)
    }

    override fun stop() {
        _playerState.value = PlayerState()
    }

    override fun release() {
        _playerState.value = PlayerState()
    }

    override fun playNext() {
        onNextCallback?.invoke()
    }

    override fun playPrevious() {
        onPreviousCallback?.invoke()
    }

    override fun setNavigationCallbacks(onNext: (() -> Unit)?, onPrevious: (() -> Unit)?) {
        this.onNextCallback = onNext
        this.onPreviousCallback = onPrevious
    }

    override fun setPlaybackLifecycleCallbacks(onReady: (() -> Unit)?, onError: ((TrackEntity) -> Unit)?) {
        this.onPlaybackReadyCallback = onReady
        this.onPlaybackErrorCallback = onError
    }
}
