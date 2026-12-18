package com.djlibandro.ui.local

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.filled.LocalOffer as FilledLocalOffer
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.djlibandro.R
import com.djlibandro.data.db.entity.LocalTrackEntity
import com.djlibandro.ui.components.AppleMusicButton
import com.djlibandro.ui.components.AudioActivityIndicator
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.LocalListBottomInset
import com.djlibandro.ui.components.NavBar
import com.djlibandro.ui.mytag.MyTagSheet
import com.djlibandro.ui.theme.ArtworkBackground
import com.djlibandro.ui.theme.ChevronMuted
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusArtworkMini
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import com.djlibandro.ui.theme.TextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalLibraryScreen(
    viewModel: LocalLibraryViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSoulseek: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tracks by viewModel.tracks.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val playerState by viewModel.playerState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var trackForMyTag by remember { mutableStateOf<LocalTrackEntity?>(null) }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            viewModel.scanLocalLibrary()
        }
    }

    LaunchedEffect(hasAudioPermission) {
        if (hasAudioPermission) viewModel.refreshDownloads()
    }

    LaunchedEffect(uiState.statusMessage, uiState.errorMessage) {
        val msg = uiState.errorMessage ?: uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = LocalListBottomInset.current)
            )
        },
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
                title = stringResource(R.string.local_library_title),
                titleAlpha = { 1f },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MusicRed
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            isSearchExpanded = !isSearchExpanded
                            if (!isSearchExpanded) viewModel.setSearchQuery("")
                        },
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isSearchExpanded) Icons.Outlined.Close else Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.library_search_desc),
                            tint = MusicRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = { showAddSheet = true },
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = stringResource(R.string.local_library_add_desc),
                            tint = MusicRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            )

            if (isSearchExpanded) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text(stringResource(R.string.local_library_search_hint), color = TextTertiary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = MusicRed,
                        unfocusedBorderColor = Hairline,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            // Library summary: friendly folder name + song count, rescan beside it.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pluralStringResource(
                        R.plurals.local_library_summary,
                        tracks.size,
                        tracks.size,
                        friendlyFolder(uiState.libraryPathLabel)
                    ),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (uiState.isScanning) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            color = MusicRed,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = {
                            if (hasAudioPermission) viewModel.scanLocalLibrary()
                            else permissionLauncher.launch(audioPermission)
                        },
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.local_library_scan_desc),
                            tint = MusicRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Soulseek gets a labeled entry instead of a bare cloud icon (audit A6).
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceDark)
                    .clickable(role = Role.Button, onClick = onNavigateToSoulseek)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudDownload,
                    contentDescription = null,
                    tint = MusicRed,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.local_soulseek_entry_title),
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = stringResource(R.string.local_soulseek_entry_desc),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = ChevronMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(4.dp))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
                Text(
                    text = stringResource(R.string.local_library_manage_storage_cta),
                    color = MusicRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            if (uiState.newDownloads.isNotEmpty()) {
                val count = uiState.newDownloads.size
                Text(
                    text = if (uiState.isImportingDownloads) {
                        stringResource(R.string.local_downloads_importing)
                    } else {
                        pluralStringResource(R.plurals.local_downloads_found, count, count)
                    },
                    color = MusicRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !uiState.isImportingDownloads) {
                            viewModel.importNewDownloads(context.contentResolver)
                        }
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            when {
                !hasAudioPermission -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        EmptyState(
                            icon = Icons.Outlined.FolderOpen,
                            title = stringResource(R.string.local_library_permission_title),
                            subtitle = stringResource(R.string.local_library_permission_subtitle)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        AppleMusicButton(
                            text = stringResource(R.string.local_library_grant_access),
                            onClick = { permissionLauncher.launch(audioPermission) }
                        )
                    }
                }
                uiState.isScanning && tracks.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MusicRed)
                    }
                }
                tracks.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        EmptyState(
                            icon = Icons.Outlined.AudioFile,
                            title = stringResource(R.string.local_library_empty_title),
                            subtitle = stringResource(R.string.local_library_empty_subtitle)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppleMusicButton(
                                text = stringResource(R.string.local_library_scan_button),
                                onClick = { viewModel.scanLocalLibrary() }
                            )
                            AppleMusicButton(
                                text = stringResource(R.string.local_library_add_button),
                                onClick = { showAddSheet = true }
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = LocalListBottomInset.current + 24.dp)
                    ) {
                        items(tracks, key = { it.id }) { track ->
                            val isCurrent = playerState.currentTrack?.id == -track.id.coerceAtLeast(1L)
                            LocalTrackRow(
                                track = track,
                                isPlaying = isCurrent && playerState.isPlaying,
                                onPlayClick = { viewModel.playLocalTrack(track) },
                                onTagClick = { trackForMyTag = track }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 80.dp),
                                thickness = HairlineThickness,
                                color = Hairline
                            )
                        }
                    }
                }
            }
        }
    }

    trackForMyTag?.let { selected ->
        MyTagSheet(
            track = selected.toPlaybackTrackEntity(),
            onDismiss = { trackForMyTag = null },
            onSave = { tags ->
                viewModel.saveMyTags(selected, tags)
                trackForMyTag = null
            }
        )
    }

    if (showAddSheet) {
        AddTrackSheet(
            onDismiss = { showAddSheet = false },
            onImportFile = { uri, fileName, artist, title, mix ->
                viewModel.importAudioFile(
                    contentResolver = context.contentResolver,
                    uri = uri,
                    fileName = fileName,
                    artist = artist,
                    title = title,
                    mix = mix
                )
                showAddSheet = false
            },
            onAddSoundCloudLink = { url ->
                viewModel.addSoundCloudLink(url)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun LocalTrackRow(
    track: LocalTrackEntity,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onTagClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(RadiusArtworkMini))
                .background(ArtworkBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            if (isPlaying) {
                AudioActivityIndicator(isPlaying = true)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = TextPrimary,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = TextTertiary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val tagSummary = listOfNotNull(
                track.tagGenre?.takeIf { it.isNotBlank() },
                track.tagEnergy?.takeIf { it.isNotBlank() },
                track.tagVocal?.takeIf { it.isNotBlank() },
                track.tagStatus.takeIf { it.isNotBlank() && it != "Untested" }
            ).joinToString(" · ")
            if (tagSummary.isNotEmpty()) {
                Text(
                    text = tagSummary,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        IconButton(
            onClick = onTagClick,
            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Icon(
                imageVector = if (track.tagGenre.isNullOrBlank()) Icons.Outlined.LocalOffer else Icons.Filled.FilledLocalOffer,
                contentDescription = stringResource(R.string.mytag_add_tags),
                tint = if (track.tagGenre.isNullOrBlank()) TextSecondary else TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTrackSheet(
    onDismiss: () -> Unit,
    onImportFile: (uri: Uri, fileName: String, artist: String, title: String, mix: String) -> Unit,
    onAddSoundCloudLink: (url: String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var mix by remember { mutableStateOf("") }
    var soundCloudUrl by remember { mutableStateOf("") }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            selectedFileName = queryDisplayName(context.contentResolver, uri) ?: "track.mp3"
            val stem = selectedFileName.substringBeforeLast('.')
            val parts = stem.split(" - ", limit = 2)
            if (parts.size == 2) {
                artist = parts[0].trim()
                title = parts[1].trim()
            } else {
                title = stem.trim()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceRaised
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.local_add_track_title),
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )

            AppleMusicButton(
                text = if (selectedFileName.isEmpty()) {
                    stringResource(R.string.local_add_pick_audio)
                } else {
                    selectedFileName
                },
                onClick = { openDocLauncher.launch(arrayOf("audio/*")) },
                modifier = Modifier.fillMaxWidth()
            )

            if (selectedUri != null) {
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text(stringResource(R.string.local_add_artist_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.local_add_title_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mix,
                    onValueChange = { mix = it },
                    label = { Text(stringResource(R.string.local_add_mix_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                AppleMusicButton(
                    text = stringResource(R.string.local_add_copy_to_library),
                    onClick = {
                        selectedUri?.let { uri ->
                            onImportFile(uri, selectedFileName, artist, title, mix)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HorizontalDivider(thickness = HairlineThickness, color = Hairline)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Link,
                    contentDescription = null,
                    tint = MusicRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.local_add_sc_section),
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            OutlinedTextField(
                value = soundCloudUrl,
                onValueChange = { soundCloudUrl = it },
                placeholder = { Text("https://soundcloud.com/...", color = TextTertiary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            AppleMusicButton(
                text = stringResource(R.string.local_add_save_sc_link),
                onClick = { onAddSoundCloudLink(soundCloudUrl) },
                enabled = soundCloudUrl.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private fun queryDisplayName(resolver: android.content.ContentResolver, uri: Uri): String? {
    var cursor: Cursor? = null
    return try {
        cursor = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        if (cursor != null && cursor.moveToFirst()) {
            cursor.getString(0)
        } else null
    } catch (_: Exception) {
        null
    } finally {
        cursor?.close()
    }
}

/** "/storage/emulated/0/Music/DJLIB" -> "Music/DJLIB": storage roots mean nothing to the user. */
internal fun friendlyFolder(path: String): String =
    path.replace('\\', '/').substringAfter("/storage/emulated/0/").substringAfter("/sdcard/").trim('/')
        .ifBlank { path }
