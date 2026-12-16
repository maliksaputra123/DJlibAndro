package com.djlibandro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.soundcloud.toThumbnailUrl
import com.djlibandro.ui.theme.ArtworkOverlay
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.LinkAlive
import com.djlibandro.ui.theme.LinkCheckingMuted
import com.djlibandro.ui.theme.LinkDead
import com.djlibandro.ui.theme.LinkUnverified
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.OnAccent
import com.djlibandro.ui.theme.RadiusCard
import com.djlibandro.ui.theme.RadiusItem
import com.djlibandro.ui.theme.RowArtworkRadius
import com.djlibandro.ui.theme.RowArtworkSize
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary

/**
 * Shared 48dp track artwork thumbnail with selection badge or active audio equalizer overlay.
 * Used by TrackRow, QueueTrackRow, and LibraryTrackRow to keep artwork geometry identical.
 */
@Composable
fun TrackRowArtwork(
    artworkUrl: String?,
    title: String,
    isActive: Boolean,
    isPlaying: Boolean,
    isSelected: Boolean = false
) {
    val reducedMotion = LocalReducedMotion.current
    ArtworkView(
        artworkUrl = artworkUrl?.toThumbnailUrl(),
        size = RowArtworkSize,
        cornerRadius = RowArtworkRadius,
        contentDescription = title
    ) {
        if (isActive && !isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ArtworkOverlay),
                contentAlignment = Alignment.Center
            ) {
                AudioActivityIndicator(isPlaying = isPlaying)
            }
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(animationSpec = DjMotion.quickTween(DjMotion.RowStateMs, reducedMotion)),
            exit = fadeOut(animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ArtworkOverlay),
                contentAlignment = Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier
                        .animateEnterExit(
                            enter = scaleIn(
                                initialScale = 0.7f,
                                animationSpec = DjMotion.bounceCheckSpring(reducedMotion)
                            ),
                            exit = scaleOut(
                                targetScale = 0.7f,
                                animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion)
                            )
                        )
                        .padding(3.dp)
                        .size(18.dp)
                        .background(MusicRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = OnAccent,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

/**
 * Shared expandable dropdown card showing Download Links and Other Links for a track.
 * Used by both Inbox (TrackRow) and Queue (QueueTrackRow).
 */
@Composable
fun ExpandableLinksCard(
    expanded: Boolean,
    downloadLinks: List<LinkEntity>,
    socialLinks: List<LinkEntity>,
    onDownloadLinkClick: (LinkEntity) -> Unit,
    onSocialLinkClick: (LinkEntity) -> Unit,
    modifier: Modifier = Modifier,
    @androidx.annotation.StringRes downloadLinksHeaderRes: Int = R.string.track_download_links_header
) {
    val reducedMotion = LocalReducedMotion.current
    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(animationSpec = DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion)) +
            expandVertically(animationSpec = DjMotion.quickTween(DjMotion.ExpandCollapseMs, reducedMotion)),
        exit = fadeOut(animationSpec = DjMotion.quickTween(DjMotion.RowStateMs, reducedMotion)) +
            shrinkVertically(animationSpec = DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RadiusCard)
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

            if (downloadLinks.isNotEmpty()) {
                Text(
                    text = stringResource(downloadLinksHeaderRes),
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                downloadLinks.forEach { link ->
                    SharedDownloadLinkRow(link = link, onClick = { onDownloadLinkClick(link) })
                }
            }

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
                    SharedSocialLinkRow(link = link, onClick = { onSocialLinkClick(link) })
                }
            }
        }
    }
}

@Composable
private fun SharedDownloadLinkRow(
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
            .sizeIn(minHeight = 48.dp)
            .clip(RadiusItem)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = link.host,
                color = if (isDead) LinkDead else TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (isDead) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = kindLabel,
                color = TextSecondary,
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            val nowMs = androidx.compose.runtime.remember(link.id, link.checkedAt) { System.currentTimeMillis() }
            val displayState = linkDisplayState(link.status, link.checkedAt, nowMs)
            when (displayState) {
                LinkDisplayState.ALIVE -> {
                    Text(
                        text = stringResource(R.string.links_alive),
                        color = LinkAlive,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                LinkDisplayState.DEAD -> {
                    Text(
                        text = stringResource(R.string.links_dead),
                        color = LinkDead,
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
                LinkDisplayState.CHECKING -> {
                    Text(
                        text = stringResource(R.string.links_checking),
                        color = LinkCheckingMuted,
                        fontSize = 12.sp
                    )
                }
                LinkDisplayState.UNVERIFIED -> {
                    val label = stringResource(
                        if (link.status == "blocked" || link.status == "error") {
                            R.string.links_cant_verify
                        } else {
                            R.string.links_unverified
                        }
                    )
                    Text(
                        text = label,
                        color = LinkUnverified,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = stringResource(R.string.links_open_in_browser),
                tint = if (isDead) LinkDead else MusicRed,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SharedSocialLinkRow(
    link: LinkEntity,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 48.dp)
            .clip(RadiusItem)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = link.host,
            color = TextPrimary,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
            contentDescription = stringResource(R.string.links_open_social),
            tint = TextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}
