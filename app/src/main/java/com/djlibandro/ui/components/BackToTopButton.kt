package com.djlibandro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.HeaderPillHeight
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary

@Composable
fun BackToTopButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion)) +
            slideInVertically(
                animationSpec = DjMotion.quickTween(DjMotion.ExpandCollapseMs, reducedMotion),
                initialOffsetY = { it / 2 }
            ),
        exit = fadeOut(animationSpec = DjMotion.quickTween(DjMotion.RowStateMs, reducedMotion)) +
            slideOutVertically(
                animationSpec = DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion),
                targetOffsetY = { it / 2 }
            ),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .height(HeaderPillHeight)
                .clip(RadiusPill)
                .background(SurfaceRaised)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.action_back_to_top),
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.action_top),
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
