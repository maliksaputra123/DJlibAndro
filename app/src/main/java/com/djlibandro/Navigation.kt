package com.djlibandro

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.djlibandro.ui.components.AppBottomBar
import com.djlibandro.ui.components.AppTab
import com.djlibandro.ui.components.ExpandablePlayer
import com.djlibandro.ui.components.LocalListBottomInset
import com.djlibandro.ui.components.ListStateStore
import com.djlibandro.ui.components.shouldMoveToQueueOnDownload
import com.djlibandro.ui.inbox.InboxScreen
import com.djlibandro.ui.inbox.InboxViewModel
import com.djlibandro.ui.library.LibraryScreen
import com.djlibandro.ui.queue.QueueScreen
import com.djlibandro.ui.sources.SourcesScreen
import com.djlibandro.ui.sources.SourcesViewModel
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.MiniPlayerGap
import com.djlibandro.ui.theme.MiniPlayerHeight
import com.djlibandro.ui.theme.TabBarFadeHeight
import com.djlibandro.ui.theme.TabBarRowHeight

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun MainNavigation(
    container: AppContainer = (LocalContext.current.applicationContext as? DjLibAndroApplication)?.container
        ?: DefaultAppContainer(LocalContext.current)
) {
    val backStack = rememberNavBackStack(HomeNavKey)
    var selectedTab by remember { mutableStateOf(AppTab.INBOX) }

    val inboxViewModel = remember(container) {
        InboxViewModel(
            repository = container.repository,
            scanner = container.soundCloudScanner,
            player = container.audioPreviewPlayer,
            soundCloudClient = container.soundCloudClient,
            linkValidator = container.linkValidator,
            streamResolver = container.streamResolver
        )
    }

    val sourcesViewModel = remember(container) {
        SourcesViewModel(
            repository = container.repository,
            soundCloudClient = container.soundCloudClient,
            scanner = container.soundCloudScanner
        )
    }

    val queueViewModel = remember(container) {
        com.djlibandro.ui.queue.QueueViewModel(
            repository = container.repository,
            player = container.audioPreviewPlayer,
            soundCloudClient = container.soundCloudClient,
            linkValidator = container.linkValidator,
            streamResolver = container.streamResolver
        )
    }

    val libraryViewModel = remember(container) {
        com.djlibandro.ui.library.LibraryViewModel(
            repository = container.repository,
            player = container.audioPreviewPlayer,
            soundCloudClient = container.soundCloudClient,
            streamResolver = container.streamResolver
        )
    }

    val playerState by container.audioPreviewPlayer.playerState.collectAsState()

    androidx.compose.runtime.LaunchedEffect(selectedTab, inboxViewModel, queueViewModel, libraryViewModel) {
        container.audioPreviewPlayer.setNavigationCallbacks(
            onNext = {
                when (selectedTab) {
                    AppTab.INBOX -> inboxViewModel.playNext()
                    AppTab.QUEUE -> queueViewModel.playNext()
                    AppTab.LIBRARY -> libraryViewModel.playNext()
                }
            },
            onPrevious = {
                when (selectedTab) {
                    AppTab.INBOX -> inboxViewModel.playPrevious()
                    AppTab.QUEUE -> queueViewModel.playPrevious()
                    AppTab.LIBRARY -> libraryViewModel.playPrevious()
                }
            }
        )
    }

    val inboxListStates = remember { ListStateStore<Long?> { LazyListState() } }
    val queueListState = rememberLazyListState()
    val libraryListState = rememberLazyListState()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val downloadLinks by remember(container) {
        container.audioPreviewPlayer.playerState
            .map { it.currentTrack?.id }.distinctUntilChanged()
            .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else container.repository.getDownloadLinksForTrack(id) }
    }.collectAsState(initial = emptyList())

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<HomeNavKey> {
                val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val bottomBarHeight = TabBarFadeHeight + TabBarRowHeight + navBarInset
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BgBlack)
                ) {
                    Scaffold(
                        bottomBar = {
                            AppBottomBar(
                                selectedTab = selectedTab,
                                onTabSelected = { selectedTab = it }
                            )
                        },
                        containerColor = BgBlack
                    ) { innerPadding ->
                        val bottomPadding = listBottomPadding(
                            bottomBarHeight = innerPadding.calculateBottomPadding(),
                            hasTrack = playerState.currentTrack != null
                        )
                        CompositionLocalProvider(LocalListBottomInset provides bottomPadding) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(BgBlack)
                            ) {
                                when (selectedTab) {
                                    AppTab.INBOX -> InboxScreen(
                                        viewModel = inboxViewModel,
                                        onNavigateToSources = {
                                            backStack.add(SourcesNavKey)
                                        },
                                        listStates = inboxListStates
                                    )
                                    AppTab.QUEUE -> QueueScreen(
                                        viewModel = queueViewModel,
                                        listState = queueListState
                                    )
                                    AppTab.LIBRARY -> LibraryScreen(
                                        viewModel = libraryViewModel,
                                        listState = libraryListState
                                    )
                                }
                            }
                        }
                    }

                    if (playerState.currentTrack != null) {
                        ExpandablePlayer(
                            playerState = playerState,
                            onTogglePlayPause = { container.audioPreviewPlayer.togglePlayPause() },
                            onNextClick = { container.audioPreviewPlayer.playNext() },
                            onPreviousClick = { container.audioPreviewPlayer.playPrevious() },
                            onSeekTo = { posMs -> container.audioPreviewPlayer.seekTo(posMs) },
                            bottomBarHeight = bottomBarHeight,
                            downloadLinks = downloadLinks,
                            onDownloadLinkClick = { link ->
                                try {
                                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(browserIntent)
                                } catch (_: Exception) {}

                                val trackId = playerState.currentTrack?.id
                                if (trackId != null) {
                                    coroutineScope.launch {
                                        val fresh = container.repository.getTrackById(trackId)
                                        if (shouldMoveToQueueOnDownload(fresh?.state)) {
                                            inboxViewModel.moveToQueue(trackId)
                                            Toast.makeText(context, "Moved to Queue", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            entry<SourcesNavKey> {
                SourcesScreen(
                    viewModel = sourcesViewModel,
                    onNavigateBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
        }
    )
}

/**
 * Pure function to calculate bottom padding for screen lists.
 * Formula: bottomBarHeight + (if hasTrack: MiniPlayerHeight + MiniPlayerGap - TabBarFadeHeight else 0.dp)
 * When bottomBar is 86.dp and a track is playing: 86.dp + (48.dp + 6.dp - 30.dp) = 86.dp + 24.dp = 110.dp.
 */
fun listBottomPadding(bottomBarHeight: Dp, hasTrack: Boolean): Dp {
    val extra = if (hasTrack) {
        MiniPlayerHeight + MiniPlayerGap - TabBarFadeHeight
    } else {
        0.dp
    }
    return bottomBarHeight + extra
}

