package com.djlibandro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import com.djlibandro.R
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.data.soundcloud.toThumbnailUrl
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.ui.theme.ActiveRowTint
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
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
fun TrackRow(
    trackWithLinks: TrackWithLinks,
    isPlaying: Boolean,
    onPlayPreviewClick: () -> Unit,
    onDownloadLinkClick: (LinkEntity) -> Unit,
    onSocialLinkClick: (LinkEntity) -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = isPlaying,
    sourceTitle: String? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    isSelected: Boolean = false,
    selectionActive: Boolean = false,
    onToggleSelect: (() -> Unit)? = null
) {
    if (com.djlibandro.BuildConfig.DEBUG) {
        LocalRecompositionObserver.current?.invoke("track_${trackWithLinks.track.id}")
    }
    var isExpanded by remember { mutableStateOf(false) }
    val track = trackWithLinks.track
    val downloadLinks = remember(trackWithLinks.links) {
        trackWithLinks.links.filter { it.category == "download" }
    }
    val socialLinks = remember(trackWithLinks.links) {
        trackWithLinks.links.filter { it.category == "social" }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val rowBg = if (isPressed) RowPressed else if (isSelected) SurfaceRaised else if (isActive) ActiveRowTint else Color.Transparent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBg)
    ) {
        val selectedContentDescription = if (isSelected) {
            androidx.compose.ui.res.stringResource(com.djlibandro.R.string.track_selected_desc, track.title)
        } else {
            track.title
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    selected = isSelected
                    contentDescription = selectedContentDescription
                }
                .clickable(
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    if (selectionActive) {
                        onToggleSelect?.invoke()
                    } else {
                        isExpanded = !isExpanded
                        onExpandedChange?.invoke(isExpanded)
                    }
                }
                .padding(horizontal = RowHorizontalPadding, vertical = RowVerticalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork thumbnail 48x48 radius 6 with check badge when selected, or AudioActivityIndicator when active
            ArtworkView(
                artworkUrl = track.artworkUrl?.toThumbnailUrl(),
                size = RowArtworkSize,
                cornerRadius = RowArtworkRadius,
                contentDescription = track.title
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(2.dp)
                                .size(16.dp)
                                .background(MusicRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                } else if (isActive) {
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
                    color = if (isSelected) TextPrimary else if (isActive) MusicRed else TextPrimary,
                    style = RowTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val displayArtist = if (!sourceTitle.isNullOrBlank()) "${track.artist} · $sourceTitle" else track.artist
                    Text(
                        text = displayArtist,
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

        // Dropdown containing download links and social links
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
                        text = stringResource(R.string.track_download_links_header),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    downloadLinks.forEach { link ->
                        DownloadLinkRow(link = link, onClick = { onDownloadLinkClick(link) })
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
                        SocialLinkRow(link = link, onClick = { onSocialLinkClick(link) })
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
}

@Composable
private fun DownloadLinkRow(
    link: LinkEntity,
    onClick: () -> Unit
) {
    val isDead = link.status == "dead"
    val kindLabel = when (link.kind) {
        "download_button" -> androidx.compose.ui.res.stringResource(com.djlibandro.R.string.links_kind_download_button)
        "buy_link" -> androidx.compose.ui.res.stringResource(com.djlibandro.R.string.links_kind_buy_link)
        else -> androidx.compose.ui.res.stringResource(com.djlibandro.R.string.links_kind_description)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .sizeIn(minHeight = 44.dp),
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

        // Status badge
        Row(verticalAlignment = Alignment.CenterVertically) {
            val nowMs = remember(link.id, link.checkedAt) { System.currentTimeMillis() }
            val displayState = linkDisplayState(link.status, link.checkedAt, nowMs)
            when (displayState) {
                LinkDisplayState.ALIVE -> {
                    Text(
                        text = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.links_alive),
                        color = StatusAliveColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                LinkDisplayState.DEAD -> {
                    Text(
                        text = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.links_dead),
                        color = StatusDeadColor,
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
                LinkDisplayState.CHECKING -> {
                    Text(
                        text = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.links_checking),
                        color = StatusCheckingColor,
                        fontSize = 12.sp
                    )
                }
                LinkDisplayState.UNVERIFIED -> {
                    val label = androidx.compose.ui.res.stringResource(
                        if (link.status == "blocked" || link.status == "error") {
                            com.djlibandro.R.string.links_cant_verify
                        } else {
                            com.djlibandro.R.string.links_unverified
                        }
                    )
                    Text(
                        text = label,
                        color = StatusBlockedColor,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
            contentDescription = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.links_open_in_browser),
                tint = if (isDead) StatusDeadColor else MusicRed,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun SocialLinkRow(
    link: LinkEntity,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .sizeIn(minHeight = 40.dp),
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
            contentDescription = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.links_open_social),
            tint = TextSecondary,
            modifier = Modifier.size(13.dp)
        )
    }
}
