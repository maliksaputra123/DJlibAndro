package com.djlibandro.player

import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.soundcloud.StreamResolutionResult
import com.djlibandro.data.soundcloud.StreamResolver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

class TrackPlaybackLauncher(
    private val player: AudioPlayer,
    private val streamResolver: StreamResolver,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher
) {
    companion object {
        private const val TAG = "TrackPlaybackLauncher"
    }

    private var resolveJob: Job? = null

    fun play(track: TrackEntity) {
        android.util.Log.d(TAG, "play track id=${track.id} title=${track.title}")
        if (player.playerState.value.currentTrack?.id == track.id) {
            player.togglePlayPause()
            return
        }
        resolveJob?.cancel()
        resolveJob = scope.launch(ioDispatcher) {
            val res = streamResolver.resolveStream(track)
            ensureActive() // hasil lama dibuang bila ada tap lagu lain
            when (res) {
                is StreamResolutionResult.Success -> player.playPreview(track, res.streamUrl, res.isSnippet, res.snippetNotice)
                is StreamResolutionResult.NotStreamable, is StreamResolutionResult.NetworkError ->
                    player.playError(track, "Can't play this track right now")
            }
        }
    }
}
