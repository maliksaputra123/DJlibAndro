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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.ui.components.BackToTopButton
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.LargeTitle
import com.djlibandro.ui.components.NavBar
import com.djlibandro.ui.components.largeTitleCollapse
import com.djlibandro.ui.components.scrollDeltaToReveal
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.LargeTitleRowHeight
import com.djlibandro.ui.theme.TextPrimary
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun QueueScreen(
    viewModel: QueueViewModel,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var revealJob by remember { mutableStateOf<Job?>(null) }

    val items = viewModel.pagedTracks.collectAsLazyPagingItems()
    val isTracksEmpty = items.loadState.refresh is LoadState.NotLoading && items.itemCount == 0
    val playerState by viewModel.playerState.collectAsState()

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
                title = "Queue",
                titleAlpha = { if (isTracksEmpty) 0f else queueTitleAlpha.value }
            )

            if (isTracksEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    LargeTitle(title = "Queue")
                    EmptyState(
                        title = "Queue is empty",
                        subtitle = "Tracks will appear here when you tap a download link in your inbox.",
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
                            LargeTitle(title = "Queue")
                        }
                        items(
                            count = items.itemCount,
                            key = items.itemKey { it.track.id },
                            contentType = items.itemContentType { "queue_track_row" }
                        ) { i ->
                            val trackWithLinks = items[i] ?: return@items
                            val track = trackWithLinks.track
                            val isCurrent = playerState.currentTrack?.id == track.id
                            val isPlaying = playerState.isPlaying && isCurrent

                            QueueTrackRow(
                                trackWithLinks = trackWithLinks,
                                isPlaying = isPlaying,
                                isActive = isCurrent,
                                onPlayPreviewClick = { viewModel.playPreview(track) },
                                onDoneClick = {
                                    val trackId = track.id
                                    viewModel.markDone(trackId)
                                    coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Moved to Library",
                                            actionLabel = "Undo",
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
                                            message = "Moved back to Inbox",
                                            actionLabel = "Undo",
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
                                    } catch (_: Exception) {}
                                },
                                onSocialLinkClick = { link ->
                                    try {
                                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(browserIntent)
                                    } catch (_: Exception) {}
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
