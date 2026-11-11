// Adapted from Sim-Radio-SwiftUI MediaItemView.swift (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.queue

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.soundcloud.toThumbnailUrl
import com.djlibandro.ui.components.ArtworkView
import com.djlibandro.ui.components.AudioActivityIndicator
import com.djlibandro.ui.components.LinkDisplayState
import com.djlibandro.ui.components.LinkStatusInline
import com.djlibandro.ui.components.linkDisplayState
import com.djlibandro.ui.theme.ActionPillGap
import com.djlibandro.ui.theme.ActionPillWidth
import com.djlibandro.ui.theme.ActiveRowTint
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.HeaderPillHeight
import com.djlibandro.ui.theme.LinkAlive
import com.djlibandro.ui.theme.LinkCheckingMuted
import com.djlibandro.ui.theme.LinkDead
import com.djlibandro.ui.theme.LinkUnverified
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusArtworkMini
import com.djlibandro.ui.theme.RadiusPill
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

private val StatusAliveColor = LinkAlive
private val StatusDeadColor = LinkDead
private val StatusBlockedColor = LinkUnverified
private val StatusCheckingColor = LinkCheckingMuted

@Composable
fun QueueTrackRow(
    trackWithLinks: TrackWithLinks,
    isPlaying: Boolean,
    onPlayPreviewClick: () -> Unit,
    onDoneClick: () -> Unit,
    onNotDoneClick: () -> Unit,
    onDownloadLinkClick: (LinkEntity) -> Unit,
    onSocialLinkClick: (LinkEntity) -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = isPlaying,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSaveTags: ((TrackTags) -> Unit)? = null,
    onAddToCrateClick: (() -> Unit)? = null,
    crateCount: Int = 0
) {
    var isExpanded by remember(trackWithLinks.track.id) { mutableStateOf(false) }
    var actionTriggered by remember(trackWithLinks.track.id) { mutableStateOf(false) }
    var showTagSheet by remember(trackWithLinks.track.id) { mutableStateOf(false) }
    val track = trackWithLinks.track
    val downloadLinks = remember(trackWithLinks.links) {
        trackWithLinks.links.filter { it.category == "download" }
    }
    val socialLinks = remember(trackWithLinks.links) {
        trackWithLinks.links.filter { it.category == "social" }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val rowBg = if (isPressed) RowPressed else if (isActive) ActiveRowTint else Color.Transparent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBg)
    ) {
        // Main Row (Artwork, Info, Play Preview)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    isExpanded = !isExpanded
                    onExpandedChange?.invoke(isExpanded)
                }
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

            // Title, artist, inline link status
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = if (isActive) MusicRed else TextPrimary,
                    style = RowTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = track.artist,
                        style = RowSubtitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Text(
                        text = " · ",
                        style = RowSubtitle
                    )

                    LinkStatusInline(
                        links = downloadLinks,
                        isExpanded = isExpanded,
                        onClick = {
                            isExpanded = !isExpanded
                            onExpandedChange?.invoke(isExpanded)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                TagSummaryRow(
                    genre = track.tagGenre,
                    energy = track.tagEnergy,
                    vocal = track.tagVocal,
                    status = track.tagStatus,
                    onClick = { showTagSheet = true }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Play / Pause preview button (min 48dp touch target, plain 22dp icon)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(
                        role = Role.Button,
                        onClick = onPlayPreviewClick,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) stringResource(R.string.preview_pause) else stringResource(R.string.preview_play),
                    tint = if (isPlaying) MusicRed else TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Action Buttons Row: Done & Not Done (both SurfaceRaised background)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 76.dp, end = RowHorizontalPadding, top = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(ActionPillGap)
        ) {
            // Done Button (moves to Library, SurfaceRaised, MusicRed)
            Box(
                modifier = Modifier
                    .width(ActionPillWidth)
                    .height(HeaderPillHeight)
                    .clip(RadiusPill)
                    .background(SurfaceRaised)
                    .clickable(role = Role.Button, enabled = !actionTriggered) {
                        actionTriggered = true
                        onDoneClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = if (actionTriggered) MusicRed.copy(alpha = 0.5f) else MusicRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_done),
                        color = if (actionTriggered) MusicRed.copy(alpha = 0.5f) else MusicRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // Not Done Button (moves back to Inbox, SurfaceRaised, TextSecondary)
            Box(
                modifier = Modifier
                    .width(ActionPillWidth)
                    .height(HeaderPillHeight)
                    .clip(RadiusPill)
                    .background(SurfaceRaised)
                    .clickable(role = Role.Button, enabled = !actionTriggered) {
                        actionTriggered = true
                        onNotDoneClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inbox,
                        contentDescription = null,
                        tint = if (actionTriggered) TextSecondary.copy(alpha = 0.5f) else TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.queue_not_done),
                        color = if (actionTriggered) TextSecondary.copy(alpha = 0.5f) else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // Add to crate Button (without changing Done / Not done buttons)
            if (onAddToCrateClick != null) {
                Box(
                    modifier = Modifier
                        .height(HeaderPillHeight)
                        .clip(RadiusPill)
                        .background(SurfaceRaised)
                        .clickable(role = Role.Button) {
                            onAddToCrateClick()
                        }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = stringResource(R.string.action_add_to_crate),
                            tint = if (crateCount > 0) MusicRed else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )

                        if (crateCount > 0) {
                            Text(
                                text = "$crateCount",
                                color = MusicRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Expandable mirror links dropdown
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceDark)
                    .padding(12.dp)
            ) {
                if (downloadLinks.isEmpty() && socialLinks.isEmpty()) {
                    Text(
                        text = stringResource(R.string.track_no_links),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                // Download Links section
                if (downloadLinks.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.track_download_mirrors_header),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    downloadLinks.forEach { link ->
                        QueueLinkItem(
                            link = link,
                            onClick = { onDownloadLinkClick(link) }
                        )
                    }
                }

                // Social Links section (Other Links)
                if (socialLinks.isNotEmpty()) {
                    if (downloadLinks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = SurfaceRaised, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = stringResource(R.string.track_other_links_header),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    socialLinks.forEach { link ->
                        QueueSocialItem(
                            link = link,
                            onClick = { onSocialLinkClick(link) }
                        )
                    }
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

@Composable
private fun QueueLinkItem(
    link: LinkEntity,
    onClick: () -> Unit
) {
    val isDead = link.status == "dead"
    val kindLabel = when (link.kind) {
        "download_button" -> stringResource(R.string.links_kind_download_button)
        "buy_link" -> stringResource(R.string.links_kind_buy_link)
        else -> stringResource(R.string.links_kind_description)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .sizeIn(minHeight = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = link.host,
                color = if (isDead) StatusDeadColor else TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (isDead) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = kindLabel,
                color = TextSecondary,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            val nowMs = remember(link.id, link.checkedAt) { System.currentTimeMillis() }
            val displayState = linkDisplayState(link.status, link.checkedAt, nowMs)
            val (statusTextRes, statusColor) = when (displayState) {
                LinkDisplayState.ALIVE -> Pair(R.string.links_alive, StatusAliveColor)
                LinkDisplayState.DEAD -> Pair(R.string.links_dead, StatusDeadColor)
                LinkDisplayState.CHECKING -> Pair(R.string.links_checking, StatusCheckingColor)
                LinkDisplayState.UNVERIFIED -> {
                    val resId = if (link.status == "blocked" || link.status == "error") {
                        R.string.links_cant_verify
                    } else {
                        R.string.links_unverified
                    }
                    Pair(resId, StatusBlockedColor)
                }
            }

            Text(
                text = stringResource(statusTextRes),
                color = statusColor,
                fontSize = 12.sp,
                fontWeight = if (displayState == LinkDisplayState.ALIVE) FontWeight.SemiBold else FontWeight.Normal,
                textDecoration = if (isDead) TextDecoration.LineThrough else TextDecoration.None
            )

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = stringResource(R.string.links_open_in_browser),
                tint = if (isDead) StatusDeadColor else MusicRed,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun QueueSocialItem(
    link: LinkEntity,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .sizeIn(minHeight = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = link.host,
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
            contentDescription = stringResource(R.string.links_open_social),
            tint = TextSecondary,
            modifier = Modifier.size(13.dp)
        )
    }
}
