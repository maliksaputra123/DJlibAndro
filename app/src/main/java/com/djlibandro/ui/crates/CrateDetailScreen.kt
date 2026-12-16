package com.djlibandro.ui.crates

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.djlibandro.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.crate.DjCrateExporter
import com.djlibandro.data.db.entity.DownloadCrateEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.ui.components.ArtworkView
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.LocalHapticsEnabled
import com.djlibandro.ui.components.NavBar
import com.djlibandro.ui.mytag.MyTagSheet
import com.djlibandro.ui.mytag.TagSummaryRow
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.HeaderPillHeight
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.RowArtworkGap
import com.djlibandro.ui.theme.RowArtworkRadius
import com.djlibandro.ui.theme.RowArtworkSize
import com.djlibandro.ui.theme.RowHorizontalPadding
import com.djlibandro.ui.theme.RowSubtitle
import com.djlibandro.ui.theme.RowTitle
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun CrateDetailScreen(
    crateId: Long,
    viewModel: CratesViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val coroutineScope = rememberCoroutineScope()
    val hapticsEnabled = LocalHapticsEnabled.current
    val haptic = LocalHapticFeedback.current

    var crateEntity by remember { mutableStateOf<DownloadCrateEntity?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var taggingTrack by remember { mutableStateOf<TrackEntity?>(null) }

    val tracksWithLinks by viewModel.getTracksForCrate(crateId).collectAsState(initial = emptyList())

    LaunchedEffect(crateId) {
        crateEntity = viewModel.getCrateById(crateId)
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val result = viewModel.exportCrate(context, uri, crateId)
                if (result.isSuccess) {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    val count = result.getOrDefault(0)
                    Toast.makeText(context, resources.getString(R.string.toast_exported_tracks, count), Toast.LENGTH_SHORT).show()
                } else {
                    val unknownErr = resources.getString(R.string.error_unknown)
                    Toast.makeText(
                        context,
                        resources.getString(R.string.toast_export_failed, result.exceptionOrNull()?.message ?: unknownErr),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    Scaffold(
        containerColor = BgBlack,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavBar(
                title = crateEntity?.name ?: stringResource(R.string.crate_default_title),
                navigationIcon = {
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
                },
                actions = {
                    IconButton(
                        onClick = { showDeleteConfirmDialog = true },
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.crates_delete_crate_desc),
                            tint = MusicRed
                        )
                    }
                }
            )

            // Action Row: Export Button & Track Count
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = androidx.compose.ui.res.pluralStringResource(
                        R.plurals.track_count,
                        tracksWithLinks.size,
                        tracksWithLinks.size
                    ),
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (tracksWithLinks.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RadiusPill)
                                .background(SurfaceRaised)
                                .clickable(role = Role.Button) {
                                    viewModel.playShuffle(tracksWithLinks.map { it.track })
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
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
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Export Button (SurfaceRaised capsule)
                    Box(
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RadiusPill)
                            .background(if (tracksWithLinks.isEmpty()) SurfaceRaised.copy(alpha = 0.5f) else SurfaceRaised)
                            .clickable(
                                role = Role.Button,
                                enabled = tracksWithLinks.isNotEmpty()
                            ) {
                                val baseName = crateEntity?.name ?: resources.getString(R.string.crate_default_title)
                                val fileName = DjCrateExporter.generateFileName(baseName)
                                exportLauncher.launch(fileName)
                            }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileDownload,
                                contentDescription = null,
                                tint = if (tracksWithLinks.isEmpty()) TextSecondary.copy(alpha = 0.5f) else MusicRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_export),
                                color = if (tracksWithLinks.isEmpty()) TextSecondary.copy(alpha = 0.5f) else MusicRed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                color = Hairline,
                thickness = HairlineThickness
            )

            if (tracksWithLinks.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.crate_detail_empty_title),
                    subtitle = stringResource(R.string.crate_detail_empty_subtitle),
                    icon = Icons.Outlined.FolderOpen,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = tracksWithLinks,
                        key = { it.track.id }
                    ) { trackWithLinks ->
                        val track = trackWithLinks.track
                        Row(
                            modifier = Modifier
                                 .fillMaxWidth()
                                 .clickable {
                                     viewModel.playTrack(track, tracksWithLinks.map { it.track })
                                 }
                                 .padding(horizontal = RowHorizontalPadding, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ArtworkView(
                                artworkUrl = track.artworkUrl,
                                size = RowArtworkSize,
                                cornerRadius = RowArtworkRadius
                            )

                            Spacer(modifier = Modifier.width(RowArtworkGap))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = track.title,
                                    style = RowTitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = track.artist,
                                    style = RowSubtitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                TagSummaryRow(
                                    genre = track.tagGenre,
                                    energy = track.tagEnergy,
                                    vocal = track.tagVocal,
                                    status = track.tagStatus,
                                    onClick = { taggingTrack = track }
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    viewModel.removeTrackFromCrate(crateId, track.id)
                                },
                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.crates_remove_track_desc),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        HorizontalDivider(
                            color = Hairline,
                            thickness = HairlineThickness,
                            modifier = Modifier.padding(start = 76.dp)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.crates_delete_crate),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.crates_delete_confirm),
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        viewModel.deleteCrate(crateId) {
                            onNavigateBack()
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = MusicRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = TextSecondary)
                }
            },
            containerColor = SurfaceDark
        )
    }

    val trackForTagging = taggingTrack
    if (trackForTagging != null) {
        MyTagSheet(
            track = trackForTagging,
            onDismiss = { taggingTrack = null },
            onSave = { newTags ->
                viewModel.saveTags(trackForTagging.id, newTags)
                taggingTrack = null
            }
        )
    }
}
