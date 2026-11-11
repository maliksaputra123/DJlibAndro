package com.djlibandro.player

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.djlibandro.MainActivity
import com.djlibandro.R
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.soundcloud.toThumbnailUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerState(
    val currentTrack: TrackEntity? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null,
    val isSnippet: Boolean = false,
    val snippetNotice: String? = null
)

interface AudioPlayer {
    val playerState: StateFlow<PlayerState>
    fun playPreview(track: TrackEntity, streamUrl: String, isSnippet: Boolean = false, snippetNotice: String? = null)
    fun playError(track: TrackEntity, errorMessage: String = "") { /* default no-op */ }
    fun togglePlayPause()
    fun seekTo(positionMs: Long)
    fun stop()
    fun release()
    fun playNext() { /* default no-op */ }
    fun playPrevious() { /* default no-op */ }
    fun setNavigationCallbacks(onNext: (() -> Unit)?, onPrevious: (() -> Unit)?) { /* default no-op */ }
    fun setShuffleCallbacks(onGetShuffle: (() -> Boolean)?, onSetShuffle: ((Boolean) -> Unit)?) { /* default no-op */ }
    fun setPlaybackLifecycleCallbacks(onReady: (() -> Unit)?, onError: ((TrackEntity) -> Unit)?) { /* default no-op */ }
}

@OptIn(UnstableApi::class)
class AudioPreviewPlayer(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) : AudioPlayer {

    private var exoPlayer: ExoPlayer? = null
    var mediaSession: MediaSession? = null
        private set

    fun ensureSession(): MediaSession? {
        getOrCreatePlayer()
        return mediaSession
    }
    private var progressJob: Job? = null

    private var onNextCallback: (() -> Unit)? = null
    private var onPreviousCallback: (() -> Unit)? = null
    private var onGetShuffleCallback: (() -> Boolean)? = null
    private var onSetShuffleCallback: ((Boolean) -> Unit)? = null
    private var onPlaybackReadyCallback: (() -> Unit)? = null
    private var onPlaybackErrorCallback: ((TrackEntity) -> Unit)? = null
    private var pendingSeekPositionMs: Long? = null

    private val _playerState = MutableStateFlow(PlayerState())
    override val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playerState.value = _playerState.value.copy(
                isPlaying = isPlaying,
                durationMs = exoPlayer?.duration?.coerceAtLeast(0L) ?: _playerState.value.durationMs
            )
            if (isPlaying) {
                startProgressTracker()
            } else {
                stopProgressTracker()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    _playerState.value = _playerState.value.copy(isBuffering = true, errorMessage = null)
                }
                Player.STATE_READY -> {
                    _playerState.value = _playerState.value.copy(
                        isBuffering = false,
                        durationMs = exoPlayer?.duration?.coerceAtLeast(0L) ?: _playerState.value.durationMs,
                        errorMessage = null
                    )
                    onPlaybackReadyCallback?.invoke()
                }
                Player.STATE_ENDED -> {
                    _playerState.value = _playerState.value.copy(isPlaying = false, currentPositionMs = 0L)
                    stopProgressTracker()
                    onNextCallback?.invoke()
                }
                Player.STATE_IDLE -> {
                    _playerState.value = _playerState.value.copy(isBuffering = false)
                }
            }
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int
        ) {
            pendingSeekPositionMs = null
            _playerState.value = _playerState.value.copy(
                currentPositionMs = newPosition.positionMs.coerceAtLeast(0L)
            )
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.e(TAG, "ExoPlayer onPlayerError: ${error.errorCodeName} (code=${error.errorCode}) - ${error.message}", error)
            val failedTrack = _playerState.value.currentTrack
            _playerState.value = _playerState.value.copy(
                isPlaying = false,
                isBuffering = false,
                errorMessage = context.getString(R.string.player_cannot_play)
            )
            stopProgressTracker()
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
            if (failedTrack != null) {
                onPlaybackErrorCallback?.invoke(failedTrack)
            }
        }
    }

    companion object {
        private const val TAG = "djlibandro.player"
    }

    private fun getOrCreatePlayer(): ExoPlayer {
        return exoPlayer ?: run {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build()

            val player = ExoPlayer.Builder(context)
                .setAudioAttributes(audioAttributes, true) // Enable audio focus handling
                .setHandleAudioBecomingNoisy(true)
                .build()

            player.addListener(playerListener)
            exoPlayer = player

            val forwardingPlayer = DjForwardingPlayer(
                player = player,
                onNext = { playNext() },
                onPrevious = { playPrevious() },
                onGetShuffleMode = { onGetShuffleCallback?.invoke() ?: false },
                onSetShuffleMode = { enabled -> onSetShuffleCallback?.invoke(enabled) }
            )

            val sessionActivityIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                sessionActivityIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val sessionCallback = object : MediaSession.Callback {
                override fun onConnect(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo
                ): MediaSession.ConnectionResult {
                    val availableCommands = Player.Commands.Builder()
                        .addAllCommands()
                        .add(Player.COMMAND_SEEK_TO_NEXT)
                        .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                        .add(Player.COMMAND_SEEK_TO_PREVIOUS)
                        .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                        .add(Player.COMMAND_SET_SHUFFLE_MODE)
                        .build()

                    return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                        .setAvailablePlayerCommands(availableCommands)
                        .build()
                }
            }

            mediaSession = try {
                MediaSession.Builder(context, forwardingPlayer)
                    .setSessionActivity(pendingIntent)
                    .setCallback(sessionCallback)
                    .build()
            } catch (_: Exception) {
                null
            }

            player
        }
    }

    override fun playError(track: TrackEntity, errorMessage: String) {
        val resolvedMessage = errorMessage.ifBlank { context.getString(R.string.player_cannot_play) }
        Log.d(TAG, "playError track id=${track.id} error=$resolvedMessage")
        scope.launch(Dispatchers.Main) {
            stopProgressTracker()
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
            // Do not call PlaybackService.stop(context) on preview resolution errors.
            // Preserves active MediaSession so headset/ADB KEYCODE_MEDIA_NEXT events remain deliverable.
            _playerState.value = PlayerState(
                currentTrack = track,
                isPlaying = false,
                isBuffering = false,
                errorMessage = resolvedMessage
            )
        }
    }

    override fun playPreview(track: TrackEntity, streamUrl: String, isSnippet: Boolean, snippetNotice: String?) {
        Log.d(TAG, "playPreview track id=${track.id} isSnippet=$isSnippet")
        if (streamUrl.isBlank()) {
            playError(track, context.getString(R.string.player_preview_unavailable))
            onPlaybackErrorCallback?.invoke(track)
            return
        }

        scope.launch(Dispatchers.Main) {
            stopProgressTracker()
            pendingSeekPositionMs = null
            val player = getOrCreatePlayer()
            _playerState.value = PlayerState(
                currentTrack = track,
                isPlaying = true,
                isBuffering = true,
                durationMs = track.durationMs,
                isSnippet = isSnippet,
                snippetNotice = snippetNotice
            )

            try {
                val mediaMetadata = MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .apply {
                        val thumbUrl = track.artworkUrl.toThumbnailUrl()
                        if (!thumbUrl.isNullOrBlank()) {
                            setArtworkUri(Uri.parse(thumbUrl))
                        }
                    }
                    .build()

                val mediaItem = MediaItem.Builder()
                    .setUri(streamUrl)
                    .apply {
                        if (streamUrl.contains(".m3u8")) {
                            setMimeType(androidx.media3.common.MimeTypes.APPLICATION_M3U8)
                        }
                    }
                    .setMediaMetadata(mediaMetadata)
                    .build()

                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()

                PlaybackService.start(context)
            } catch (e: Exception) {
                Log.e(TAG, "AudioPreviewPlayer failed to start playback for track ${track.id}: ${e.message}", e)
                stopProgressTracker()
                exoPlayer?.stop()
                _playerState.value = _playerState.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = context.getString(R.string.player_cannot_play)
                )
                onPlaybackErrorCallback?.invoke(track)
            }
        }
    }

    override fun togglePlayPause() {
        scope.launch(Dispatchers.Main) {
            val player = exoPlayer
            if (player == null) {
                _playerState.value = _playerState.value.copy(errorMessage = null)
                return@launch
            }
            if (player.isPlaying) {
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0L)
                }
                if (player.playbackState == Player.STATE_IDLE) {
                    player.prepare()
                }
                _playerState.value = _playerState.value.copy(errorMessage = null)
                player.play()
                PlaybackService.start(context)
            }
        }
    }

    override fun seekTo(positionMs: Long) {
        scope.launch(Dispatchers.Main.immediate) {
            pendingSeekPositionMs = positionMs
            _playerState.value = _playerState.value.copy(currentPositionMs = positionMs)
            exoPlayer?.seekTo(positionMs)
        }
    }

    override fun stop() {
        scope.launch(Dispatchers.Main) {
            pendingSeekPositionMs = null
            stopProgressTracker()
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
            PlaybackService.stop(context)
            _playerState.value = PlayerState()
        }
    }

    override fun release() {
        scope.launch(Dispatchers.Main) {
            pendingSeekPositionMs = null
            stopProgressTracker()
            mediaSession?.release()
            mediaSession = null
            exoPlayer?.removeListener(playerListener)
            exoPlayer?.release()
            exoPlayer = null
            PlaybackService.stop(context)
            _playerState.value = PlayerState()
        }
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

    override fun setShuffleCallbacks(onGetShuffle: (() -> Boolean)?, onSetShuffle: ((Boolean) -> Unit)?) {
        this.onGetShuffleCallback = onGetShuffle
        this.onSetShuffleCallback = onSetShuffle
    }

    override fun setPlaybackLifecycleCallbacks(onReady: (() -> Unit)?, onError: ((TrackEntity) -> Unit)?) {
        this.onPlaybackReadyCallback = onReady
        this.onPlaybackErrorCallback = onError
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                exoPlayer?.let { player ->
                    if (player.isPlaying) {
                        val pending = pendingSeekPositionMs
                        val actualPos = player.currentPosition.coerceAtLeast(0L)
                        if (pending != null) {
                            if (Math.abs(actualPos - pending) < 500L || actualPos >= pending) {
                                pendingSeekPositionMs = null
                                _playerState.value = _playerState.value.copy(
                                    currentPositionMs = actualPos,
                                    durationMs = player.duration.takeIf { it > 0 } ?: _playerState.value.durationMs
                                )
                            }
                        } else {
                            _playerState.value = _playerState.value.copy(
                                currentPositionMs = actualPos,
                                durationMs = player.duration.takeIf { it > 0 } ?: _playerState.value.durationMs
                            )
                        }
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }
}
