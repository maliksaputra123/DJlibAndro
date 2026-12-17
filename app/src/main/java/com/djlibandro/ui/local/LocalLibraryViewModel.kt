package com.djlibandro.ui.local

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.data.db.entity.LocalTrackEntity
import com.djlibandro.data.local.AddLocalTrackResult
import com.djlibandro.data.local.DownloadCandidate
import com.djlibandro.data.local.LocalLibraryRepository
import com.djlibandro.data.local.LocalScanSummary
import com.djlibandro.data.local.TagWriteResult
import com.djlibandro.mytag.TrackTags
import com.djlibandro.player.AudioPlayer
import com.djlibandro.player.PlayerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class LocalLibraryUiState(
    val isScanning: Boolean = false,
    val lastScan: LocalScanSummary? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val libraryPathLabel: String = "Music/DJLIB",
    val newDownloads: List<DownloadCandidate> = emptyList(),
    val isImportingDownloads: Boolean = false
)

class LocalLibraryViewModel(
    private val localRepository: LocalLibraryRepository,
    private val player: AudioPlayer
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow(
        LocalLibraryUiState(libraryPathLabel = localRepository.currentLibraryRoot().path)
    )
    val uiState: StateFlow<LocalLibraryUiState> = _uiState.asStateFlow()

    val playerState: StateFlow<PlayerState> = player.playerState

    val tracks: StateFlow<List<LocalTrackEntity>> = combine(
        localRepository.observeAvailableTracks(),
        _searchQuery
    ) { list, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) list
        else list.filter {
            it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                (it.tagGenre?.lowercase()?.contains(q) == true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(statusMessage = null, errorMessage = null)
    }

    fun scanLocalLibrary() {
        if (_uiState.value.isScanning) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isScanning = true, errorMessage = null, statusMessage = null)
            try {
                val summary = localRepository.scanLibrary()
                // Scan is the user's "refresh": also re-check the Download folder.
                refreshDownloads()
                val msg = buildString {
                    append("Scanned ${summary.scannedCount} audio files")
                    if (summary.addedCount > 0) append(" (${summary.addedCount} new)")
                    if (summary.skippedUnsupported > 0) append(", ${summary.skippedUnsupported} skipped")
                }
                _uiState.value = _uiState.value.copy(
                    isScanning = false,
                    lastScan = summary,
                    statusMessage = msg
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isScanning = false,
                    errorMessage = e.message ?: "Scan failed"
                )
            }
        }
    }

    fun playLocalTrack(track: LocalTrackEntity) {
        val current = player.playerState.value.currentTrack
        val playbackTrack = track.toPlaybackTrackEntity()
        if (current?.id == playbackTrack.id) {
            player.togglePlayPause()
            return
        }
        val uri = Uri.fromFile(File(track.absolutePath)).toString()
        player.playPreview(playbackTrack, uri, isSnippet = false, snippetNotice = null)
    }

    fun saveMyTags(track: LocalTrackEntity, tags: TrackTags) {
        viewModelScope.launch {
            try {
                val res = localRepository.updateMyTags(track, tags)
                val msg = when (val w = res.writeResult) {
                    TagWriteResult.Written -> "MyTag saved (GENRE written to file, ${res.eventsWritten} events logged)"
                    is TagWriteResult.FallbackEventOnly -> "MyTag saved to event log (${w.reason})"
                }
                _uiState.value = _uiState.value.copy(statusMessage = msg, errorMessage = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message ?: "Could not save tags")
            }
        }
    }

    fun importAudioFile(
        contentResolver: ContentResolver,
        uri: Uri,
        fileName: String,
        artist: String,
        title: String,
        mix: String
    ) {
        viewModelScope.launch {
            when (val res = localRepository.addTrackFromUri(contentResolver, uri, fileName, artist, title, mix)) {
                is AddLocalTrackResult.Added -> {
                    _uiState.value = _uiState.value.copy(
                        statusMessage = "Added ${res.track.artist} - ${res.track.title} to FILE LAGU/_BARU",
                        errorMessage = null
                    )
                }
                is AddLocalTrackResult.Duplicate -> {
                    _uiState.value = _uiState.value.copy(
                        statusMessage = "Already in library: ${res.existingPath}",
                        errorMessage = null
                    )
                }
                is AddLocalTrackResult.Error -> {
                    _uiState.value = _uiState.value.copy(errorMessage = res.message)
                }
            }
        }
    }

    /** Looks for audio files in the phone's Download folder that are not in the library yet. */
    fun refreshDownloads() {
        viewModelScope.launch {
            val found = runCatching { localRepository.findNewDownloads() }.getOrDefault(emptyList())
            _uiState.value = _uiState.value.copy(newDownloads = found)
        }
    }

    fun importNewDownloads(contentResolver: ContentResolver) {
        val pending = _uiState.value.newDownloads
        if (pending.isEmpty() || _uiState.value.isImportingDownloads) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isImportingDownloads = true)
            val res = localRepository.importDownloads(contentResolver, pending)
            val msg = buildString {
                append("Added ${res.added} from Downloads to FILE LAGU/_BARU")
                if (res.alreadyInLibrary > 0) append(", ${res.alreadyInLibrary} already in library")
                if (res.failed > 0) append(", ${res.failed} failed")
            }
            val remaining = runCatching { localRepository.findNewDownloads() }.getOrDefault(emptyList())
            _uiState.value = _uiState.value.copy(
                isImportingDownloads = false,
                newDownloads = remaining,
                statusMessage = msg,
                errorMessage = if (res.failed > 0) res.firstError else null
            )
        }
    }

    fun addSoundCloudLink(url: String) {
        viewModelScope.launch {
            localRepository.addSoundCloudLink(url)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        statusMessage = "SoundCloud link recorded in event log",
                        errorMessage = null
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = e.message ?: "Could not save link"
                    )
                }
        }
    }
}
