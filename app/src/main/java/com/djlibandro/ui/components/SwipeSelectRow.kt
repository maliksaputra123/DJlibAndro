package com.djlibandro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.djlibandro.R
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.MusicRed
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Wraps row content with smooth swipe-to-select functionality.
 * Swiping left triggers onSwipeSelect with subtle tactile haptic feedback,
 * then smoothly spring-interpolates back to 0 without layout shifts or snap jank.
 */
@Composable
fun SwipeSelectRow(
    onSwipeSelect: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    content: @Composable () -> Unit
) {
    if (com.djlibandro.BuildConfig.DEBUG) {
        LocalRecompositionObserver.current?.invoke("swipe_row")
    }
    val currentOnSwipeSelect by rememberUpdatedState(onSwipeSelect)
    val haptic = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val reducedMotion = LocalReducedMotion.current
    val currentReducedMotion by rememberUpdatedState(reducedMotion)
    val actionLabel = stringResource(if (isSelected) R.string.action_deselect else R.string.action_select)
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val thresholdPx = with(density) { 56.dp.toPx() }
    val maxSwipePx = with(density) { 84.dp.toPx() }

    val isSwiping by androidx.compose.runtime.remember {
        androidx.compose.runtime.derivedStateOf { offsetX.value < -0.5f }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(
                        label = actionLabel,
                        action = { currentOnSwipeSelect(); true }
                    )
                )
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = DjMotion.pressSpring(currentReducedMotion)
                            )
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            offsetX.animateTo(0f, DjMotion.pressSpring(currentReducedMotion))
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        val currentVal = offsetX.value
                        val newOffset = (currentVal + dragAmount).coerceIn(-maxSwipePx, 0f)
                        if (currentVal > -thresholdPx && newOffset <= -thresholdPx) {
                            if (hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            currentOnSwipeSelect()
                        }
                        if (newOffset != currentVal) {
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(newOffset)
                            }
                        }
                    }
                )
            }
    ) {
        // Background checkmark indicator composed only while row is actively displaced (zero rest overdraw)
        if (isSwiping) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MusicRed,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            val progress = (-offsetX.value / thresholdPx).coerceIn(0f, 1f)
                            alpha = progress
                            scaleX = 0.8f + (0.2f * progress)
                            scaleY = 0.8f + (0.2f * progress)
                        }
                )
            }
        }

        // Foreground content shifted in Render/Layer phase without layout pass; opaque cover only while displaced
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = offsetX.value
                }
                .then(if (isSwiping) Modifier.background(BgBlack) else Modifier)
        ) {
            content()
        }
    }
}
