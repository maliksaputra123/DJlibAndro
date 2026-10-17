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
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.djlibandro.ui.theme.ActionPillGap
import com.djlibandro.ui.theme.ActionPillWidth
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HeaderPillHeight
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusArtworkMini
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.RowPressed
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import com.djlibandro.ui.theme.TextTertiary

private val StatusAliveColor = Color(0xFF30D158)
private val StatusDeadColor = Color(0xFF636366)
private val StatusBlockedColor = Color(0xFF8E8E93)
private val StatusCheckingColor = Color(0xFF86868B)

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
    onExpandedChange: ((Boolean) -> Unit)? = null
) {
    var isExpanded by remember(trackWithLinks.track.id) { mutableStateOf(false) }
    var actionTriggered by remember(trackWithLinks.track.id) { mutableStateOf(false) }
    val track = trackWithLinks.track
    val downloadLinks = remember(trackWithLinks.links) {
        trackWithLinks.links.filter { it.category == "download" }
    }
    val socialLinks = remember(trackWithLinks.links) {
        trackWithLinks.links.filter { it.category == "social" }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val rowBg = if (isPressed) RowPressed else BgBlack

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
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    isExpanded = !isExpanded
                    onExpandedChange?.invoke(isExpanded)
                }
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork thumbnail 48x48 radius 5 with AudioActivityIndicator when active
            ArtworkView(
                artworkUrl = track.artworkUrl?.toThumbnailUrl(),
                size = 48.dp,
                cornerRadius = RadiusArtworkMini,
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

            Spacer(modifier = Modifier.width(12.dp))

            // Title, artist, badge
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = track.artist,
                    color = TextTertiary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                LinkSummaryBadge(downloadLinks)
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Play / Pause preview button (min 48dp touch target)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onPlayPreviewClick),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) MusicRed else SurfaceRaised),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause Preview" else "Play Preview",
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Action Buttons Row: Done & Not Done
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 60.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(ActionPillGap)
        ) {
            // Done Button (moves to Library)
            Box(
                modifier = Modifier
                    .width(ActionPillWidth)
                    .height(HeaderPillHeight)
                    .clip(RadiusPill)
                    .background(Color(0xFF30D158).copy(alpha = if (actionTriggered) 0.08f else 0.18f))
                    .clickable(enabled = !actionTriggered) {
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
                        tint = if (actionTriggered) StatusAliveColor.copy(alpha = 0.5f) else StatusAliveColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Done",
                        color = if (actionTriggered) StatusAliveColor.copy(alpha = 0.5f) else StatusAliveColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // Not Done Button (moves back to Inbox)
            Box(
                modifier = Modifier
                    .width(ActionPillWidth)
                    .height(HeaderPillHeight)
                    .clip(RadiusPill)
                    .background(if (actionTriggered) SurfaceDark else SurfaceRaised)
                    .clickable(enabled = !actionTriggered) {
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
                        text = "Not done",
                        color = if (actionTriggered) TextPrimary.copy(alpha = 0.5f) else TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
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
                        text = "No links found for this track",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                // Download Links section
                if (downloadLinks.isNotEmpty()) {
                    Text(
                        text = "DOWNLOAD LINKS (MIRRORS)",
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
                        text = "OTHER LINKS",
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
            thickness = 0.5.dp,
            modifier = Modifier.padding(start = 60.dp)
        )
    }
}

@Composable
private fun LinkSummaryBadge(links: List<LinkEntity>) {
    if (links.isEmpty()) {
        Box(
            modifier = Modifier
                .clip(RadiusPill)
                .background(SurfaceRaised)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(text = "No link", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
        return
    }

    val hasChecking = links.any { it.status == "unchecked" }
    val aliveCount = links.count { it.status == "alive" }
    val allCantVerify = links.isNotEmpty() && links.all { it.status == "blocked" || it.status == "error" }

    val (bg, textColor, text) = when {
        hasChecking -> Triple(SurfaceRaised, StatusCheckingColor, "Checking…")
        aliveCount > 0 -> Triple(StatusAliveColor.copy(alpha = 0.15f), StatusAliveColor, if (links.size == 1) "1 link" else "${links.size} links")
        allCantVerify -> Triple(SurfaceRaised, StatusBlockedColor, "Can't verify")
        else -> Triple(SurfaceRaised, TextSecondary, "${links.size} links")
    }

    Box(
        modifier = Modifier
            .clip(RadiusPill)
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, color = textColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun QueueLinkItem(
    link: LinkEntity,
    onClick: () -> Unit
) {
    val isDead = link.status == "dead"
    val kindLabel = when (link.kind) {
        "download_button" -> "Download button"
        "buy_link" -> "Buy link"
        else -> "Description"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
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
            val (statusText, statusColor) = when (link.status) {
                "alive" -> Pair("Alive", StatusAliveColor)
                "dead" -> Pair("Dead", StatusDeadColor)
                "blocked", "error" -> Pair("Can't verify", StatusBlockedColor)
                else -> Pair("Checking…", StatusCheckingColor)
            }

            Text(
                text = statusText,
                color = statusColor,
                fontSize = 12.sp,
                fontWeight = if (link.status == "alive") FontWeight.SemiBold else FontWeight.Normal,
                textDecoration = if (isDead) TextDecoration.LineThrough else TextDecoration.None
            )

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = "Open in browser",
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
            .clickable(onClick = onClick)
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
            contentDescription = "Open social link",
            tint = TextSecondary,
            modifier = Modifier.size(13.dp)
        )
    }
}
