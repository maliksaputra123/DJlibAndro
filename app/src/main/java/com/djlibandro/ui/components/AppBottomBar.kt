// Adapted from AppleMusicStylePlayer (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.djlibandro.R
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.TabBarFadeHeight
import com.djlibandro.ui.theme.TabBarRowHeight
import com.djlibandro.ui.theme.TextSecondary

enum class AppTab(
    @param:StringRes val titleRes: Int,
    val icon: ImageVector
) {
    INBOX(R.string.tab_inbox, Icons.Outlined.Inbox),
    QUEUE(R.string.tab_queue, Icons.AutoMirrored.Outlined.QueueMusic),
    LIBRARY(R.string.tab_library, Icons.Outlined.LibraryMusic)
}


/**
 * Three-tab bottom navigation bar styled after AppleMusicStylePlayer CustomTabView:
 * - 30dp gradient fade at top (Transparent -> BgBlack)
 * - No horizontal divider line
 * - 24dp icons, 10sp label
 * - Active: MusicRed, Inactive: TextSecondary
 * - Minimum touch target of 48dp on each tab
 */
@Composable
fun AppBottomBar(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        // Fade 30dp at top of bar (adapted from CustomTabView.swift)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TabBarFadeHeight)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, BgBlack)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgBlack)
                .height(TabBarRowHeight),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val reducedMotion = LocalReducedMotion.current
            AppTab.values().forEach { tab ->
                val isSelected = tab == selectedTab
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val tint by animateColorAsState(
                    targetValue = if (isSelected) MusicRed else TextSecondary,
                    animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
                    label = "tab_tint_${tab.name}"
                )
                val pressScale by animateFloatAsState(
                    targetValue = if (isPressed && !reducedMotion) 0.88f else 1f,
                    animationSpec = DjMotion.pressSpring(reducedMotion),
                    label = "tab_scale_${tab.name}"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(
                            role = Role.Tab,
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            onTabSelected(tab)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                        }
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = stringResource(tab.titleRes),
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = stringResource(tab.titleRes),
                            color = tint,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                    }
                }
            }
        }

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgBlack)
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
        )
    }
}
