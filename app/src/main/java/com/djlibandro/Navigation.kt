package com.djlibandro

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djlibandro.ui.DjViewModelFactory
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.djlibandro.ui.components.AppBottomBar
import com.djlibandro.ui.components.AppTab
import com.djlibandro.ui.components.ExpandablePlayer
import com.djlibandro.ui.components.LocalHapticsEnabled
import com.djlibandro.ui.components.LocalListBottomInset
import com.djlibandro.ui.components.LocalReducedMotion
import com.djlibandro.ui.components.ListStateStore
import com.djlibandro.ui.components.isReducedMotionEnabled
import com.djlibandro.ui.components.motionDurationMs
import com.djlibandro.ui.components.shouldMoveToQueueOnDownload
import com.djlibandro.ui.crates.CratesScreen
import com.djlibandro.ui.crates.CrateDetailScreen
import com.djlibandro.ui.crates.CratesViewModel
import com.djlibandro.ui.diagnostics.DiagnosticsScreen
import com.djlibandro.ui.inbox.InboxScreen
import com.djlibandro.ui.inbox.InboxViewModel
import com.djlibandro.ui.library.LibraryScreen
import com.djlibandro.ui.queue.QueueScreen
import com.djlibandro.ui.settings.SettingsScreen
import com.djlibandro.ui.sources.SourcesScreen
import com.djlibandro.ui.sources.SourcesViewModel
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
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
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.INBOX) }

    val factory = remember(container) { DjViewModelFactory(container) }
    val inboxViewModel: InboxViewModel = viewModel(factory = factory)
    val sourcesViewModel: SourcesViewModel = viewModel(factory = factory)
    val queueViewModel: com.djlibandro.ui.queue.QueueViewModel = viewModel(factory = factory)
    val libraryViewModel: com.djlibandro.ui.library.LibraryViewModel = viewModel(factory = factory)
    val cratesViewModel: CratesViewModel = viewModel(factory = factory)

    val playerState by container.audioPreviewPlayer.playerState.collectAsState()
    val hasTrack by remember { derivedStateOf { playerState.currentTrack != null } }
    val coroutineScope = rememberCoroutineScope()
    val resources = LocalResources.current

    androidx.compose.runtime.LaunchedEffect(container) {
        container.repository.getSettingFlow("shuffle_enabled").collect { value ->
            val enabled = value == "true"
            if (container.playbackController.isShuffleEnabled != enabled) {
                container.playbackController.toggleShuffleAsync(enabled)
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(container, inboxViewModel, queueViewModel, libraryViewModel, cratesViewModel) {
        var autoSkipJob: Job? = null
        fun playTrackFromNav(track: com.djlibandro.data.db.entity.TrackEntity) {
            when (container.playbackController.activeContextType) {
                com.djlibandro.player.PlaybackContextType.INBOX -> inboxViewModel.playFromNavigation(track)
                com.djlibandro.player.PlaybackContextType.QUEUE -> queueViewModel.playFromNavigation(track)
                com.djlibandro.player.PlaybackContextType.LIBRARY -> libraryViewModel.playFromNavigation(track)
                com.djlibandro.player.PlaybackContextType.CRATE -> cratesViewModel.playFromNavigation(track)
            }
        }
        container.audioPreviewPlayer.setNavigationCallbacks(
            onNext = {
                autoSkipJob?.cancel()
                coroutineScope.launch {
                    val currentId = container.audioPreviewPlayer.playerState.value.currentTrack?.id
                    val nextId = container.playbackController.nextId(currentId) ?: return@launch
                    val nextTrack = container.repository.getTrackById(nextId) ?: return@launch
                    playTrackFromNav(nextTrack)
                }
            },
            onPrevious = {
                autoSkipJob?.cancel()
                coroutineScope.launch {
                    val currentId = container.audioPreviewPlayer.playerState.value.currentTrack?.id
                    val prevId = container.playbackController.previousId(currentId) ?: return@launch
                    val prevTrack = container.repository.getTrackById(prevId) ?: return@launch
                    playTrackFromNav(prevTrack)
                }
            }
        )
        container.audioPreviewPlayer.setShuffleCallbacks(
            onGetShuffle = { container.playbackController.isShuffleEnabled },
            onSetShuffle = { enabled ->
                coroutineScope.launch {
                    container.playbackController.toggleShuffleAsync(enabled)
                    container.repository.setSetting("shuffle_enabled", if (enabled) "true" else "false")
                }
            }
        )
        container.audioPreviewPlayer.setPlaybackLifecycleCallbacks(
            onReady = {
                autoSkipJob?.cancel()
                container.playbackController.resetFailures()
            },
            onError = { failedTrack ->
                autoSkipJob?.cancel()
                val canContinue = container.playbackController.recordFailure()
                if (!canContinue) {
                    container.audioPreviewPlayer.playError(
                        failedTrack,
                        resources.getString(R.string.player_stopped_consecutive_failures)
                    )
                } else {
                    autoSkipJob = coroutineScope.launch {
                        delay(900L)
                        val latest = container.audioPreviewPlayer.playerState.value
                        if (latest.currentTrack?.id == failedTrack.id && !latest.isPlaying && latest.errorMessage != null) {
                            val nextId = container.playbackController.nextId(failedTrack.id) ?: return@launch
                            val nextTrack = container.repository.getTrackById(nextId) ?: return@launch
                            playTrackFromNav(nextTrack)
                        }
                    }
                }
            }
        )
    }

    val inboxListStates = remember { ListStateStore<Long?> { LazyListState() } }
    val queueListState = rememberLazyListState()
    val libraryListState = rememberLazyListState()

    val context = LocalContext.current
    val downloadLinks by remember(container) {
        container.audioPreviewPlayer.playerState
            .map { it.currentTrack?.id }.distinctUntilChanged()
            .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else container.repository.getDownloadLinksForTrack(id) }
    }.collectAsState(initial = emptyList())

    val hapticsEnabled by remember(container) {
        container.repository.getSettingFlow("haptics_enabled")
            .map { it != "false" }
    }.collectAsState(initial = true)

    val isShuffleEnabled by remember(container) {
        container.repository.getSettingFlow("shuffle_enabled")
            .map { it == "true" }
    }.collectAsState(initial = false)

    var reducedMotion by remember(context) { mutableStateOf(isReducedMotionEnabled(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                reducedMotion = isReducedMotionEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    CompositionLocalProvider(
        LocalHapticsEnabled provides hapticsEnabled,
        LocalReducedMotion provides reducedMotion
    ) {
    NavDisplay(
        backStack = backStack,
        onBack = { popBackStackSafely(backStack) },
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
                (slideInHorizontally(DjMotion.decelTween(DjMotion.ScreenPushMs, false)) { it / 3 } +
                    fadeIn(DjMotion.quickTween(DjMotion.ScreenPushMs, false))) togetherWith
                    (slideOutHorizontally(DjMotion.decelTween(DjMotion.ScreenPushMs, false)) { -it / 5 } +
                        fadeOut(DjMotion.quickTween(DjMotion.ScreenPushMs, false)))
            }
        },
        popTransitionSpec = {
            if (reducedMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
                (slideInHorizontally(DjMotion.decelTween(DjMotion.ScreenPushMs, false)) { -it / 5 } +
                    fadeIn(DjMotion.quickTween(DjMotion.ScreenPushMs, false))) togetherWith
                    (slideOutHorizontally(DjMotion.decelTween(DjMotion.ScreenPushMs, false)) { it / 3 } +
                        fadeOut(DjMotion.quickTween(DjMotion.ScreenPushMs, false)))
            }
        },
        entryProvider = entryProvider {
            entry<HomeNavKey> {
                val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val bottomBarHeight = TabBarFadeHeight + TabBarRowHeight + navBarInset
                val density = LocalDensity.current
                val miniHeightDp = com.djlibandro.ui.components.adaptiveMiniPlayerHeightDp(density.fontScale, MiniPlayerHeight.value).dp
                var isPlayerExpanded by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BgBlack)
                ) {
                    Scaffold(
                        modifier = if (isPlayerExpanded) {
                            Modifier.clearAndSetSemantics { hideFromAccessibility() }
                        } else {
                            Modifier
                        },
                        bottomBar = {
                            AppBottomBar(
                                selectedTab = selectedTab,
                                onTabSelected = { selectedTab = it }
                            )
                        },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        containerColor = BgBlack
                    ) { innerPadding ->
                        val bottomPadding = listBottomPadding(
                            bottomBarHeight = innerPadding.calculateBottomPadding(),
                            hasTrack = hasTrack,
                            miniPlayerHeight = miniHeightDp
                        )
                        CompositionLocalProvider(
                            LocalListBottomInset provides bottomPadding
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(BgBlack)
                            ) {
                                Crossfade(
                                    targetState = selectedTab,
                                    animationSpec = DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion),
                                    label = "tab_crossfade"
                                ) { tab ->
                                    when (tab) {
                                        AppTab.INBOX -> InboxScreen(
                                            viewModel = inboxViewModel,
                                            onNavigateToSources = {
                                                backStack.add(SourcesNavKey)
                                            },
                                            listStates = inboxListStates
                                        )
                                        AppTab.QUEUE -> QueueScreen(
                                            viewModel = queueViewModel,
                                            listState = queueListState,
                                            onNavigateToCrates = {
                                                backStack.add(CratesNavKey)
                                            }
                                        )
                                        AppTab.LIBRARY -> LibraryScreen(
                                            viewModel = libraryViewModel,
                                            listState = libraryListState,
                                            onNavigateToLocalLibrary = {
                                                backStack.add(LocalLibraryNavKey)
                                            },
                                            onNavigateToSettings = {
                                                backStack.add(SettingsNavKey)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (playerState.currentTrack != null) {
                        val resources = LocalResources.current
                        ExpandablePlayer(
                            playerState = playerState,
                            onTogglePlayPause = { container.audioPreviewPlayer.togglePlayPause() },
                            onNextClick = { container.audioPreviewPlayer.playNext() },
                            onPreviousClick = { container.audioPreviewPlayer.playPrevious() },
                            onSeekTo = { posMs -> container.audioPreviewPlayer.seekTo(posMs) },
                            bottomBarHeight = bottomBarHeight,
                            downloadLinks = downloadLinks,
                            isShuffleEnabled = isShuffleEnabled,
                            onExpandedChange = { isPlayerExpanded = it },
                            onToggleShuffle = {
                                val nextState = !isShuffleEnabled
                                coroutineScope.launch {
                                    container.playbackController.toggleShuffleAsync(nextState)
                                    container.repository.setSetting("shuffle_enabled", if (nextState) "true" else "false")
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

                                val trackId = playerState.currentTrack?.id
                                if (trackId != null) {
                                    coroutineScope.launch {
                                        val fresh = container.repository.getTrackById(trackId)
                                        if (shouldMoveToQueueOnDownload(fresh?.state)) {
                                            inboxViewModel.moveToQueue(trackId)
                                            Toast.makeText(context, resources.getString(R.string.player_moved_to_queue), Toast.LENGTH_SHORT).show()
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
                        popBackStackSafely(backStack)
                    },
                    onNavigateToSettings = {
                        backStack.add(SettingsNavKey)
                    }
                )
            }

            entry<SettingsNavKey> {
                val pcViewModel: com.djlibandro.ui.settings.PcConnectionViewModel = viewModel(factory = factory)
                SettingsScreen(
                    repository = container.repository,
                    pcViewModel = pcViewModel,
                    onNavigateBack = {
                        popBackStackSafely(backStack)
                    },
                    onNavigateToDiagnostics = {
                        backStack.add(DiagnosticsNavKey)
                    }
                )
            }

            entry<DiagnosticsNavKey> {
                DiagnosticsScreen(
                    onNavigateBack = {
                        popBackStackSafely(backStack)
                    }
                )
            }

            entry<CratesNavKey> {
                CratesScreen(
                    viewModel = cratesViewModel,
                    onNavigateBack = {
                        popBackStackSafely(backStack)
                    },
                    onNavigateToDetail = { crateId ->
                        backStack.add(CrateDetailNavKey(crateId))
                    }
                )
            }

            entry<CrateDetailNavKey> { key ->
                CrateDetailScreen(
                    crateId = key.crateId,
                    viewModel = cratesViewModel,
                    onNavigateBack = {
                        popBackStackSafely(backStack)
                    }
                )
            }

            entry<LocalLibraryNavKey> {
                val localViewModel: com.djlibandro.ui.local.LocalLibraryViewModel = viewModel(factory = factory)
                com.djlibandro.ui.local.LocalLibraryScreen(
                    viewModel = localViewModel,
                    onNavigateBack = {
                        popBackStackSafely(backStack)
                    },
                    onNavigateToSoulseek = {
                        backStack.add(SoulseekNavKey())
                    }
                )
            }

            entry<SoulseekNavKey> { key ->
                val soulseekViewModel: com.djlibandro.ui.soulseek.SoulseekViewModel = viewModel(factory = factory)
                com.djlibandro.ui.soulseek.SoulseekScreen(
                    viewModel = soulseekViewModel,
                    initialQuery = key.initialQuery,
                    onNavigateBack = {
                        popBackStackSafely(backStack)
                    },
                    onNavigateToSettings = {
                        backStack.add(SettingsNavKey)
                    }
                )
            }
        }
    )
    }
}

/**
 * Pops the top entry only when more than one entry exists so Navigation3 NavDisplay
 * never crashes with IllegalArgumentException("NavDisplay backstack cannot be empty")
 * on rapid double-back or Monkey stress events.
 */
fun <T> popBackStackSafely(backStack: MutableList<T>): Boolean {
    if (backStack.size <= 1) return false
    backStack.removeLastOrNull()
    return true
}

/**
 * Pure function to calculate bottom padding for screen lists.
 * Formula: bottomBarHeight + (if hasTrack: MiniPlayerHeight + MiniPlayerGap - TabBarFadeHeight else 0.dp)
 * When bottomBar is 86.dp and a track is playing: 86.dp + (48.dp + 6.dp - 30.dp) = 86.dp + 24.dp = 110.dp.
 */
fun listBottomPadding(
    bottomBarHeight: Dp,
    hasTrack: Boolean,
    miniPlayerHeight: Dp = MiniPlayerHeight
): Dp {
    val extra = if (hasTrack) {
        miniPlayerHeight + MiniPlayerGap - TabBarFadeHeight
    } else {
        0.dp
    }
    return bottomBarHeight + extra
}

