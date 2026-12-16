package com.djlibandro.ui.library

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.ui.components.LocalReducedMotion
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary

@Composable
fun CrateChipRow(
    crates: List<CrateEntity>,
    selectedCrateId: Long?,
    onSelectCrate: (Long?) -> Unit,
    onCreateCrateClick: () -> Unit,
    onManageCratesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BoxWithConstraints(
            modifier = Modifier.weight(1f)
        ) {
            val rightPadding = if (crates.isEmpty()) 16.dp else 4.dp
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .widthIn(min = maxWidth)
                    .padding(start = 16.dp, end = rightPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val reducedMotion = LocalReducedMotion.current
                // "All" Chip
                val isAllSelected = selectedCrateId == null
                val allBg by animateColorAsState(
                    targetValue = if (isAllSelected) MusicRed else SurfaceRaised,
                    animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
                    label = "crate_all_bg"
                )
                val allText by animateColorAsState(
                    targetValue = if (isAllSelected) TextPrimary else TextSecondary,
                    animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
                    label = "crate_all_txt"
                )
                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RadiusPill)
                        .background(allBg)
                        .clickable(role = Role.Button) { onSelectCrate(null) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.chip_all),
                        color = allText,
                        fontSize = 13.sp,
                        fontWeight = if (isAllSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }

                // Each Crate Chip
                crates.forEach { crate ->
                    val isSelected = selectedCrateId == crate.id
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) MusicRed else SurfaceRaised,
                        animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
                        label = "crate_bg_${crate.id}"
                    )
                    val chipIconTint by animateColorAsState(
                        targetValue = if (isSelected) TextPrimary else TextSecondary,
                        animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
                        label = "crate_icon_${crate.id}"
                    )
                    Box(
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RadiusPill)
                            .background(chipBg)
                            .clickable(role = Role.Button) { onSelectCrate(if (isSelected) null else crate.id) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Folder,
                                contentDescription = null,
                                tint = chipIconTint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = crate.name,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }

                // "+ Crate" Chip
                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RadiusPill)
                        .background(SurfaceDark)
                        .clickable(role = Role.Button, onClick = onCreateCrateClick)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = stringResource(R.string.crates_new_crate),
                            tint = MusicRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.crates_new_crate),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Manage Crates button if crates exist
        if (crates.isNotEmpty()) {
            IconButton(
                onClick = onManageCratesClick,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.library_crates_manage),
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
