// Adapted from Sim-Radio-SwiftUI MediaItemView.swift (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.queue

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.soundcloud.toThumbnailUrl
import com.djlibandro.ui.components.ExpandableLinksCard
import com.djlibandro.ui.components.LinkDisplayState
import com.djlibandro.ui.components.LinkStatusInline
import com.djlibandro.ui.components.LocalHapticsEnabled
import com.djlibandro.ui.components.LocalReducedMotion
import com.djlibandro.ui.components.TrackRowArtwork
import com.djlibandro.ui.components.linkDisplayState
import com.djlibandro.ui.theme.ActionPillGap
import com.djlibandro.ui.theme.ActionPillWidth
import com.djlibandro.ui.theme.ActiveRowTint
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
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

@OptIn(ExperimentalLayoutApi::class)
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
    val reducedMotion = LocalReducedMotion.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val haptic = LocalHapticFeedback.current
    val targetRowBg = if (isPressed) RowPressed else if (isActive) ActiveRowTint else Color.Transparent
    val rowBg by animateColorAsState(
        targetValue = targetRowBg,
        animationSpec = DjMotion.quickTween(DjMotion.RowStateMs, reducedMotion),
        label = "queue_row_bg"
    )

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
            TrackRowArtwork(
                artworkUrl = track.artworkUrl,
                title = track.title,
                isActive = isActive,
                isPlaying = isPlaying
            )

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

        // Action Buttons Row: Done, Not Done, and Add to Crate (FlowRow wraps cleanly at font scale 2.0)
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 76.dp, end = RowHorizontalPadding, top = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(ActionPillGap),
            verticalArrangement = Arrangement.spacedBy(ActionPillGap)
        ) {
            // Done Button (moves to Library, SurfaceRaised, MusicRed, >= 48dp touch target)
            val doneInteraction = remember { MutableInteractionSource() }
            val isDonePressed by doneInteraction.collectIsPressedAsState()
            val doneScale by animateFloatAsState(
                targetValue = if (isDonePressed && !reducedMotion) 0.95f else 1f,
                animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
                label = "done_pill_scale"
            )
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = ActionPillWidth, minHeight = 48.dp)
                    .graphicsLayer {
                        scaleX = doneScale
                        scaleY = doneScale
                    }
                    .clip(RadiusPill)
                    .background(SurfaceRaised)
                    .clickable(
                        role = Role.Button,
                        enabled = !actionTriggered,
                        interactionSource = doneInteraction,
                        indication = null
                    ) {
                        actionTriggered = true
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onDoneClick()
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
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
                        modifier = Modifier.size(15.dp)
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

            // Not Done Button (moves back to Inbox, SurfaceRaised, TextSecondary, >= 48dp touch target)
            val notDoneInteraction = remember { MutableInteractionSource() }
            val isNotDonePressed by notDoneInteraction.collectIsPressedAsState()
            val notDoneScale by animateFloatAsState(
                targetValue = if (isNotDonePressed && !reducedMotion) 0.95f else 1f,
                animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
                label = "not_done_pill_scale"
            )
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = ActionPillWidth, minHeight = 48.dp)
                    .graphicsLayer {
                        scaleX = notDoneScale
                        scaleY = notDoneScale
                    }
                    .clip(RadiusPill)
                    .background(SurfaceRaised)
                    .clickable(
                        role = Role.Button,
                        enabled = !actionTriggered,
                        interactionSource = notDoneInteraction,
                        indication = null
                    ) {
                        actionTriggered = true
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onNotDoneClick()
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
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
                        modifier = Modifier.size(15.dp)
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

            // Add to crate Button (>= 48dp touch target)
            if (onAddToCrateClick != null) {
                val crateInteraction = remember { MutableInteractionSource() }
                val isCratePressed by crateInteraction.collectIsPressedAsState()
                val crateScale by animateFloatAsState(
                    targetValue = if (isCratePressed && !reducedMotion) 0.95f else 1f,
                    animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
                    label = "crate_pill_scale"
                )
                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .graphicsLayer {
                            scaleX = crateScale
                            scaleY = crateScale
                        }
                        .clip(RadiusPill)
                        .background(SurfaceRaised)
                        .clickable(
                            role = Role.Button,
                            interactionSource = crateInteraction,
                            indication = null
                        ) {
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

        // Expandable mirror links dropdown (shared with TrackRow)
        ExpandableLinksCard(
            expanded = isExpanded,
            downloadLinks = downloadLinks,
            socialLinks = socialLinks,
            onDownloadLinkClick = onDownloadLinkClick,
            onSocialLinkClick = onSocialLinkClick,
            downloadLinksHeaderRes = R.string.track_download_mirrors_header
        )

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
