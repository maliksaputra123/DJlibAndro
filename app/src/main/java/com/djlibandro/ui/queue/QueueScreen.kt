package com.djlibandro.ui.queue

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import com.djlibandro.ui.components.LocalListBottomInset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.rounded.Shuffle
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceRaised
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import android.widget.Toast
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.db.entity.hasActiveDownloadLink
import com.djlibandro.ui.components.AppTextButton
import com.djlibandro.ui.crates.AddToCrateSelectionDialog
import com.djlibandro.ui.crates.CreateCrateAndAddDialog
import com.djlibandro.ui.components.BackToTopButton
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.LargeTitle
import com.djlibandro.ui.components.LocalReducedMotion
import com.djlibandro.ui.components.NavBar
import com.djlibandro.ui.components.TrackListSkeleton
import com.djlibandro.ui.components.largeTitleCollapse
import com.djlibandro.ui.components.scrollDeltaToReveal
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.LargeTitleRowHeight
import com.djlibandro.ui.theme.TextPrimary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun QueueScreen(
    viewModel: QueueViewModel,
    listState: LazyListState = rememberLazyListState(),
    onNavigateToCrates: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var revealJob by remember { mutableStateOf<Job?>(null) }

    val items = viewModel.pagedTracks.collectAsLazyPagingItems()
    val isTracksInitialLoading = items.loadState.refresh is LoadState.Loading && items.itemCount == 0
    val isTracksEmpty = items.loadState.refresh is LoadState.NotLoading && items.itemCount == 0
    val reducedMotion = LocalReducedMotion.current
    val playbackStatus by remember(viewModel) {
        viewModel.playerState
            .map { it.currentTrack?.id to it.isPlaying }
            .distinctUntilChanged()
    }.collectAsState(initial = null to false)
    val downloadCrates by viewModel.downloadCrates.collectAsState()
    val trackCrateCounts by viewModel.trackCrateCounts.collectAsState()

    var crateDialogTrack by remember { mutableStateOf<TrackWithLinks?>(null) }
    var showNewCrateDialogForTrack by remember { mutableStateOf<TrackWithLinks?>(null) }

    val density = LocalDensity.current
    val titleHeightPx = with(density) { LargeTitleRowHeight.toPx() }
    val queueTitleAlpha = remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else largeTitleCollapse(listState.firstVisibleItemScrollOffset.toFloat(), titleHeightPx)
        }
    }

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
            NavBar(
                title = stringResource(R.string.tab_queue),
                titleAlpha = { if (isTracksEmpty) 0f else queueTitleAlpha.value },
                actions = {
                    AppTextButton(
                        text = stringResource(R.string.crates_title),
                        onClick = onNavigateToCrates
                    )
                }
            )

            if (isTracksInitialLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    LargeTitle(title = stringResource(R.string.tab_queue))
                    TrackListSkeleton(rowCount = 5)
                }
            } else if (isTracksEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    LargeTitle(title = stringResource(R.string.tab_queue))
                    EmptyState(
                        title = stringResource(R.string.queue_empty_title),
                        subtitle = stringResource(R.string.queue_empty_subtitle),
                        icon = Icons.AutoMirrored.Outlined.QueueMusic,
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = LocalListBottomInset.current)
                    )
                }
            } else {
                val showBackToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 10 } }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(bottom = LocalListBottomInset.current),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(key = "large_title") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 16.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LargeTitle(
                                    title = stringResource(R.string.tab_queue),
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                        .clip(RadiusPill)
                                        .background(SurfaceRaised)
                                        .clickable(role = Role.Button) { viewModel.playShuffle() }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shuffle,
                                            contentDescription = null,
                                            tint = MusicRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.player_shuffle),
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        items(
                            count = items.itemCount,
                            key = items.itemKey { it.track.id },
                            contentType = items.itemContentType { "queue_track_row" }
                        ) { i ->
                            val trackWithLinks = items[i] ?: return@items
                            val track = trackWithLinks.track
                            val isCurrent = playbackStatus.first == track.id
                            val isPlaying = playbackStatus.second && isCurrent

                            QueueTrackRow(
                                trackWithLinks = trackWithLinks,
                                isPlaying = isPlaying,
                                isActive = isCurrent,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = DjMotion.quickTween(DjMotion.ListFadeInMs, reducedMotion),
                                    fadeOutSpec = DjMotion.quickTween(DjMotion.ListFadeOutMs, reducedMotion),
                                    placementSpec = DjMotion.listPlacementSpring(reducedMotion)
                                ),
                                onPlayPreviewClick = { viewModel.playPreview(track) },
                                onDoneClick = {
                                    val trackId = track.id
                                    viewModel.markDone(trackId)
                                    coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = resources.getString(R.string.queue_moved_to_library),
                                            actionLabel = resources.getString(R.string.action_undo),
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.undoMove(trackId)
                                        }
                                    }
                                },
                                onNotDoneClick = {
                                    val trackId = track.id
                                    viewModel.markNotDone(trackId)
                                    coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = resources.getString(R.string.queue_moved_back_to_inbox),
                                            actionLabel = resources.getString(R.string.action_undo),
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.undoMove(trackId)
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
                                        Toast.makeText(context, resources.getString(R.string.player_unable_open_link), Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onSocialLinkClick = { link ->
                                    try {
                                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(browserIntent)
                                    } catch (_: Exception) {
                                        Toast.makeText(context, resources.getString(R.string.player_unable_open_link), Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onSaveTags = { tags -> viewModel.saveTags(track.id, tags) },
                                onAddToCrateClick = {
                                    if (!trackWithLinks.hasActiveDownloadLink()) {
                                        Toast.makeText(context, resources.getString(R.string.toast_no_download_link), Toast.LENGTH_SHORT).show()
                                    } else {
                                        if (downloadCrates.isEmpty()) {
                                            showNewCrateDialogForTrack = trackWithLinks
                                        } else {
                                            crateDialogTrack = trackWithLinks
                                        }
                                    }
                                },
                                crateCount = trackCrateCounts[track.id] ?: 0,
                                onExpandedChange = { expanded ->
                                    revealJob?.cancel()
                                    if (expanded) {
                                        viewModel.onTrackExpanded(trackWithLinks)
                                        revealJob = coroutineScope.launch {
                                            val marginPx = with(density) { 60.dp.roundToPx() }
                                            animateScrollToRevealTrack(listState, trackWithLinks.track.id, marginPx)
                                        }
                                    }
                                }
                            )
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
                            .padding(bottom = 12.dp + LocalListBottomInset.current)
                    )
                }
            }
        }
    }

    val currentCrateTarget = crateDialogTrack
    if (currentCrateTarget != null) {
        AddToCrateSelectionDialog(
            crates = downloadCrates,
            onSelectCrate = { crateId ->
                val trackId = currentCrateTarget.track.id
                crateDialogTrack = null
                coroutineScope.launch {
                    val added = viewModel.addTrackToDownloadCrate(crateId, trackId)
                    if (added) {
                        Toast.makeText(context, resources.getString(R.string.toast_added_to_crate), Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, resources.getString(R.string.toast_already_in_crate), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onNewCrateClick = {
                val forNew = currentCrateTarget
                crateDialogTrack = null
                showNewCrateDialogForTrack = forNew
            },
            onDismiss = {
                crateDialogTrack = null
            }
        )
    }

    val newCrateTarget = showNewCrateDialogForTrack
    if (newCrateTarget != null) {
        CreateCrateAndAddDialog(
            onConfirm = { name ->
                val trackId = newCrateTarget.track.id
                showNewCrateDialogForTrack = null
                coroutineScope.launch {
                    val newId = viewModel.createDownloadCrateAndAddTrack(name, trackId)
                    if (newId > 0) {
                        Toast.makeText(context, resources.getString(R.string.toast_added_to_crate), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = {
                showNewCrateDialogForTrack = null
            }
        )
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
