package com.djlibandro.player

import com.djlibandro.DjLibAndroApplication
import com.djlibandro.R
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.soundcloud.StreamResolutionResult
import com.djlibandro.data.soundcloud.StreamResolver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

class TrackPlaybackLauncher(
    private val player: AudioPlayer,
    private val streamResolver: StreamResolver,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher,
    private val playbackController: PlaybackController? = null,
    private val onAutoAdvance: (() -> Unit)? = null,
    private val autoSkipDelayMs: Long = 900L,
    private val resolveCannotPlayMessage: () -> String = {
        DjLibAndroApplication.instance?.getString(R.string.player_cannot_play).orEmpty()
    },
    private val resolveFailureLimitMessage: () -> String = {
        DjLibAndroApplication.instance?.getString(R.string.player_stopped_consecutive_failures).orEmpty()
    }
) {
    companion object {
        private const val TAG = "TrackPlaybackLauncher"
    }

    private var resolveJob: Job? = null
    private var autoSkipJob: Job? = null

    fun cancelPending() {
        resolveJob?.cancel()
        autoSkipJob?.cancel()
    }

    fun play(track: TrackEntity, resetFailures: Boolean = true) {
        android.util.Log.d(TAG, "play track id=${track.id} title=${track.title}")
        val state = player.playerState.value
        if (state.currentTrack?.id == track.id && state.errorMessage == null) {
            player.togglePlayPause()
            return
        }
        cancelPending()
        if (resetFailures) {
            playbackController?.resetFailures()
        }
        resolveJob = scope.launch(ioDispatcher) {
            val res = streamResolver.resolveStream(track)
            ensureActive() // hasil lama dibuang bila ada tap lagu lain
            when (res) {
                is StreamResolutionResult.Success ->
                    player.playPreview(track, res.streamUrl, res.isSnippet, res.snippetNotice)
                is StreamResolutionResult.NotStreamable, is StreamResolutionResult.NetworkError -> {
                    val controller = playbackController
                    if (controller == null) {
                        player.playError(track, resolveCannotPlayMessage())
                    } else if (!controller.recordFailure()) {
                        player.playError(track, resolveFailureLimitMessage())
                    } else {
                        player.playError(track, resolveCannotPlayMessage())
                        val advance = onAutoAdvance
                        if (advance != null) {
                            autoSkipJob = scope.launch(ioDispatcher) {
                                if (autoSkipDelayMs > 0L) {
                                    delay(autoSkipDelayMs)
                                }
                                ensureActive()
                                advance.invoke()
                            }
                        }
                    }
                }
            }
        }
    }
}
