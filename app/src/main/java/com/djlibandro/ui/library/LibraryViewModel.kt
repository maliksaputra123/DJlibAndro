package com.djlibandro.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.StreamResolutionResult
import com.djlibandro.data.soundcloud.StreamResolver
import com.djlibandro.player.AudioPlayer
import com.djlibandro.player.PlayerState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LibraryViewModel(
    private val repository: DjRepository,
    val player: AudioPlayer,
    private val soundCloudClient: SoundCloudClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val streamResolver: StreamResolver = StreamResolver(soundCloudClient)
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(LibrarySortOrder.DATE_ADDED)
    val sortOrder: StateFlow<LibrarySortOrder> = _sortOrder.asStateFlow()

    private val _selectedCrateId = MutableStateFlow<Long?>(null)
    val selectedCrateId: StateFlow<Long?> = _selectedCrateId.asStateFlow()

    val crates: StateFlow<List<CrateEntity>> = repository.getAllCrates()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val crateTrackMap: StateFlow<Map<Long, List<Long>>> = repository.getAllCrateTracks()
        .map { list ->
            list.groupBy({ it.trackId }, { it.crateId })
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyMap()
        )

    val crateTrackCounts: StateFlow<Map<Long, Int>> = repository.getAllCrateTracks()
        .map { list ->
            list.groupBy { it.crateId }.mapValues { it.value.size }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyMap()
        )

    val tracks: StateFlow<List<TrackEntity>> = combine(
        repository.getLibraryTracks(),
        _searchQuery,
        _sortOrder,
        _selectedCrateId,
        repository.getAllCrateTracks()
    ) { rawTracks, query, sort, crateId, allCrateTracks ->
        var filtered = rawTracks

        // 1. Filter by Crate
        if (crateId != null) {
            val tracksInCrate = allCrateTracks.filter { it.crateId == crateId }.map { it.trackId }.toSet()
            filtered = filtered.filter { it.id in tracksInCrate }
        }

        // 2. Filter by Search Query
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            val tokens = q.split(" ").filter { it.isNotBlank() }
            filtered = filtered.filter { track ->
                val fullText = "${track.artist} ${track.title}".lowercase()
                fullText.contains(q) || (tokens.isNotEmpty() && tokens.all { fullText.contains(it) })
            }
        }

        // 3. Sort
        when (sort) {
            LibrarySortOrder.DATE_ADDED -> filtered.sortedWith(
                compareByDescending<TrackEntity> { it.stateChangedAt }
                    .thenByDescending { it.id }
            )
            LibrarySortOrder.TITLE -> filtered.sortedWith(
                compareBy<TrackEntity> { it.title.lowercase() }
                    .thenBy { it.artist.lowercase() }
            )
            LibrarySortOrder.ARTIST -> filtered.sortedWith(
                compareBy<TrackEntity> { it.artist.lowercase() }
                    .thenBy { it.title.lowercase() }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val playerState: StateFlow<PlayerState> = player.playerState

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOrder(order: LibrarySortOrder) {
        _sortOrder.value = order
    }

    fun selectCrate(crateId: Long?) {
        _selectedCrateId.value = crateId
    }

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
        val currentList = tracks.value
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
        val currentList = tracks.value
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

    fun createCrate(name: String, onResult: (Boolean, String?) -> Unit) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            onResult(false, "Crate name cannot be empty")
            return
        }
        viewModelScope.launch(ioDispatcher) {
            val id = repository.insertCrate(trimmed)
            withContext(mainDispatcher) {
                if (id == -1L) {
                    onResult(false, "A crate named \"$trimmed\" already exists")
                } else {
                    onResult(true, null)
                }
            }
        }
    }

    fun renameCrate(crateId: Long, newName: String, onResult: (Boolean, String?) -> Unit) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) {
            onResult(false, "Crate name cannot be empty")
            return
        }
        viewModelScope.launch(ioDispatcher) {
            val success = repository.renameCrate(crateId, trimmed)
            withContext(mainDispatcher) {
                if (success) {
                    onResult(true, null)
                } else {
                    onResult(false, "A crate named \"$trimmed\" already exists")
                }
            }
        }
    }

    fun deleteCrate(crateId: Long) {
        viewModelScope.launch(ioDispatcher) {
            if (_selectedCrateId.value == crateId) {
                _selectedCrateId.value = null
            }
            repository.deleteCrateById(crateId)
        }
    }

    fun toggleTrackCrate(trackId: Long, crateId: Long, isCurrentlyIn: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            if (isCurrentlyIn) {
                repository.removeTrackFromCrate(crateId, trackId)
            } else {
                repository.addTrackToCrate(crateId, trackId)
            }
        }
    }

    fun deleteFromLibrary(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTrackState(trackId, "inbox")
        }
    }

    fun undoDeleteFromLibrary(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTrackState(trackId, "library")
        }
    }
}
