package com.djlibandro.ui.crates

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.BuildConfig
import com.djlibandro.R
import com.djlibandro.crate.DjCrateExporter
import com.djlibandro.data.db.dao.DownloadCrateWithCount
import com.djlibandro.data.db.entity.DownloadCrateEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.StreamResolver
import com.djlibandro.player.AudioPlayer
import com.djlibandro.player.ShuffleOrder
import com.djlibandro.player.TrackPlaybackLauncher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CratesViewModel(
    private val repository: DjRepository,
    val player: AudioPlayer? = null,
    private val soundCloudClient: SoundCloudClient? = null,
    private val streamResolver: StreamResolver? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    val playbackController: com.djlibandro.player.PlaybackController = com.djlibandro.player.PlaybackController()
) : ViewModel() {

    val shuffleOrder: ShuffleOrder get() = playbackController.shuffleOrder
    private val playbackLauncher = if (player != null && streamResolver != null) {
        TrackPlaybackLauncher(
            player = player,
            streamResolver = streamResolver,
            scope = viewModelScope,
            ioDispatcher = ioDispatcher,
            playbackController = playbackController,
            onAutoAdvance = { autoAdvanceNext() }
        )
    } else null

    private var contextJob: kotlinx.coroutines.Job? = null

    fun playShuffle(tracks: List<TrackEntity>) {
        if (tracks.isEmpty()) return
        val tracksSnapshot = tracks.toList()
        playbackLauncher?.cancelPending()
        contextJob = viewModelScope.launch {
            val ids = withContext(ioDispatcher) { tracksSnapshot.map { it.id } }
            val artists = withContext(ioDispatcher) { tracksSnapshot.associate { it.id to it.artist } }
            playbackController.setContextAsync(
                contextType = com.djlibandro.player.PlaybackContextType.CRATE,
                ids = ids,
                currentTrackId = null,
                artistMap = artists,
                startShuffle = true
            )
            val firstId = playbackController.shuffleOrder.currentId ?: return@launch
            val firstTrack = tracksSnapshot.find { it.id == firstId } ?: return@launch
            withContext(ioDispatcher) { repository.setSetting("shuffle_enabled", "true") }
            playbackLauncher?.play(firstTrack, resetFailures = true)
        }
    }

    fun playTrack(track: TrackEntity, allTracks: List<TrackEntity>? = null) {
        launchTrack(track, allTracks, resetFailures = true)
    }

    internal fun playFromNavigation(track: TrackEntity) {
        launchTrack(track, allTracks = null, resetFailures = false)
    }

    private fun launchTrack(track: TrackEntity, allTracks: List<TrackEntity>?, resetFailures: Boolean) {
        playbackLauncher?.play(track, resetFailures = resetFailures)
        if (allTracks != null) {
            val tracksSnapshot = allTracks.toList()
            contextJob = viewModelScope.launch {
                val ids = withContext(ioDispatcher) { tracksSnapshot.map { it.id } }
                val artists = withContext(ioDispatcher) { tracksSnapshot.associate { it.id to it.artist } }
                playbackController.setContextAsync(
                    contextType = com.djlibandro.player.PlaybackContextType.CRATE,
                    ids = ids,
                    currentTrackId = track.id,
                    artistMap = artists
                )
            }
        }
    }

    private fun autoAdvanceNext() {
        val currentPlayer = player ?: return
        val currentId = currentPlayer.playerState.value.currentTrack?.id
        viewModelScope.launch {
            contextJob?.join()
            val nextId = playbackController.nextId(currentId) ?: return@launch
            val nextTrack = withContext(ioDispatcher) { repository.getTrackById(nextId) } ?: return@launch
            playbackLauncher?.play(nextTrack, resetFailures = false)
        }
    }

    val crates: StateFlow<List<DownloadCrateWithCount>> = repository.getDownloadCratesWithCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getTracksForCrate(crateId: Long): Flow<List<TrackWithLinks>> =
        repository.getDownloadCrateTracksWithLinks(crateId)

    suspend fun getCrateById(crateId: Long): DownloadCrateEntity? =
        repository.getDownloadCrateById(crateId)

    fun createCrate(name: String, onCreated: ((Long) -> Unit)? = null) {
        viewModelScope.launch(ioDispatcher) {
            val newId = repository.insertDownloadCrate(name)
            if (newId > 0 && onCreated != null) {
                withContext(mainDispatcher) {
                    onCreated(newId)
                }
            }
        }
    }

    fun deleteCrate(crateId: Long, onDeleted: (() -> Unit)? = null) {
        viewModelScope.launch(ioDispatcher) {
            repository.deleteDownloadCrate(crateId)
            if (onDeleted != null) {
                withContext(mainDispatcher) {
                    onDeleted()
                }
            }
        }
    }

    fun removeTrackFromCrate(crateId: Long, trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.removeTrackFromDownloadCrate(crateId, trackId)
        }
    }

    fun saveTags(trackId: Long, tags: com.djlibandro.mytag.TrackTags) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTags(trackId, tags)
        }
    }

    suspend fun exportCrate(
        context: Context,
        uri: Uri,
        crateId: Long,
        appVersionName: String = BuildConfig.VERSION_NAME
    ): Result<Int> = withContext(ioDispatcher) {
        try {
            val crate = repository.getDownloadCrateById(crateId)
                ?: return@withContext Result.failure(IllegalStateException(context.getString(R.string.crates_error_not_found)))
            val tracks = repository.getDownloadCrateTracksWithLinks(crateId).first()
            val jsonString = DjCrateExporter.exportToJson(
                crate = crate,
                tracks = tracks,
                appVersionName = appVersionName
            )
            val outputStream = context.contentResolver.openOutputStream(uri, "wt")
                ?: return@withContext Result.failure(IllegalStateException(context.getString(R.string.crates_error_open_stream)))
            outputStream.use { os ->
                os.write(jsonString.toByteArray(Charsets.UTF_8))
                os.flush()
            }
            Result.success(tracks.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
