package com.djlibandro.ui.components

import androidx.compose.animation.animateColorAsState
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
import com.djlibandro.ui.theme.DjMotion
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
    val reducedMotion = LocalReducedMotion.current
    val targetRowBg = if (isPressed) RowPressed else if (isSelected) SurfaceRaised else if (isActive) ActiveRowTint else Color.Transparent
    val rowBg by animateColorAsState(
        targetValue = targetRowBg,
        animationSpec = DjMotion.quickTween(DjMotion.RowStateMs, reducedMotion),
        label = "track_row_bg"
    )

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
            TrackRowArtwork(
                artworkUrl = track.artworkUrl,
                title = track.title,
                isActive = isActive,
                isPlaying = isPlaying,
                isSelected = isSelected
            )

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
                    tint = if (isPlaying) MusicRed else TextPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Dropdown containing download links and social links (shared with QueueTrackRow)
        ExpandableLinksCard(
            expanded = isExpanded,
            downloadLinks = downloadLinks,
            socialLinks = socialLinks,
            onDownloadLinkClick = onDownloadLinkClick,
            onSocialLinkClick = onSocialLinkClick
        )

        HorizontalDivider(
            color = Hairline,
            thickness = HairlineThickness,
            modifier = Modifier.padding(start = 76.dp)
        )
    }
}
