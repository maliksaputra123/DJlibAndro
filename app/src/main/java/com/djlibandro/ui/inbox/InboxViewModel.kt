package com.djlibandro.ui.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djlibandro.data.links.LinkValidator
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.repo.DjRepository
import com.djlibandro.data.soundcloud.ScanProgress
import com.djlibandro.data.soundcloud.SoundCloudClient
import com.djlibandro.data.soundcloud.SoundCloudScanner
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class InboxViewModel(
    private val repository: DjRepository,
    private val scanner: SoundCloudScanner,
    val player: AudioPlayer,
    private val soundCloudClient: SoundCloudClient,
    val linkValidator: LinkValidator,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val streamResolver: StreamResolver = StreamResolver(soundCloudClient),
    val playbackController: com.djlibandro.player.PlaybackController = com.djlibandro.player.PlaybackController()
) : ViewModel() {

    private val _selectedAccount = MutableStateFlow<InboxAccountItem?>(null)
    val selectedAccount: StateFlow<InboxAccountItem?> = _selectedAccount.asStateFlow()

    private val _selectedKind = MutableStateFlow<String?>(null)
    val selectedKind: StateFlow<String?> = _selectedKind.asStateFlow()

    private val _selectedFilterIndex = MutableStateFlow(0) // 0: All, 1: Has link
    val selectedFilterIndex: StateFlow<Int> = _selectedFilterIndex.asStateFlow()

    private val _selectedDateFilter = MutableStateFlow<DateFilter>(DateFilter.All)
    val selectedDateFilter: StateFlow<DateFilter> = _selectedDateFilter.asStateFlow()

    val scanProgress: StateFlow<ScanProgress> = scanner.scanProgress

    fun dismissScanError() {
        scanner.clearScanError()
    }

    val playerState: StateFlow<PlayerState> = player.playerState

    val totalInboxCount: StateFlow<Int> = repository.getTotalInboxCount()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val accounts: StateFlow<List<InboxAccountItem>> = combine(
        repository.getActiveSourcesWithInboxCount(),
        repository.getUserAccountInboxCounts()
    ) { sources, userCounts ->
        val userCountsMap = userCounts.associate { it.scId to it.inboxCount }
        val items = mutableListOf<InboxAccountItem>()
        val playlists = sources.filter { it.kind == "playlist" }
        for (p in playlists) {
            items.add(
                InboxAccountItem(
                    key = "playlist_${p.id}",
                    scId = p.id,
                    title = p.title,
                    isPlaylist = true,
                    inboxCount = p.inboxCount,
                    kinds = listOf("playlist")
                )
            )
        }
        val userSources = sources.filter { it.kind != "playlist" }
        val byScId = userSources.groupBy { it.scId }
        for ((scId, group) in byScId) {
            val rawTitle = group.firstOrNull()?.title ?: ""
            val cleanTitle = rawTitle.substringBefore(" — ").substringBefore(" - ").trim()
            val kinds = group.map { it.kind }.distinct()
            val count = userCountsMap[scId] ?: 0
            items.add(
                InboxAccountItem(
                    key = "user_$scId",
                    scId = scId,
                    title = cleanTitle,
                    isPlaylist = false,
                    inboxCount = count,
                    kinds = kinds
                )
            )
        }
        items.sortedBy { it.title.lowercase() }
    }
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private data class FilterParams(
        val account: InboxAccountItem?,
        val kind: String?,
        val filterIndex: Int,
        val dateFilter: DateFilter
    )

    private val filterParams = combine(
        _selectedAccount,
        _selectedKind,
        _selectedFilterIndex,
        _selectedDateFilter
    ) { account, kind, filterIndex, dateFilter ->
        FilterParams(account, kind, filterIndex, dateFilter)
    }

    val pagedTracks: Flow<PagingData<TrackWithLinks>> = filterParams.flatMapLatest { params ->
        val range = if (params.account?.isPlaylist == true) null else params.dateFilter.getRangeEpochMs()
        val scId = if (params.account == null || params.account.key == "all") null else params.account.scId
        val targetKind = if (params.account == null || params.account.key == "all") null else params.kind
        repository.getInboxTracksPaged(
            scId = scId,
            kind = targetKind,
            actedAtMin = range?.first,
            actedAtMax = range?.second,
            hasLink = if (params.filterIndex == 1) 1 else 0
        )
    }.cachedIn(viewModelScope)

    val orderedIds: StateFlow<List<Long>> = filterParams.flatMapLatest { params ->
        val range = if (params.account?.isPlaylist == true) null else params.dateFilter.getRangeEpochMs()
        val scId = if (params.account == null || params.account.key == "all") null else params.account.scId
        val targetKind = if (params.account == null || params.account.key == "all") null else params.kind
        repository.getInboxTrackIds(
            scId = scId,
            kind = targetKind,
            actedAtMin = range?.first,
            actedAtMax = range?.second,
            hasLink = if (params.filterIndex == 1) 1 else 0
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            orderedIds.collect { ids ->
                playbackController.updateIds(com.djlibandro.player.PlaybackContextType.INBOX, ids)
            }
        }
    }

    fun selectAccount(account: InboxAccountItem?) {
        _selectedAccount.value = account
        _selectedKind.value = null
        clearSelection()
    }

    fun setSelectedKind(kind: String?) {
        _selectedKind.value = kind
    }

    fun setDateFilter(dateFilter: DateFilter) {
        _selectedDateFilter.value = dateFilter
    }

    fun clearDateFilter() {
        _selectedDateFilter.value = DateFilter.All
    }

    fun setFilterIndex(index: Int) {
        _selectedFilterIndex.value = index
    }

    fun triggerScan() {
        scanner.scanAllActiveSources()
    }

    fun moveToQueue(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTrackState(trackId, "queue")
        }
    }

    fun undoMoveToQueue(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTrackState(trackId, "inbox")
        }
    }

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

    fun toggleSelection(trackId: Long, hasDownloadLink: Boolean): Boolean {
        if (!hasDownloadLink && trackId !in _selectedIds.value) return false
        _selectedIds.update { if (trackId in it) it - trackId else it + trackId }
        return true
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }

    /** hasil: id yang dipindah, untuk Undo */
    suspend fun moveSelectedToQueue(): List<Long> {
        var ids: List<Long> = emptyList()
        _selectedIds.update { current ->
            ids = current.toList()
            emptySet()
        }
        if (ids.isEmpty()) return emptyList()
        withContext(ioDispatcher) { repository.updateTracksState(ids, "queue", "inbox") }
        return ids
    }

    fun undoBulkMove(ids: List<Long>) {
        viewModelScope.launch(ioDispatcher) {
            repository.updateTracksState(ids, "inbox", "queue")
        }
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
                contextType = com.djlibandro.player.PlaybackContextType.INBOX,
                ids = idsSnapshot,
                currentTrackId = track.id,
                artistMap = artists
            )
        }
    }

    private fun autoAdvanceNext() {
        navigateNext(resetFailures = false)
    }

    /**
     * PRD 9.3: Re-checks links when dropdown is opened if older than 7 days or in error status.
     */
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
            if (playbackController.activeContextType != com.djlibandro.player.PlaybackContextType.INBOX || playbackController.currentIds != currentIds) {
                val artists = withContext(ioDispatcher) { repository.getTrackArtistMap() }
                playbackController.setContextAsync(
                    contextType = com.djlibandro.player.PlaybackContextType.INBOX,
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
            if (playbackController.activeContextType != com.djlibandro.player.PlaybackContextType.INBOX || playbackController.currentIds != currentIds) {
                val artists = withContext(ioDispatcher) { repository.getTrackArtistMap() }
                playbackController.setContextAsync(
                    contextType = com.djlibandro.player.PlaybackContextType.INBOX,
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
}
