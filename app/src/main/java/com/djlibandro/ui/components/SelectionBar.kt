package com.djlibandro.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.ui.theme.ArtworkBorder
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.OnAccent
import com.djlibandro.ui.theme.RadiusMiniPlayer
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import androidx.compose.foundation.layout.sizeIn

/**
 * Bottom action bar shown when tracks are selected in Inbox (FIX-15 P3).
 * Floats above bottom tab bar and above player mini capsule if active.
 * Uses SurfaceRaised background matching mini player capsule pattern.
 */
@Composable
fun SelectionBar(
    selectedCount: Int,
    onMoveToQueueClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RadiusMiniPlayer
    val reducedMotion = LocalReducedMotion.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val haptic = LocalHapticFeedback.current

    val clearInteraction = remember { MutableInteractionSource() }
    val isClearPressed by clearInteraction.collectIsPressedAsState()
    val clearAlpha by animateFloatAsState(
        targetValue = if (isClearPressed) 0.6f else 1f,
        animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
        label = "clear_alpha"
    )
    val clearScale by animateFloatAsState(
        targetValue = if (isClearPressed && !reducedMotion) 0.96f else 1f,
        animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
        label = "clear_scale"
    )

    val moveInteraction = remember { MutableInteractionSource() }
    val isMovePressed by moveInteraction.collectIsPressedAsState()
    val moveAlpha by animateFloatAsState(
        targetValue = if (isMovePressed) 0.75f else 1f,
        animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
        label = "move_alpha"
    )
    val moveScale by animateFloatAsState(
        targetValue = if (isMovePressed && !reducedMotion) 0.96f else 1f,
        animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
        label = "move_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(elevation = 8.dp, shape = shape)
            .clip(shape)
            .background(SurfaceRaised)
            .border(width = 0.5.dp, color = ArtworkBorder, shape = shape)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnimatedContent(
                targetState = selectedCount,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else {
                        val direction = if (targetState >= initialState) 1 else -1
                        (slideInVertically(DjMotion.quickTween(DjMotion.TabSwitchMs, false)) { direction * it } +
                            fadeIn(DjMotion.quickTween(DjMotion.TabSwitchMs, false))) togetherWith
                            (slideOutVertically(DjMotion.quickTween(DjMotion.TabSwitchMs, false)) { -direction * it } +
                                fadeOut(DjMotion.quickTween(DjMotion.TabSwitchMs, false)))
                    }.using(SizeTransform(clip = false))
                },
                label = "selection_count_anim",
                modifier = Modifier.weight(1f, fill = false)
            ) { count ->
                Text(
                    text = androidx.compose.ui.res.pluralStringResource(R.plurals.selection_count, count, count),
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .graphicsLayer {
                            alpha = clearAlpha
                            scaleX = clearScale
                            scaleY = clearScale
                        }
                        .clip(RadiusPill)
                        .clickable(
                            role = Role.Button,
                            interactionSource = clearInteraction,
                            indication = null,
                            onClick = onClearClick
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_clear),
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .graphicsLayer {
                            alpha = moveAlpha
                            scaleX = moveScale
                            scaleY = moveScale
                        }
                        .clip(RadiusPill)
                        .background(MusicRed)
                        .clickable(
                            role = Role.Button,
                            interactionSource = moveInteraction,
                            indication = null,
                            onClick = {
                                if (hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onMoveToQueueClick()
                            }
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_move_to_queue),
                        color = OnAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
