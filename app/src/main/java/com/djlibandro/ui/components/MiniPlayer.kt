// Adapted from Sim-Radio-SwiftUI (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.djlibandro.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.data.soundcloud.toThumbnailUrl
import com.djlibandro.player.PlayerState
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.MiniArtworkSize
import com.djlibandro.ui.theme.MiniPlayerHeight
import com.djlibandro.ui.theme.RadiusMiniPlayer
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary

/**
 * Capsule Mini Player following Sim-Radio CompactNowPlaying.swift:
 * - Height: 48.dp, Corner radius: 24.dp (RadiusMiniPlayer)
 * - Horizontal margin: 12.dp, internal padding: start 16.dp, end 13.dp
 * - Background: SurfaceRaised (#2C2C2E)
 * - Artwork: 30x30, radius 5.dp (RadiusArtworkMini)
 * - Title: 13.sp SemiBold (or errorMessage in MusicRed)
 * - Subtitle: 12.sp Normal (TextSecondary)
 * - Distance between artwork and text: 8.dp
 * - Play/Pause: 16.dp rounded icon, minimum 48dp touch target
 * - Forward: 26.dp rounded icon, minimum 48dp touch target
 * - Button press feedback: scale 0.9/0.85 + PlayerTranslucent circle fade
 * - Tap anywhere on capsule -> onExpandClick
 */
@Composable
fun MiniPlayer(
    playerState: PlayerState,
    onTogglePlayPause: () -> Unit,
    onNextClick: () -> Unit,
    onExpandClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return

    val baseModifier = if (modifier == Modifier) {
        Modifier
            .padding(horizontal = 12.dp)
            .fillMaxWidth()
            .heightIn(min = MiniPlayerHeight)
            .clip(RadiusMiniPlayer)
            .background(SurfaceRaised)
    } else {
        modifier
            .fillMaxWidth()
            .heightIn(min = MiniPlayerHeight)
    }

    val expandDescription = stringResource(R.string.player_expand)
    Row(
        modifier = baseModifier
            .semantics {
                contentDescription = expandDescription
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = onExpandClick != null
            ) {
                onExpandClick?.invoke()
            }
            .padding(start = 16.dp, end = 13.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Fixed slot for morphing artwork (MiniArtworkSize = 36.dp)
        Spacer(modifier = Modifier.size(MiniArtworkSize))

        Spacer(modifier = Modifier.width(8.dp))

        // Title (15sp semibold) & Artist (13sp normal)
        Column(
            modifier = Modifier.weight(1f)
        ) {
            if (playerState.errorMessage != null) {
                Text(
                    text = playerState.errorMessage,
                    color = MusicRed,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = track.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = track.artist,
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Play / Pause button (plain 24dp icon, touch target 48dp)
        if (playerState.isBuffering) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MusicRed,
                    strokeWidth = 2.dp
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onTogglePlayPause
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playerState.isPlaying) stringResource(R.string.player_pause) else stringResource(R.string.player_play),
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Forward button (plain 24dp icon, touch target 48dp)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onNextClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.FastForward,
                contentDescription = stringResource(R.string.player_next),
                tint = TextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
