package com.djlibandro.ui.components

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.ui.theme.ArtworkBorder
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
    val clearInteraction = remember { MutableInteractionSource() }
    val isClearPressed by clearInteraction.collectIsPressedAsState()

    val moveInteraction = remember { MutableInteractionSource() }
    val isMovePressed by moveInteraction.collectIsPressedAsState()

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
            Text(
                text = androidx.compose.ui.res.pluralStringResource(R.plurals.selection_count, selectedCount, selectedCount),
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RadiusPill)
                        .clickable(
                            role = Role.Button,
                            interactionSource = clearInteraction,
                            indication = null,
                            onClick = onClearClick
                        )
                        .alpha(if (isClearPressed) 0.6f else 1f)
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
                        .clip(RadiusPill)
                        .background(MusicRed)
                        .clickable(
                            role = Role.Button,
                            interactionSource = moveInteraction,
                            indication = null,
                            onClick = onMoveToQueueClick
                        )
                        .alpha(if (isMovePressed) 0.75f else 1f)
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
