package com.djlibandro.ui.inbox

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.djlibandro.data.db.entity.hasActiveDownloadLink
import com.djlibandro.ui.components.ListStateStore
import com.djlibandro.ui.components.LocalListBottomInset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NavigateBefore
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.ui.components.AppTextButton
import com.djlibandro.ui.components.BackToTopButton
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.LocalRecompositionObserver
import com.djlibandro.ui.components.LocalReducedMotion
import com.djlibandro.ui.components.NavBar
import com.djlibandro.ui.components.SegmentedControl
import com.djlibandro.ui.components.SelectionBar
import com.djlibandro.ui.components.SwipeSelectRow
import com.djlibandro.ui.components.TrackListSkeleton
import com.djlibandro.ui.components.TrackRow
import com.djlibandro.ui.components.largeTitleCollapse
import com.djlibandro.ui.components.scrollDeltaToReveal
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.LargeTitleRowHeight
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.NavButton
import com.djlibandro.ui.theme.NavTitle
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import androidx.compose.ui.res.stringResource
import com.djlibandro.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    viewModel: InboxViewModel,
    onNavigateToSources: () -> Unit = {},
    listStates: ListStateStore<Long?>? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedAccount by viewModel.selectedAccount.collectAsState()
    val selectedKind by viewModel.selectedKind.collectAsState()
    val filterIndex by viewModel.selectedFilterIndex.collectAsState()
    val dateFilter by viewModel.selectedDateFilter.collectAsState()
    val scanProgress by viewModel.scanProgress.collectAsState()
    val playbackStatus by remember(viewModel) {
        viewModel.playerState
            .map { it.currentTrack?.id to it.isPlaying }
            .distinctUntilChanged()
    }.collectAsState(initial = null to false)
    val items = viewModel.pagedTracks.collectAsLazyPagingItems()
    val isTracksInitialLoading = items.loadState.refresh is LoadState.Loading && items.itemCount == 0
    val isTracksEmpty = items.loadState.refresh is LoadState.NotLoading && items.itemCount == 0
    val reducedMotion = LocalReducedMotion.current
    val accounts by viewModel.accounts.collectAsState()
    val totalInboxCount by viewModel.totalInboxCount.collectAsState()
    val selectedIdsState = viewModel.selectedIds.collectAsState()

    LaunchedEffect(scanProgress.error, scanProgress.wasCancelled) {
        val msg = scanProgress.error ?: return@LaunchedEffect
        if (scanProgress.wasCancelled) return@LaunchedEffect
        snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        viewModel.dismissScanError()
    }

    var showDateBottomSheet by remember { mutableStateOf(false) }

    val accountsListState = remember(listStates) { listStates?.get(null) ?: LazyListState() }
    val density = LocalDensity.current
    val titleHeightPx = with(density) { LargeTitleRowHeight.toPx() }
    val accountsTitleAlpha = remember {
        derivedStateOf {
            if (accountsListState.firstVisibleItemIndex > 0) 1f
            else largeTitleCollapse(accountsListState.firstVisibleItemScrollOffset.toFloat(), titleHeightPx)
        }
    }

    // Intercept back button: selection is cleared first, then returns to accounts list
    InboxSelectionBackHandler(
        selectedIdsState = selectedIdsState,
        selectedAccount = selectedAccount,
        onClearSelection = { viewModel.clearSelection() },
        onClearAccount = { viewModel.selectAccount(null) }
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.padding(bottom = LocalListBottomInset.current)) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = BgBlack,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            val currentAccount = selectedAccount
            if (currentAccount == null) {
                // Top-level Inbox NavBar
                NavBar(
                    title = stringResource(R.string.tab_inbox),
                    titleAlpha = { accountsTitleAlpha.value },
                    actions = {
                        IconButton(
                            onClick = onNavigateToSources,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ManageAccounts,
                                contentDescription = stringResource(R.string.inbox_sources_desc),
                                tint = MusicRed,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        AppTextButton(
                            text = stringResource(if (scanProgress.isScanning) R.string.inbox_scanning else R.string.inbox_scan),
                            enabled = !scanProgress.isScanning,
                            isLoading = scanProgress.isScanning,
                            onClick = { viewModel.triggerScan() }
                        )
                    }
                )
            } else {
                // In-account NavBar: left chevron 24dp + Inbox (NavButton), center title (NavTitle, alpha 1), right Scan button
                NavBar(
                    navigationIcon = {
                        AppTextButton(
                            onClick = { viewModel.selectAccount(null) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.NavigateBefore,
                                    contentDescription = stringResource(R.string.inbox_back_to_accounts_desc),
                                    tint = MusicRed,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            text = stringResource(R.string.tab_inbox)
                        )
                    },
                    title = currentAccount.title.ifBlank { stringResource(R.string.inbox_account_default) },
                    titleAlpha = { 1f },
                    actions = {
                        AppTextButton(
                            text = stringResource(if (scanProgress.isScanning) R.string.inbox_scanning else R.string.inbox_scan),
                            enabled = !scanProgress.isScanning,
                            isLoading = scanProgress.isScanning,
                            onClick = { viewModel.triggerScan() }
                        )
                    }
                )
            }

            // Scan progress banner if scanning
            AnimatedVisibility(
                visible = scanProgress.isScanning,
                enter = fadeIn(DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion)) +
                    expandVertically(DjMotion.quickTween(DjMotion.ExpandCollapseMs, reducedMotion)),
                exit = fadeOut(DjMotion.quickTween(DjMotion.RowStateMs, reducedMotion)) +
                    shrinkVertically(DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceDark)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = MusicRed,
                        trackColor = SurfaceRaised
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = androidx.compose.ui.res.pluralStringResource(
                            R.plurals.inbox_scanning_progress,
                            scanProgress.totalFound,
                            scanProgress.currentSourceTitle ?: stringResource(R.string.brand_soundcloud),
                            scanProgress.totalFound
                        ),
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            AnimatedContent(
                targetState = currentAccount,
                contentKey = { it?.scId ?: -1L },
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else if (targetState != null && initialState == null) {
                        // Drilling into an account: enter from right, exit slightly left
                        (slideInHorizontally(DjMotion.decelTween(DjMotion.DrillInMs, false)) { it / 4 } +
                            fadeIn(DjMotion.quickTween(DjMotion.DrillInMs, false))) togetherWith
                            (slideOutHorizontally(DjMotion.decelTween(DjMotion.DrillInMs, false)) { -it / 6 } +
                                fadeOut(DjMotion.quickTween(DjMotion.TabSwitchMs, false)))
                    } else {
                        // Returning to accounts list: enter from left, exit to right
                        (slideInHorizontally(DjMotion.decelTween(DjMotion.DrillInMs, false)) { -it / 6 } +
                            fadeIn(DjMotion.quickTween(DjMotion.DrillInMs, false))) togetherWith
                            (slideOutHorizontally(DjMotion.decelTween(DjMotion.DrillInMs, false)) { it / 4 } +
                                fadeOut(DjMotion.quickTween(DjMotion.TabSwitchMs, false)))
                    }
                },
                label = "inbox_drill_in",
                modifier = Modifier.weight(1f)
            ) { activeAccount ->
            if (activeAccount == null) {
                // View 1: Accounts list
                InboxAccountsView(
                    totalInboxCount = totalInboxCount,
                    accounts = accounts,
                    onSelectAll = {
                        viewModel.selectAccount(
                            InboxAccountItem.all(totalInboxCount, resources.getString(R.string.chip_all))
                        )
                    },
                    onSelectAccount = { account ->
                        viewModel.selectAccount(account)
                    },
                    listState = accountsListState,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // View 2: Drilled-in Account / All tracks list
                Column(modifier = Modifier.fillMaxSize()) {

                // Source kind segmented control if account has multiple kinds (e.g. Likes, Reposts, Uploads)
                if (activeAccount.kinds.size > 1) {
                    val allKindLabel = stringResource(R.string.chip_all)
                    val kindLabels = listOf(allKindLabel) + activeAccount.kinds.map { it.replaceFirstChar { c -> c.uppercase() } }
                    val currentKindIndex = if (selectedKind == null) 0 else {
                        val idx = activeAccount.kinds.indexOf(selectedKind)
                        if (idx >= 0) idx + 1 else 0
                    }

                    SegmentedControl(
                        items = kindLabels,
                        selectedIndex = currentKindIndex,
                        onItemSelected = { index ->
                            if (index == 0) {
                                viewModel.setSelectedKind(null)
                            } else {
                                viewModel.setSelectedKind(activeAccount.kinds[index - 1])
                            }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                // Filters row: All/Has link + Date button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SegmentedControl(
                        items = listOf(stringResource(R.string.chip_all), stringResource(R.string.inbox_filter_has_link)),
                        selectedIndex = filterIndex,
                        onItemSelected = { viewModel.setFilterIndex(it) },
                        modifier = Modifier.weight(1f)
                    )

                    // Date button (only shown for non-playlist sources per PRD/spec)
                    if (!activeAccount.isPlaylist) {
                        Spacer(modifier = Modifier.width(8.dp))
                        val isDateFiltered = dateFilter !is DateFilter.All
                        AppTextButton(
                            onClick = { showDateBottomSheet = true }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DateRange,
                                contentDescription = stringResource(R.string.inbox_date_filter_desc),
                                tint = MusicRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.inbox_date_filter),
                                color = MusicRed,
                                fontSize = 14.sp,
                                fontWeight = if (isDateFiltered) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (isDateFiltered) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MusicRed)
                                        )
                            }
                        }
                    }
                }

                // Active Date Filter chip if set
                if (dateFilter !is DateFilter.All) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RadiusPill)
                                .background(SurfaceDark)
                                .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = dateFilter.getDisplayText(resources) ?: "",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RadiusPill)
                                        .clickable(role = Role.Button) { viewModel.clearDateFilter() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.inbox_clear_date_filter),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Tracks list, initial skeleton, or empty state
                if (isTracksInitialLoading) {
                    TrackListSkeleton(
                        rowCount = 5,
                        modifier = Modifier.weight(1f)
                    )
                } else if (isTracksEmpty) {
                    val isDateActive = dateFilter !is DateFilter.All
                    EmptyState(
                        title = stringResource(
                            when {
                                isDateActive -> R.string.inbox_empty_period_title
                                filterIndex == 1 -> R.string.inbox_empty_links_title
                                else -> R.string.inbox_empty_default_title
                            }
                        ),
                        subtitle = stringResource(
                            when {
                                isDateActive -> R.string.inbox_empty_period_subtitle
                                filterIndex == 1 -> R.string.inbox_empty_links_subtitle
                                else -> R.string.inbox_empty_default_subtitle
                            }
                        ),
                        icon = if (isDateActive) Icons.Outlined.DateRange else Icons.Outlined.Inbox,
                        actionText = if (isDateActive) stringResource(R.string.date_filter_clear) else null,
                        onActionClick = if (isDateActive) { { viewModel.clearDateFilter() } } else null,
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = LocalListBottomInset.current)
                    )
                } else {
                    val sourceKey = selectedAccount?.scId
                    val listState = remember(sourceKey, listStates) { listStates?.get(sourceKey) ?: LazyListState() }
                    var revealJob by remember { mutableStateOf<Job?>(null) }
                    val showBackToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 10 } }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                            isRefreshing = scanProgress.isScanning,
                            onRefresh = { viewModel.triggerScan() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Buffer konstan 64dp: LazyColumn tidak pernah relayout saat status seleksi berubah
                            val listBottomPadding = LocalListBottomInset.current + 64.dp
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(bottom = listBottomPadding),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    count = items.itemCount,
                                    key = items.itemKey { it.track.id },
                                    contentType = items.itemContentType { "track_row" }
                                ) { i ->
                                    val trackWithLinks = items[i] ?: return@items
                                    val trackId = trackWithLinks.track.id
                                    if (com.djlibandro.BuildConfig.DEBUG) {
                                        LocalRecompositionObserver.current?.invoke("inbox_items_$trackId")
                                    }
                                    val isCurrent = playbackStatus.first == trackId
                                    val isPlaying = playbackStatus.second && isCurrent
                                    val isSelected by remember(trackId, selectedIdsState) {
                                        derivedStateOf { trackId in selectedIdsState.value }
                                    }
                                    val selectionActive by remember(selectedIdsState) {
                                        derivedStateOf { selectedIdsState.value.isNotEmpty() }
                                    }
                                    val hasDownloadLink = remember(trackWithLinks.links) {
                                        trackWithLinks.hasActiveDownloadLink()
                                    }

                                    SwipeSelectRow(
                                        isSelected = isSelected,
                                        onSwipeSelect = {
                                            if (!viewModel.toggleSelection(trackId, hasDownloadLink)) {
                                                android.widget.Toast.makeText(context, resources.getString(R.string.toast_no_download_link), android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = DjMotion.quickTween(DjMotion.ListFadeInMs, reducedMotion),
                                            fadeOutSpec = DjMotion.quickTween(DjMotion.ListFadeOutMs, reducedMotion),
                                            placementSpec = DjMotion.listPlacementSpring(reducedMotion)
                                        )
                                    ) {
                                        TrackRow(
                                            trackWithLinks = trackWithLinks,
                                            isPlaying = isPlaying,
                                            isActive = isCurrent,
                                            isSelected = isSelected,
                                            selectionActive = selectionActive,
                                            onToggleSelect = {
                                                if (!viewModel.toggleSelection(trackId, hasDownloadLink)) {
                                                    android.widget.Toast.makeText(context, resources.getString(R.string.toast_no_download_link), android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onPlayPreviewClick = {
                                                viewModel.playPreview(trackWithLinks.track)
                                            },
                                            onExpandedChange = { expanded ->
                                                revealJob?.cancel()
                                                if (expanded) {
                                                    viewModel.onTrackExpanded(trackWithLinks)
                                                    revealJob = coroutineScope.launch {
                                                        val marginPx = with(density) { 60.dp.roundToPx() }
                                                        animateScrollToRevealTrack(listState, trackWithLinks.track.id, marginPx)
                                                    }
                                                }
                                            },
                                            onDownloadLinkClick = { link ->
                                                try {
                                                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                    context.startActivity(browserIntent)
                                                } catch (_: Exception) {
                                                    android.widget.Toast.makeText(context, resources.getString(R.string.player_unable_open_link), android.widget.Toast.LENGTH_SHORT).show()
                                                }

                                                viewModel.moveToQueue(trackId)

                                                coroutineScope.launch {
                                                    val result = snackbarHostState.showSnackbar(
                                                        message = resources.getString(R.string.player_moved_to_queue),
                                                        actionLabel = resources.getString(R.string.action_undo),
                                                        duration = SnackbarDuration.Short
                                                    )
                                                    if (result == SnackbarResult.ActionPerformed) {
                                                        viewModel.undoMoveToQueue(trackId)
                                                    }
                                                }
                                            },
                                            onSocialLinkClick = { link ->
                                                try {
                                                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                    context.startActivity(browserIntent)
                                                } catch (_: Exception) {
                                                    android.widget.Toast.makeText(context, resources.getString(R.string.player_unable_open_link), android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        InboxBottomOverlays(
                            showBackToTop = showBackToTop,
                            selectedIdsState = selectedIdsState,
                            listState = listState,
                            viewModel = viewModel,
                            snackbarHostState = snackbarHostState,
                            coroutineScope = coroutineScope,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp + LocalListBottomInset.current)
                        )
                    }
                }
                }
            }
            }
        }
    }

    if (showDateBottomSheet) {
        DateFilterBottomSheet(
            currentFilter = dateFilter,
            onSelectFilter = { viewModel.setDateFilter(it) },
            onClearFilter = { viewModel.clearDateFilter() },
            onDismiss = { showDateBottomSheet = false }
        )
    }
}

@Composable
private fun InboxSelectionBackHandler(
    selectedIdsState: State<Set<Long>>,
    selectedAccount: InboxAccountItem?,
    onClearSelection: () -> Unit,
    onClearAccount: () -> Unit
) {
    val hasSelection by remember(selectedIdsState) {
        derivedStateOf { selectedIdsState.value.isNotEmpty() }
    }
    BackHandler(enabled = hasSelection || selectedAccount != null) {
        if (hasSelection) {
            onClearSelection()
        } else {
            onClearAccount()
        }
    }
}

@Composable
private fun InboxBottomOverlays(
    showBackToTop: Boolean,
    selectedIdsState: State<Set<Long>>,
    listState: LazyListState,
    viewModel: InboxViewModel,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    modifier: Modifier = Modifier
) {
    val resources = LocalResources.current
    val reducedMotion = LocalReducedMotion.current
    val selectedCount by remember(selectedIdsState) {
        derivedStateOf { selectedIdsState.value.size }
    }
    val hasSelection = selectedCount > 0

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        BackToTopButton(
            visible = showBackToTop && !hasSelection,
            onClick = {
                coroutineScope.launch {
                    if (listState.firstVisibleItemIndex > 25) {
                        listState.scrollToItem(0)
                    } else {
                        listState.animateScrollToItem(0)
                    }
                }
            }
        )

        AnimatedVisibility(
            visible = hasSelection,
            enter = fadeIn(animationSpec = DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion)) +
                    slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = DjMotion.quickTween(DjMotion.DrillInMs, reducedMotion)
                    ),
            exit = fadeOut(animationSpec = DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion)) +
                    slideOutVertically(
                        targetOffsetY = { it },
                        animationSpec = DjMotion.quickTween(DjMotion.DrillInMs, reducedMotion)
                    )
        ) {
            SelectionBar(
                selectedCount = selectedCount,
                onMoveToQueueClick = {
                    coroutineScope.launch {
                        val movedIds = viewModel.moveSelectedToQueue()
                        if (movedIds.isNotEmpty()) {
                            val count = movedIds.size
                            val result = snackbarHostState.showSnackbar(
                                message = resources.getString(R.string.inbox_count_moved_to_queue, count),
                                actionLabel = resources.getString(R.string.action_undo),
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.undoBulkMove(movedIds)
                            }
                        }
                    }
                },
                onClearClick = {
                    viewModel.clearSelection()
                }
            )
        }
    }
}

private suspend fun animateScrollToRevealTrack(
    listState: LazyListState,
    trackId: Long,
    marginPx: Int,
    maxDurationMs: Long = 600L
) {
    val initialItem = listState.layoutInfo.visibleItemsInfo.find { it.key == trackId } ?: return
    val initialSize = initialItem.size
    val startTime = System.currentTimeMillis()
    var lastSize = -1
    var stableFrames = 0

    while (System.currentTimeMillis() - startTime < maxDurationMs) {
        withFrameNanos { }
        val item = listState.layoutInfo.visibleItemsInfo.find { it.key == trackId } ?: break
        if (item.size == lastSize && (item.size != initialSize || System.currentTimeMillis() - startTime > 200L)) {
            stableFrames++
            if (stableFrames >= 2) break
        } else {
            lastSize = item.size
            stableFrames = 0
        }
    }

    val layoutInfo = listState.layoutInfo
    val item = layoutInfo.visibleItemsInfo.find { it.key == trackId } ?: return
    val delta = scrollDeltaToReveal(
        itemOffset = item.offset,
        itemSize = item.size,
        viewportEnd = layoutInfo.viewportEndOffset,
        afterContentPadding = layoutInfo.afterContentPadding,
        marginPx = marginPx
    )
    if (delta > 0) {
        listState.animateScrollBy(delta.toFloat())
    }
}
