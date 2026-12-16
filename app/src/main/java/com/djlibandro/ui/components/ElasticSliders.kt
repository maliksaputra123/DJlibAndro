// Adapted from Sim-Radio-SwiftUI (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.PlayerTranslucent
import com.djlibandro.ui.theme.PureWhite
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.TextSecondary
import java.util.Locale

/**
 * Elastic playback scrubber ported from Sim-Radio ElasticSlider.swift:
 * - Track height: 7.dp inactive, 17.dp when touched/dragged
 * - Active track: white (opaque)
 * - Inactive track: PlayerTranslucent (white 0.784 @ 0.816) with 0.3 alpha
 * - Labels: 12.sp semibold, 11.dp top padding
 * - Left label: elapsed time (e.g. 01:23)
 * - Right label: remaining time with minus prefix (e.g. -02:45)
 */
@Composable
fun ElasticPlaybackSlider(
    positionMs: Long,
    durationMs: Long,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val duration = durationMs.coerceAtLeast(0L)
    val safePos = positionMs.coerceIn(0L, duration.coerceAtLeast(1L))
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val reducedMotion = LocalReducedMotion.current
    val trackHeight by animateDpAsState(
        targetValue = if (isDragging) 17.dp else 7.dp,
        animationSpec = DjMotion.listPlacementSpring(reducedMotion),
        label = "playbackTrackHeight"
    )

    val currentFraction = if (isDragging) {
        dragFraction
    } else if (duration > 0) {
        (safePos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .pointerInput(duration, enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        if (duration > 0) {
                            val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            onSeekTo((f * duration).toLong())
                        }
                    }
                }
                .pointerInput(duration, enabled) {
                    if (!enabled) return@pointerInput
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            if (duration > 0) {
                                onSeekTo((dragFraction * duration).toLong())
                            }
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val totalWidth = maxWidth

            // Track background (inactive)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(RadiusPill)
                    .background(PlayerTranslucent.copy(alpha = 0.35f))
            )

            // Track active progress
            Box(
                modifier = Modifier
                    .fillMaxWidth(currentFraction)
                    .height(trackHeight)
                    .clip(RadiusPill)
                    .background(PureWhite)
            )
        }

        // Timing labels below
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val elapsedMs = if (isDragging) (dragFraction * duration).toLong() else safePos
            val remainingMs = (duration - elapsedMs).coerceAtLeast(0L)

            Text(
                text = formatDuration(elapsedMs),
                color = PureWhite.copy(alpha = 0.88f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "-${formatDuration(remainingMs)}",
                color = PureWhite.copy(alpha = 0.88f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Elastic volume slider ported from Sim-Radio VolumeSlider.swift:
 * - Height: 50.dp touch area
 * - Track height: 7.dp inactive, 17.dp when touched/dragged
 * - Speaker icons on left and right
 */
@Composable
fun ElasticVolumeSlider(
    currentVolume: Float,
    maxVolume: Int,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val maxVol = maxVolume.coerceAtLeast(1).toFloat()
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val reducedMotion = LocalReducedMotion.current
    val trackHeight by animateDpAsState(
        targetValue = if (isDragging) 17.dp else 7.dp,
        animationSpec = DjMotion.listPlacementSpring(reducedMotion),
        label = "volumeTrackHeight"
    )

    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        (currentVolume / maxVol).coerceIn(0f, 1f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.VolumeDown,
            contentDescription = stringResource(R.string.volume_down),
            tint = PlayerTranslucent.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .height(30.dp)
                .pointerInput(maxVol, enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onVolumeChange(f * maxVol)
                    }
                }
                .pointerInput(maxVol, enabled) {
                    if (!enabled) return@pointerInput
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            onVolumeChange(dragFraction * maxVol)
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            onVolumeChange(dragFraction * maxVol)
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            // Track background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(RadiusPill)
                    .background(PlayerTranslucent.copy(alpha = 0.35f))
            )

            // Track active progress
            Box(
                modifier = Modifier
                    .fillMaxWidth(currentFraction)
                    .height(trackHeight)
                    .clip(RadiusPill)
                    .background(PureWhite)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = stringResource(R.string.volume_up),
            tint = PureWhite.copy(alpha = 0.80f),
            modifier = Modifier.size(20.dp)
        )
    }
}

internal fun formatDuration(millis: Long): String {
    val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
