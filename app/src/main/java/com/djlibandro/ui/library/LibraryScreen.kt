package com.djlibandro.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.djlibandro.ui.components.LocalListBottomInset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.ui.components.BackToTopButton
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.LargeTitle
import com.djlibandro.ui.components.LocalReducedMotion
import com.djlibandro.ui.components.NavBar
import com.djlibandro.ui.components.TrackListSkeleton
import com.djlibandro.ui.components.largeTitleCollapse
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.LargeTitleRowHeight
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    listState: LazyListState = rememberLazyListState(),
    onNavigateToLocalLibrary: () -> Unit = {},
    modifier: Modifier = Modifier,
    onNavigateToSettings: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val items = viewModel.pagedTracks.collectAsLazyPagingItems()
    val isTracksInitialLoading = items.loadState.refresh is LoadState.Loading && items.itemCount == 0
    val isTracksEmpty = items.loadState.refresh is LoadState.NotLoading && items.itemCount == 0
    val reducedMotion = LocalReducedMotion.current
    val crates by viewModel.crates.collectAsState()
    val crateTrackMap by viewModel.crateTrackMap.collectAsState()
    val crateTrackCounts by viewModel.crateTrackCounts.collectAsState()
    val selectedCrateId by viewModel.selectedCrateId.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val playbackStatus by remember(viewModel) {
        viewModel.playerState
            .map { it.currentTrack?.id to it.isPlaying }
            .distinctUntilChanged()
    }.collectAsState(initial = null to false)

    var isSearchExpanded by remember { mutableStateOf(false) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val titleHeightPx = with(density) { LargeTitleRowHeight.toPx() }
    val libraryTitleAlpha = remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else largeTitleCollapse(listState.firstVisibleItemScrollOffset.toFloat(), titleHeightPx)
        }
    }

    // Dialog States
    var showCreateCrateDialog by remember { mutableStateOf(false) }
    var crateToRename by remember { mutableStateOf<CrateEntity?>(null) }
    var crateToDelete by remember { mutableStateOf<CrateEntity?>(null) }
    var showManageCratesDialog by remember { mutableStateOf(false) }
    var trackForCrates by remember { mutableStateOf<TrackEntity?>(null) }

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
            // Header: Title, Search, and Sort in NavBar
            NavBar(
                title = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.tab_library),
                titleAlpha = { if (isTracksEmpty) 0f else libraryTitleAlpha.value },
                actions = {
                    // Local Library Button (Music/DJLIB, 24dp MusicRed, 48dp touch target)
                    IconButton(
                        onClick = onNavigateToLocalLibrary,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.local_library_title),
                            tint = MusicRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // A1: Settings (Library & PC) is one tap away from the library tab.
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.settings_open_desc),
                            tint = MusicRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Search Button (24dp MusicRed, 48dp touch target)
                    IconButton(
                        onClick = {
                            isSearchExpanded = !isSearchExpanded
                            if (!isSearchExpanded) viewModel.setSearchQuery("")
                        },
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isSearchExpanded) Icons.Outlined.Close else Icons.Outlined.Search,
                            contentDescription = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.library_search_desc),
                            tint = MusicRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Sort Order Button (24dp MusicRed, 48dp touch target)
                    Box {
                        IconButton(
                            onClick = { isSortMenuExpanded = true },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Sort,
                                contentDescription = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.library_sort_desc),
                                tint = MusicRed,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = isSortMenuExpanded,
                            onDismissRequest = { isSortMenuExpanded = false },
                            modifier = Modifier.background(SurfaceDark)
                        ) {
                            LibrarySortOrder.values().forEach { order ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = androidx.compose.ui.res.stringResource(order.labelRes),
                                            color = if (sortOrder == order) MusicRed else TextPrimary,
                                            fontWeight = if (sortOrder == order) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        viewModel.setSortOrder(order)
                                        isSortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            )

            // Track list or Empty state (Search box placed BELOW LargeTitle so title never jumps)
            val searchBox: @Composable () -> Unit = {
                AnimatedVisibility(visible = isSearchExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.setSearchQuery(it) },
                            placeholder = { Text(stringResource(R.string.library_search_tracks_placeholder), color = TextSecondary) },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Outlined.Search, contentDescription = null, tint = TextSecondary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.action_clear), tint = TextSecondary)
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MusicRed,
                                unfocusedBorderColor = SurfaceRaised,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = MusicRed
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (isTracksInitialLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    LargeTitle(title = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.tab_library))
                    searchBox()
                    CrateChipRow(
                        crates = crates,
                        selectedCrateId = selectedCrateId,
                        onSelectCrate = { viewModel.selectCrate(it) },
                        onCreateCrateClick = { showCreateCrateDialog = true },
                        onManageCratesClick = { showManageCratesDialog = true }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TrackListSkeleton(rowCount = 5)
                }
            } else if (isTracksEmpty) {
                val hasFilter = searchQuery.isNotBlank() || selectedCrateId != null
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    LargeTitle(title = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.tab_library))
                    searchBox()
                    CrateChipRow(
                        crates = crates,
                        selectedCrateId = selectedCrateId,
                        onSelectCrate = { viewModel.selectCrate(it) },
                        onCreateCrateClick = { showCreateCrateDialog = true },
                        onManageCratesClick = { showManageCratesDialog = true }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    EmptyState(
                        title = androidx.compose.ui.res.stringResource(
                            if (hasFilter) com.djlibandro.R.string.library_empty_filtered_title else com.djlibandro.R.string.library_empty_title
                        ),
                        subtitle = androidx.compose.ui.res.stringResource(
                            if (hasFilter) com.djlibandro.R.string.library_empty_filtered_subtitle else com.djlibandro.R.string.library_empty_subtitle
                        ),
                        icon = Icons.Outlined.LibraryMusic,
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = LocalListBottomInset.current)
                    )
                }
            } else {
                val showBackToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 10 } }
                val movedToInboxMsg = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.library_moved_to_inbox)
                val undoLabel = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.action_undo)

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
                            LargeTitle(title = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.tab_library))
                        }
                        item(key = "search_bar") {
                            searchBox()
                        }
                        item(key = "crate_chips") {
                            CrateChipRow(
                                crates = crates,
                                selectedCrateId = selectedCrateId,
                                onSelectCrate = { viewModel.selectCrate(it) },
                                onCreateCrateClick = { showCreateCrateDialog = true },
                                onManageCratesClick = { showManageCratesDialog = true }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        items(
                            count = items.itemCount,
                            key = items.itemKey { it.id },
                            contentType = items.itemContentType { "library_track_row" }
                        ) { i ->
                            val track = items[i] ?: return@items
                            val isCurrent = playbackStatus.first == track.id
                            val isPlaying = playbackStatus.second && isCurrent

                            LibraryTrackRow(
                                track = track,
                                isPlaying = isPlaying,
                                isActive = isCurrent,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = DjMotion.quickTween(DjMotion.ListFadeInMs, reducedMotion),
                                    fadeOutSpec = DjMotion.quickTween(DjMotion.ListFadeOutMs, reducedMotion),
                                    placementSpec = DjMotion.listPlacementSpring(reducedMotion)
                                ),
                                onPlayClick = { viewModel.playPreview(track) },
                                onAddToCrateClick = { trackForCrates = track },
                                onDeleteFromLibraryClick = {
                                    val trackId = track.id
                                    viewModel.deleteFromLibrary(trackId)
                                    coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = movedToInboxMsg,
                                            actionLabel = undoLabel,
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.undoDeleteFromLibrary(trackId)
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

    // Dialog: Create Crate
    if (showCreateCrateDialog) {
        CreateCrateDialog(
            onDismiss = { showCreateCrateDialog = false },
            onConfirm = { name ->
                viewModel.createCrate(name) { success, error ->
                    if (success) {
                        showCreateCrateDialog = false
                    } else if (error != null) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(error, duration = SnackbarDuration.Short)
                        }
                    }
                }
            }
        )
    }

    // Dialog: Rename Crate
    crateToRename?.let { crate ->
        RenameCrateDialog(
            initialName = crate.name,
            onDismiss = { crateToRename = null },
            onConfirm = { newName ->
                viewModel.renameCrate(crate.id, newName) { success, error ->
                    if (success) {
                        crateToRename = null
                    } else if (error != null) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(error, duration = SnackbarDuration.Short)
                        }
                    }
                }
            }
        )
    }

    // Dialog: Delete Crate
    crateToDelete?.let { crate ->
        DeleteCrateDialog(
            crateName = crate.name,
            trackCount = crateTrackCounts[crate.id],
            onDismiss = { crateToDelete = null },
            onConfirm = {
                viewModel.deleteCrate(crate.id)
                crateToDelete = null
            }
        )
    }

    // Dialog: Manage Crates
    if (showManageCratesDialog) {
        ManageCratesDialog(
            crates = crates,
            trackCounts = crateTrackCounts,
            onRenameClick = { crate -> crateToRename = crate },
            onDeleteClick = { crate -> crateToDelete = crate },
            onCreateNewClick = { showCreateCrateDialog = true },
            onDismiss = { showManageCratesDialog = false }
        )
    }

    // Dialog: Add to Crate
    trackForCrates?.let { track ->
        val assignedCrates = crateTrackMap[track.id]?.toSet() ?: emptySet()
        AddToCrateDialog(
            trackTitle = "${track.artist} — ${track.title}",
            crates = crates,
            assignedCrateIds = assignedCrates,
            onToggleCrate = { crateId, isAssigned ->
                viewModel.toggleTrackCrate(track.id, crateId, isAssigned)
            },
            onCreateNewCrate = { showCreateCrateDialog = true },
            onDismiss = { trackForCrates = null }
        )
    }

}
