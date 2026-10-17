// Adapted from Sim-Radio-SwiftUI (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.djlibandro.ui.theme.PlayerTranslucent
import kotlinx.coroutines.delay

/**
 * Player button following Sim-Radio PlayerButton.swift:
 * - Label scale: 0.9 on press
 * - Button scale: 0.85 on press
 * - Circle tint: PlayerTranslucent (white 0.784 @ 0.816) with 0.3 alpha, fading after 0.2s
 * - No Material ripple indication
 * - Minimum touch target 48dp on Android
 */
@Composable
fun PlayerIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 48.dp,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.85f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "buttonScale"
    )
    val labelScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.9f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "labelScale"
    )

    var showCircle by remember { mutableStateOf(false) }
    LaunchedEffect(isPressed) {
        if (isPressed && enabled) {
            showCircle = true
        } else if (showCircle) {
            delay(200)
            showCircle = false
        }
    }

    val circleAlpha by animateFloatAsState(
        targetValue = if (showCircle) 0.3f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "circleAlpha"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(buttonScale)
            .clip(CircleShape)
            .background(PlayerTranslucent.copy(alpha = circleAlpha))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.scale(labelScale), contentAlignment = Alignment.Center) {
            content()
        }
    }
}
