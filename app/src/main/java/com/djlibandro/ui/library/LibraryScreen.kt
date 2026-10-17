package com.djlibandro.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.LibraryMusic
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.ui.components.BackToTopButton
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.HeaderPillHeight
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.ScreenHeaderHeight
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val tracks by viewModel.tracks.collectAsState()
    val crates by viewModel.crates.collectAsState()
    val crateTrackMap by viewModel.crateTrackMap.collectAsState()
    val crateTrackCounts by viewModel.crateTrackCounts.collectAsState()
    val selectedCrateId by viewModel.selectedCrateId.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val playerState by viewModel.playerState.collectAsState()

    var isSearchExpanded by remember { mutableStateOf(false) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    // Dialog States
    var showCreateCrateDialog by remember { mutableStateOf(false) }
    var crateToRename by remember { mutableStateOf<CrateEntity?>(null) }
    var crateToDelete by remember { mutableStateOf<CrateEntity?>(null) }
    var showManageCratesDialog by remember { mutableStateOf(false) }
    var trackForCrates by remember { mutableStateOf<TrackEntity?>(null) }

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
            // Header: Title, Search, and Sort
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ScreenHeaderHeight)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Library",
                    color = TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Search Button
                    IconButton(
                        onClick = {
                            isSearchExpanded = !isSearchExpanded
                            if (!isSearchExpanded) viewModel.setSearchQuery("")
                        },
                        modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                    ) {
                        Icon(
                            imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search",
                            tint = if (searchQuery.isNotEmpty()) MusicRed else TextPrimary
                        )
                    }

                    // Sort Order Pill
                    Box {
                        Box(
                            modifier = Modifier
                                .height(HeaderPillHeight)
                                .clip(RadiusPill)
                                .background(SurfaceRaised)
                                .clickable { isSortMenuExpanded = true }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Sort,
                                    contentDescription = null,
                                    tint = MusicRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = sortOrder.label,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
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
                                            text = order.label,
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
            }

            // Search Bar (Expanded)
            AnimatedVisibility(visible = isSearchExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Search by title or artist…", color = TextSecondary) },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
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

            // Crate Filter Chips
            CrateChipRow(
                crates = crates,
                selectedCrateId = selectedCrateId,
                onSelectCrate = { viewModel.selectCrate(it) },
                onCreateCrateClick = { showCreateCrateDialog = true },
                onManageCratesClick = { showManageCratesDialog = true }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Track list or Empty state
            if (tracks.isEmpty()) {
                val hasFilter = searchQuery.isNotBlank() || selectedCrateId != null
                EmptyState(
                    title = if (hasFilter) "No matching tracks" else "Library is empty",
                    subtitle = if (hasFilter) {
                        "No tracks match your current filter or search query."
                    } else {
                        "Mark tracks as Done in Queue to add them to your library."
                    },
                    icon = Icons.Outlined.LibraryMusic,
                    modifier = Modifier.weight(1f)
                )
            } else {
                val listState = rememberLazyListState()
                val showBackToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 10 } }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = tracks,
                            key = { it.id },
                            contentType = { "library_track_row" }
                        ) { track ->
                            val isCurrent = playerState.currentTrack?.id == track.id
                            val isPlaying = playerState.isPlaying && isCurrent

                            LibraryTrackRow(
                                track = track,
                                isPlaying = isPlaying,
                                isActive = isCurrent,
                                onPlayClick = { viewModel.playPreview(track) },
                                onAddToCrateClick = { trackForCrates = track },
                                onDeleteFromLibraryClick = {
                                    val trackId = track.id
                                    viewModel.deleteFromLibrary(trackId)
                                    coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Moved to Inbox",
                                            actionLabel = "Undo",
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
                            .padding(bottom = 12.dp)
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
