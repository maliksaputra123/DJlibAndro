package com.djlibandro.ui.inbox

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.ui.components.BackToTopButton
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.SegmentedControl
import com.djlibandro.ui.components.TrackRow
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.ScreenHeaderHeight
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    viewModel: InboxViewModel,
    onNavigateToSources: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedAccount by viewModel.selectedAccount.collectAsState()
    val selectedKind by viewModel.selectedKind.collectAsState()
    val filterIndex by viewModel.selectedFilterIndex.collectAsState()
    val dateFilter by viewModel.selectedDateFilter.collectAsState()
    val scanProgress by viewModel.scanProgress.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val tracks by viewModel.tracks.collectAsState()
    val accounts by viewModel.accounts.collectAsState()
    val totalInboxCount by viewModel.totalInboxCount.collectAsState()

    var showDateBottomSheet by remember { mutableStateOf(false) }

    // Intercept back button when drilled into an account
    BackHandler(enabled = selectedAccount != null) {
        viewModel.selectAccount(null)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ScreenHeaderHeight)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (selectedAccount != null) {
                        IconButton(
                            onClick = { viewModel.selectAccount(null) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to accounts",
                                tint = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Text(
                        text = selectedAccount?.title ?: "Inbox",
                        color = TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.5).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedAccount == null) {
                        // Manage sources button
                        IconButton(
                            onClick = onNavigateToSources,
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ManageAccounts,
                                contentDescription = "Sources",
                                tint = TextPrimary
                            )
                        }
                    }

                    // Scan pill button
                    Box(
                        modifier = Modifier
                            .clip(RadiusPill)
                            .background(SurfaceRaised)
                            .clickable(enabled = !scanProgress.isScanning) {
                                viewModel.triggerScan()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .sizeIn(minHeight = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (scanProgress.isScanning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = MusicRed,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Sync,
                                    contentDescription = null,
                                    tint = MusicRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = if (scanProgress.isScanning) "Scanning…" else "Scan",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Scan progress banner if scanning
            AnimatedVisibility(visible = scanProgress.isScanning) {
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
                        text = "Scanning ${scanProgress.currentSourceTitle ?: "SoundCloud"}… (${scanProgress.totalFound} new tracks)",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            val currentAccount = selectedAccount
            if (currentAccount == null) {
                // View 1: Accounts list
                InboxAccountsView(
                    totalInboxCount = totalInboxCount,
                    accounts = accounts,
                    onSelectAll = {
                        viewModel.selectAccount(InboxAccountItem.all(totalInboxCount))
                    },
                    onSelectAccount = { account ->
                        viewModel.selectAccount(account)
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                // View 2: Drilled-in Account / All tracks list

                // Source kind segmented control if account has multiple kinds (e.g. Likes, Reposts, Uploads)
                if (currentAccount.kinds.size > 1) {
                    val kindLabels = listOf("All") + currentAccount.kinds.map { it.replaceFirstChar { c -> c.uppercase() } }
                    val currentKindIndex = if (selectedKind == null) 0 else {
                        val idx = currentAccount.kinds.indexOf(selectedKind)
                        if (idx >= 0) idx + 1 else 0
                    }

                    SegmentedControl(
                        items = kindLabels,
                        selectedIndex = currentKindIndex,
                        onItemSelected = { index ->
                            if (index == 0) {
                                viewModel.setSelectedKind(null)
                            } else {
                                viewModel.setSelectedKind(currentAccount.kinds[index - 1])
                            }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                // Filters row: All/Has link + Date button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SegmentedControl(
                        items = listOf("All", "Has link"),
                        selectedIndex = filterIndex,
                        onItemSelected = { viewModel.setFilterIndex(it) },
                        modifier = Modifier.weight(1f)
                    )

                    // Date button (only shown for non-playlist sources per PRD/spec)
                    if (!currentAccount.isPlaylist) {
                        Spacer(modifier = Modifier.width(8.dp))
                        val isDateFiltered = dateFilter !is DateFilter.All
                        Box(
                            modifier = Modifier
                                .clip(RadiusPill)
                                .background(if (isDateFiltered) MusicRed.copy(alpha = 0.2f) else SurfaceRaised)
                                .clickable { showDateBottomSheet = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .sizeIn(minHeight = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DateRange,
                                    contentDescription = "Date Filter",
                                    tint = if (isDateFiltered) MusicRed else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Date",
                                    color = if (isDateFiltered) MusicRed else TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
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
                                    text = dateFilter.getDisplayText() ?: "",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RadiusPill)
                                        .clickable { viewModel.clearDateFilter() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear date filter",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Tracks list or empty state
                if (tracks.isEmpty()) {
                    val isDateActive = dateFilter !is DateFilter.All
                    EmptyState(
                        title = when {
                            isDateActive -> "No tracks in this period"
                            filterIndex == 1 -> "No tracks with links"
                            else -> "No tracks yet"
                        },
                        subtitle = when {
                            isDateActive -> "Try selecting a different date range or clear the filter."
                            filterIndex == 1 -> "None of the tracks in this view have download links."
                            else -> "No tracks found for this selection."
                        },
                        icon = if (isDateActive) Icons.Outlined.DateRange else Icons.Outlined.Inbox,
                        actionText = if (isDateActive) "Clear filter" else null,
                        onActionClick = if (isDateActive) { { viewModel.clearDateFilter() } } else null,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    val listState = rememberLazyListState()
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
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    items = tracks,
                                    key = { it.track.id },
                                    contentType = { "track_row" }
                                ) { trackWithLinks ->
                                    val isCurrent = playerState.currentTrack?.id == trackWithLinks.track.id
                                    val isPlaying = playerState.isPlaying && isCurrent

                                    TrackRow(
                                        trackWithLinks = trackWithLinks,
                                        isPlaying = isPlaying,
                                        isActive = isCurrent,
                                        onPlayPreviewClick = {
                                            viewModel.playPreview(trackWithLinks.track)
                                        },
                                        onExpandedChange = { expanded ->
                                            if (expanded) {
                                                viewModel.onTrackExpanded(trackWithLinks)
                                            }
                                        },
                                        onDownloadLinkClick = { link ->
                                            try {
                                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                                context.startActivity(browserIntent)
                                            } catch (_: Exception) {}

                                            val trackId = trackWithLinks.track.id
                                            viewModel.moveToQueue(trackId)

                                            coroutineScope.launch {
                                                val result = snackbarHostState.showSnackbar(
                                                    message = "Moved to Queue",
                                                    actionLabel = "Undo",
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
                                            } catch (_: Exception) {}
                                        }
                                    )
                                }
                            }
                        }

                        BackToTopButton(
                            visible = showBackToTop,
                            onClick = {
                                coroutineScope.launch {
                                    if (listState.firstVisibleItemIndex > 25) {
                                        listState.scrollToItem(0)
                                    } else {
                                        listState.animateScrollToItem(0)
                                    }
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                        )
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
