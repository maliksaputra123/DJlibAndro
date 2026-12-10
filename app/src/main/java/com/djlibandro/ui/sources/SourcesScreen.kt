package com.djlibandro.ui.sources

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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.crash.CrashLogger
import com.djlibandro.data.db.entity.SourceEntity
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.SegmentedControl
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusMd
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SourcesScreen(
    viewModel: SourcesViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sources by viewModel.sources.collectAsState()
    val isResolving by viewModel.isResolving.collectAsState()
    val resolvedData by viewModel.resolvedData.collectAsState()
    val resolveError by viewModel.resolveError.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var sourceToDelete by remember { mutableStateOf<SourceEntity?>(null) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var hasCrashLog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        hasCrashLog = withContext(Dispatchers.IO) { CrashLogger.readCrashLog(context) != null }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = TextPrimary
                    )
                }

                Text(
                    text = stringResource(R.string.sources_title),
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.action_settings),
                        tint = TextPrimary
                    )
                }

                // Add source pill button
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RadiusPill)
                        .background(MusicRed)
                        .clickable(role = Role.Button) {
                            viewModel.clearDialogState()
                            showAddDialog = true
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .sizeIn(minHeight = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_add),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (sources.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.sources_empty_title),
                subtitle = stringResource(R.string.sources_empty_desc),
                icon = Icons.Outlined.ManageAccounts,
                actionText = stringResource(R.string.sources_add_source),
                onActionClick = {
                    viewModel.clearDialogState()
                    showAddDialog = true
                },
                modifier = Modifier.weight(1f)
            )

        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(
                    items = sources,
                    key = { it.source.id }
                ) { sourceWithCount ->
                    SourceItemRow(
                        sourceWithCount = sourceWithCount,
                        onToggleActive = { viewModel.toggleSourceActive(sourceWithCount.source) },
                        onDelete = { sourceToDelete = sourceWithCount.source }
                    )
                }
            }
        }

        if (hasCrashLog) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) {
                        scope.launch {
                            val text = withContext(Dispatchers.IO) { CrashLogger.readCrashLog(context) }
                            if (text != null) {
                                clipboardManager.setText(AnnotatedString(text))
                                withContext(Dispatchers.IO) { CrashLogger.clearCrashLog(context) }
                                hasCrashLog = false
                            }
                        }
                    }
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.sources_copy_crash_log),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }

    if (showAddDialog) {
        AddSourceDialog(
            isResolving = isResolving,
            resolvedData = resolvedData,
            resolveError = resolveError,
            onResolveUrl = { url -> viewModel.resolveUrl(url) },
            onSaveSource = { scId, kind, title, url ->
                viewModel.saveSource(scId, kind, title, url)
                showAddDialog = false
            },
            onDismiss = {
                viewModel.clearDialogState()
                showAddDialog = false
            }
        )
    }

    if (sourceToDelete != null) {
        val target = sourceToDelete!!
        AlertDialog(
            onDismissRequest = { sourceToDelete = null },
            shape = RadiusMd,
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = stringResource(R.string.sources_delete_source),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.sources_delete_confirm),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSource(target.id)
                        sourceToDelete = null
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = MusicRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { sourceToDelete = null }) {
                    Text(stringResource(R.string.action_cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SourceItemRow(
    sourceWithCount: SourceWithCount,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    val source = sourceWithCount.source
    val neverLabel = stringResource(R.string.sources_scan_never)
    val formattedDate = remember(source.lastScanAt, neverLabel) {
        source.lastScanAt?.let {
            val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.US)
            sdf.format(Date(it))
        } ?: neverLabel
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgBlack)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = source.title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RadiusPill)
                            .background(SurfaceRaised)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = source.kind.replaceFirstChar { it.uppercase() },
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val trackCountText = androidx.compose.ui.res.pluralStringResource(
                        R.plurals.track_count,
                        sourceWithCount.trackCount,
                        sourceWithCount.trackCount
                    )
                    Text(
                        text = stringResource(R.string.sources_scan_format, trackCountText, formattedDate),
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = source.active,
                    onCheckedChange = { onToggleActive() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextPrimary,
                        checkedTrackColor = MusicRed,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = SurfaceRaised
                    )
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.sources_delete_source),
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )

                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = SurfaceDark, thickness = 0.5.dp)
    }
}

@Composable
private fun AddSourceDialog(
    isResolving: Boolean,
    resolvedData: com.djlibandro.data.soundcloud.SoundCloudResolveDto?,
    resolveError: String?,
    onResolveUrl: (String) -> Unit,
    onSaveSource: (scId: Long, kind: String, title: String, url: String) -> Unit,
    onDismiss: () -> Unit
) {
    var inputUrl by remember { mutableStateOf("") }
    var selectedUserKindIndex by remember { mutableIntStateOf(0) }
    val userKindKeys = listOf("likes", "reposts", "tracks")
    val userKindOptions = listOf(
        stringResource(R.string.sources_kind_likes),
        stringResource(R.string.sources_kind_reposts),
        stringResource(R.string.sources_kind_tracks)
    )
    val unknownLabel = stringResource(R.string.sources_unknown)
    val defaultPlaylistTitle = stringResource(R.string.inbox_playlist_label)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.djlibandro.ui.theme.RadiusMd,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = stringResource(R.string.sources_add_dialog_title),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.sources_add_dialog_prompt),
                    color = TextSecondary,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = inputUrl,
                    onValueChange = { inputUrl = it },
                    placeholder = { Text(stringResource(R.string.sources_url_example), color = TextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = MusicRed,
                        unfocusedBorderColor = SurfaceRaised,
                        cursorColor = MusicRed
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.sources_example_caption),
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Resolve button
                Box(
                    modifier = Modifier
                        .clip(RadiusPill)
                        .background(if (isResolving) SurfaceRaised else MusicRed)
                        .clickable(role = Role.Button, enabled = !isResolving && inputUrl.isNotBlank()) {
                            onResolveUrl(inputUrl)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .align(Alignment.End),
                    contentAlignment = Alignment.Center
                ) {
                    if (isResolving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = TextPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.action_resolve),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (resolveError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = resolveError,
                        color = MusicRed,
                        fontSize = 12.sp
                    )
                }

                if (resolvedData != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SurfaceRaised, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    val name = resolvedData.username ?: resolvedData.title ?: unknownLabel
                    Text(
                        text = stringResource(R.string.sources_resolved_summary, name, resolvedData.kind),
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (resolvedData.kind == "user") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.sources_choose_type),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SegmentedControl(
                            items = userKindOptions,
                            selectedIndex = selectedUserKindIndex,
                            onItemSelected = { selectedUserKindIndex = it }
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (resolvedData != null) {
                TextButton(
                    onClick = {
                        val kind = if (resolvedData.kind == "user") {
                            userKindKeys[selectedUserKindIndex]
                        } else {
                            "playlist"
                        }
                        val title = if (resolvedData.kind == "user") {
                            "${resolvedData.username}'s ${userKindOptions[selectedUserKindIndex]}"
                        } else {
                            resolvedData.title ?: defaultPlaylistTitle
                        }
                        onSaveSource(
                            resolvedData.id,
                            kind,
                            title,
                            inputUrl.trim()
                        )
                    }
                ) {
                    Text(stringResource(R.string.action_save_source), color = MusicRed, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = TextSecondary)
            }
        }
    )
}
