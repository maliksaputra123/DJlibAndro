package com.djlibandro.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.DjLibAndroApplication
import com.djlibandro.R
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.CrateTrackCrossRef
import com.djlibandro.data.db.entity.TrackEntity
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class LibraryViewModel(
    private val repository: DjRepository,
    val player: AudioPlayer,
    private val soundCloudClient: SoundCloudClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val streamResolver: StreamResolver = StreamResolver(soundCloudClient),
    private val searchDebounceMillis: Long = 250L,
    val playbackController: com.djlibandro.player.PlaybackController = com.djlibandro.player.PlaybackController(),
    private val resolveString: (Int, Array<out Any>) -> String = { resId, args ->
        DjLibAndroApplication.instance?.getString(resId, *args) ?: ""
    }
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

    val allCrateTracks: StateFlow<List<CrateTrackCrossRef>> = repository.getAllCrateTracks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val crateTrackMap: StateFlow<Map<Long, List<Long>>> = allCrateTracks
        .map { list ->
            list.groupBy({ it.trackId }, { it.crateId })
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyMap()
        )

    val crateTrackCounts: StateFlow<Map<Long, Int>> = allCrateTracks
        .map { list ->
            list.groupBy { it.crateId }.mapValues { it.value.size }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyMap()
        )

    private data class LibraryQueryParams(
        val crateId: Long?,
        val query: String,
        val sort: LibrarySortOrder
    )

    @OptIn(FlowPreview::class)
    private val debouncedSearchQuery = if (searchDebounceMillis <= 0L) _searchQuery else _searchQuery.debounce(searchDebounceMillis)

    private val queryParams = combine(
        _selectedCrateId,
        debouncedSearchQuery,
        _sortOrder
    ) { crateId, query, sort ->
        LibraryQueryParams(crateId, query, sort)
    }

    val pagedTracks: Flow<PagingData<TrackEntity>> = queryParams.flatMapLatest { params ->
        repository.getLibraryTracksPaged(params.crateId, params.query, params.sort)
    }.cachedIn(viewModelScope)

    val orderedIds: StateFlow<List<Long>> = queryParams.flatMapLatest { params ->
        repository.getLibraryTrackIds(params.crateId, params.query, params.sort)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            orderedIds.collect { ids ->
                playbackController.updateIds(com.djlibandro.player.PlaybackContextType.LIBRARY, ids)
            }
        }
    }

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

    private val playbackLauncher = TrackPlaybackLauncher(
        player = player,
        streamResolver = streamResolver,
        scope = viewModelScope,
        ioDispatcher = ioDispatcher,
        playbackController = playbackController,
        onAutoAdvance = { autoAdvanceNext() }
    )
    private var lastIndex: Int = -1
    private var lastTrackId: Long? = null
    private var contextJob: kotlinx.coroutines.Job? = null

    fun playPreview(track: TrackEntity) {
        launchPreview(track, resetFailures = true)
    }

    internal fun playFromNavigation(track: TrackEntity) {
        launchPreview(track, resetFailures = false)
    }

    private fun launchPreview(track: TrackEntity, resetFailures: Boolean) {
        val idsSnapshot = orderedIds.value
        val idx = idsSnapshot.indexOf(track.id)
        if (idx != -1) {
            lastIndex = idx
            lastTrackId = track.id
        }
        playbackLauncher.play(track, resetFailures = resetFailures)
        contextJob = viewModelScope.launch {
            val artists = withContext(ioDispatcher) { repository.getTrackArtistMap() }
            playbackController.setContextAsync(
                contextType = com.djlibandro.player.PlaybackContextType.LIBRARY,
                ids = idsSnapshot,
                currentTrackId = track.id,
                artistMap = artists
            )
        }
    }

    private fun autoAdvanceNext() {
        navigateNext(resetFailures = false)
    }

    fun playNext() {
        navigateNext(resetFailures = true)
    }

    private fun navigateNext(resetFailures: Boolean) {
        val currentIds = orderedIds.value
        if (currentIds.isEmpty()) return
        val currentId = player.playerState.value.currentTrack?.id
        playbackLauncher.cancelPending()
        viewModelScope.launch {
            contextJob?.join()
            if (playbackController.activeContextType != com.djlibandro.player.PlaybackContextType.LIBRARY || playbackController.currentIds != currentIds) {
                val artists = withContext(ioDispatcher) { repository.getTrackArtistMap() }
                playbackController.setContextAsync(
                    contextType = com.djlibandro.player.PlaybackContextType.LIBRARY,
                    ids = currentIds,
                    currentTrackId = currentId,
                    artistMap = artists
                )
            }
            val nextId = playbackController.nextId(currentId) ?: return@launch
            lastTrackId = nextId
            val nextTrack = withContext(ioDispatcher) { repository.getTrackById(nextId) } ?: return@launch
            playbackLauncher.play(nextTrack, resetFailures = resetFailures)
        }
    }

    fun playPrevious() {
        val currentIds = orderedIds.value
        if (currentIds.isEmpty()) return
        val currentId = player.playerState.value.currentTrack?.id
        playbackLauncher.cancelPending()
        viewModelScope.launch {
            contextJob?.join()
            if (playbackController.activeContextType != com.djlibandro.player.PlaybackContextType.LIBRARY || playbackController.currentIds != currentIds) {
                val artists = withContext(ioDispatcher) { repository.getTrackArtistMap() }
                playbackController.setContextAsync(
                    contextType = com.djlibandro.player.PlaybackContextType.LIBRARY,
                    ids = currentIds,
                    currentTrackId = currentId,
                    artistMap = artists
                )
            }
            val prevId = playbackController.previousId(currentId) ?: return@launch
            lastTrackId = prevId
            val prevTrack = withContext(ioDispatcher) { repository.getTrackById(prevId) } ?: return@launch
            playbackLauncher.play(prevTrack, resetFailures = true)
        }
    }

    fun createCrate(name: String, onResult: (Boolean, String?) -> Unit) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            onResult(false, resolveString(R.string.error_crate_name_empty, emptyArray()))
            return
        }
        if (trimmed.length > CRATE_NAME_MAX_LENGTH) {
            onResult(false, resolveString(R.string.error_crate_name_too_long, arrayOf(CRATE_NAME_MAX_LENGTH)))
            return
        }
        viewModelScope.launch(ioDispatcher) {
            val id = repository.insertCrate(trimmed)
            withContext(mainDispatcher) {
                if (id == -1L) {
                    onResult(false, resolveString(R.string.error_crate_name_exists, arrayOf(trimmed)))
                } else {
                    onResult(true, null)
                }
            }
        }
    }

    fun renameCrate(crateId: Long, newName: String, onResult: (Boolean, String?) -> Unit) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) {
            onResult(false, resolveString(R.string.error_crate_name_empty, emptyArray()))
            return
        }
        if (trimmed.length > CRATE_NAME_MAX_LENGTH) {
            onResult(false, resolveString(R.string.error_crate_name_too_long, arrayOf(CRATE_NAME_MAX_LENGTH)))
            return
        }
        viewModelScope.launch(ioDispatcher) {
            val success = repository.renameCrate(crateId, trimmed)
            withContext(mainDispatcher) {
                if (success) {
                    onResult(true, null)
                } else {
                    onResult(false, resolveString(R.string.error_crate_name_exists, arrayOf(trimmed)))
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

    fun saveTags(trackId: Long, tags: TrackTags) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTags(trackId, tags)
        }
    }
}
