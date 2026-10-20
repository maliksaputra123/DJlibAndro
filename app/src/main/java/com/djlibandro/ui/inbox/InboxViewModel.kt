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
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class InboxViewModel(
    private val repository: DjRepository,
    private val scanner: SoundCloudScanner,
    val player: AudioPlayer,
    private val soundCloudClient: SoundCloudClient,
    val linkValidator: LinkValidator,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val streamResolver: StreamResolver = StreamResolver(soundCloudClient)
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
            val rawTitle = group.firstOrNull()?.title ?: "Account"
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

    val tracks: StateFlow<List<TrackWithLinks>> = combine(
        _selectedAccount,
        _selectedKind,
        _selectedFilterIndex,
        _selectedDateFilter
    ) { account, kind, filterIndex, dateFilter ->
        FilterParams(account, kind, filterIndex, dateFilter)
    }.flatMapLatest { params ->
        val range = if (params.account?.isPlaylist == true) null else params.dateFilter.getRangeEpochMs()
        val scId = if (params.account == null || params.account.key == "all") null else params.account.scId
        val targetKind = if (params.account == null || params.account.key == "all") null else params.kind
        repository.getFilteredInboxTracksWithLinks(
            scId = scId,
            kind = targetKind,
            actedAtMin = range?.first,
            actedAtMax = range?.second,
            hasLink = params.filterIndex == 1
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    fun selectAccount(account: InboxAccountItem?) {
        _selectedAccount.value = account
        _selectedKind.value = null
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
        val current = player.playerState.value.currentTrack
        val currentList = tracks.value
        if (currentList.isEmpty()) return

        if (current == null) {
            playPreview(currentList.first().track)
            return
        }

        val currentIndex = currentList.indexOfFirst { it.track.id == current.id }
        if (currentIndex != -1 && currentIndex + 1 < currentList.size) {
            playPreview(currentList[currentIndex + 1].track)
        } else if (currentIndex == -1) {
            playPreview(currentList.first().track)
        }
    }

    fun playPrevious() {
        val current = player.playerState.value.currentTrack
        val currentList = tracks.value
        if (currentList.isEmpty()) return

        if (current == null) {
            playPreview(currentList.first().track)
            return
        }

        val currentIndex = currentList.indexOfFirst { it.track.id == current.id }
        if (currentIndex > 0) {
            playPreview(currentList[currentIndex - 1].track)
        } else if (currentIndex == -1) {
            playPreview(currentList.first().track)
        }
    }
}
