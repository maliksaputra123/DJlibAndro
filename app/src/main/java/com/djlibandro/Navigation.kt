package com.djlibandro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.djlibandro.ui.components.AppBottomBar
import com.djlibandro.ui.components.AppTab
import com.djlibandro.ui.components.MiniPlayer
import com.djlibandro.ui.components.NowPlayingSheet
import com.djlibandro.ui.inbox.InboxScreen
import com.djlibandro.ui.inbox.InboxViewModel
import com.djlibandro.ui.library.LibraryScreen
import com.djlibandro.ui.queue.QueueScreen
import com.djlibandro.ui.sources.SourcesScreen
import com.djlibandro.ui.sources.SourcesViewModel
import com.djlibandro.ui.theme.BgBlack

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

    var isNowPlayingOpen by remember { mutableStateOf(false) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<HomeNavKey> {
                Scaffold(
                    bottomBar = {
                        Column {
                            if (playerState.currentTrack != null) {
                                MiniPlayer(
                                    playerState = playerState,
                                    onTogglePlayPause = { container.audioPreviewPlayer.togglePlayPause() },
                                    onNextClick = { container.audioPreviewPlayer.playNext() },
                                    onExpandClick = { isNowPlayingOpen = true }
                                )
                            }
                            AppBottomBar(
                                selectedTab = selectedTab,
                                onTabSelected = { selectedTab = it }
                            )
                        }
                    },
                    containerColor = BgBlack
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .background(BgBlack)
                    ) {
                        when (selectedTab) {
                            AppTab.INBOX -> InboxScreen(
                                viewModel = inboxViewModel,
                                onNavigateToSources = {
                                    backStack.add(SourcesNavKey)
                                }
                            )
                            AppTab.QUEUE -> QueueScreen(viewModel = queueViewModel)
                            AppTab.LIBRARY -> LibraryScreen(viewModel = libraryViewModel)
                        }
                    }
                }

                if (isNowPlayingOpen && playerState.currentTrack != null) {
                    NowPlayingSheet(
                        playerState = playerState,
                        onTogglePlayPause = { container.audioPreviewPlayer.togglePlayPause() },
                        onNextClick = { container.audioPreviewPlayer.playNext() },
                        onPreviousClick = { container.audioPreviewPlayer.playPrevious() },
                        onSeekTo = { posMs -> container.audioPreviewPlayer.seekTo(posMs) },
                        onDismiss = { isNowPlayingOpen = false }
                    )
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
