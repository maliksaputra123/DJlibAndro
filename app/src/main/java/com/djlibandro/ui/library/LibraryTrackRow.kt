// Adapted from Sim-Radio-SwiftUI MediaItemView.swift (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.djlibandro.R
import com.djlibandro.DjLibAndroApplication
import com.djlibandro.mytag.TrackTags
import com.djlibandro.ui.mytag.MyTagSheet
import com.djlibandro.ui.mytag.TagSummaryRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.soundcloud.toThumbnailUrl
import com.djlibandro.ui.components.ArtworkView
import com.djlibandro.ui.components.AudioActivityIndicator
import com.djlibandro.ui.theme.ActiveRowTint
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusArtworkMini
import com.djlibandro.ui.theme.RowArtworkGap
import com.djlibandro.ui.theme.RowArtworkRadius
import com.djlibandro.ui.theme.RowArtworkSize
import com.djlibandro.ui.theme.RowHorizontalPadding
import com.djlibandro.ui.theme.RowPressed
import com.djlibandro.ui.theme.RowSubtitle
import com.djlibandro.ui.theme.RowTitle
import com.djlibandro.ui.theme.RowVerticalPadding
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import com.djlibandro.ui.theme.TextTertiary

@Composable
fun LibraryTrackRow(
    track: TrackEntity,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onAddToCrateClick: () -> Unit,
    onDeleteFromLibraryClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = isPlaying,
    onSaveTags: ((TrackTags) -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showTagSheet by remember(track.id) { mutableStateOf(false) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val rowBg = if (isPressed) RowPressed else if (isActive) ActiveRowTint else Color.Transparent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onPlayClick
                )
                .padding(horizontal = RowHorizontalPadding, vertical = RowVerticalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork thumbnail 48x48 radius 6 with AudioActivityIndicator when active
            ArtworkView(
                artworkUrl = track.artworkUrl?.toThumbnailUrl(),
                size = RowArtworkSize,
                cornerRadius = RowArtworkRadius,
                contentDescription = track.title
            ) {
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AudioActivityIndicator(isPlaying = isPlaying)
                    }
                }
            }

            Spacer(modifier = Modifier.width(RowArtworkGap))

            // Title & Artist
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = if (isActive) MusicRed else TextPrimary,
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
                    onClick = { showTagSheet = true }
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Play / Pause button (plain 22dp icon, min 48dp touch area)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(
                        role = Role.Button,
                        onClick = onPlayClick,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = androidx.compose.ui.res.stringResource(
                        if (isPlaying) com.djlibandro.R.string.player_pause else com.djlibandro.R.string.player_play
                    ),
                    tint = if (isPlaying) MusicRed else TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            // 3-dot overflow menu
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.track_options_desc),
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(SurfaceDark)
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_add_to_crate), color = TextPrimary) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Folder, contentDescription = null, tint = TextPrimary)
                        },
                        onClick = {
                            menuExpanded = false
                            onAddToCrateClick()
                        }
                    )

                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_delete_from_library), color = MusicRed) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Delete, contentDescription = null, tint = MusicRed)
                        },
                        onClick = {
                            menuExpanded = false
                            onDeleteFromLibraryClick()
                        }
                    )
                }
            }
        }

        HorizontalDivider(
            color = Hairline,
            thickness = HairlineThickness,
            modifier = Modifier.padding(start = 76.dp)
        )
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    if (showTagSheet) {
        MyTagSheet(
            track = track,
            onDismiss = { showTagSheet = false },
            onSave = { newTags ->
                showTagSheet = false
                if (onSaveTags != null) {
                    onSaveTags(newTags)
                } else {
                    val app = context.applicationContext as? DjLibAndroApplication
                    val repo = app?.container?.repository
                    if (repo != null) {
                        coroutineScope.launch(Dispatchers.IO) {
                            repo.updateTags(track.id, newTags)
                        }
                    }
                }
            }
        )
    }
}
