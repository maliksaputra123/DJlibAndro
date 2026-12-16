package com.djlibandro.ui.library

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.data.db.entity.CrateEntity
import com.djlibandro.ui.components.LocalReducedMotion
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.RadiusItem
import com.djlibandro.ui.theme.RadiusMd
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary

@Composable
fun CreateCrateDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val emptyErrorText = stringResource(R.string.error_crate_name_empty)
    var crateName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RadiusMd,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = stringResource(R.string.crates_new_crate),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },

        text = {
            Column {
                OutlinedTextField(
                    value = crateName,
                    onValueChange = {
                        crateName = capCrateName(it)
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.dialog_crate_name)) },
                    placeholder = { Text(stringResource(R.string.dialog_crate_placeholder)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MusicRed,
                        unfocusedBorderColor = SurfaceRaised,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = MusicRed,
                        focusedLabelColor = MusicRed,
                        unfocusedLabelColor = TextSecondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MusicRed,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = crateName.trim()
                    if (trimmed.isEmpty()) {
                        errorMessage = emptyErrorText
                    } else {
                        onConfirm(trimmed)
                    }
                }
            ) {
                Text(stringResource(R.string.action_create), color = MusicRed, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = TextSecondary)
            }
        }
    )
}

@Composable
fun RenameCrateDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val emptyErrorText = stringResource(R.string.error_crate_name_empty)
    var crateName by remember { mutableStateOf(initialName) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RadiusMd,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = stringResource(R.string.action_rename),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = crateName,
                    onValueChange = {
                        crateName = capCrateName(it)
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.dialog_crate_name)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MusicRed,
                        unfocusedBorderColor = SurfaceRaised,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = MusicRed,
                        focusedLabelColor = MusicRed,
                        unfocusedLabelColor = TextSecondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MusicRed,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = crateName.trim()
                    if (trimmed.isEmpty()) {
                        errorMessage = emptyErrorText
                    } else {
                        onConfirm(trimmed)
                    }
                }
            ) {
                Text(stringResource(R.string.action_rename), color = MusicRed, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = TextSecondary)
            }
        }
    )
}

@Composable
fun DeleteCrateDialog(
    crateName: String,
    trackCount: Int? = null,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val countSuffix = if (trackCount != null && trackCount > 0) {
        val countLabel = androidx.compose.ui.res.pluralStringResource(R.plurals.track_count, trackCount, trackCount)
        stringResource(R.string.library_delete_crate_count_suffix, countLabel)
    } else {
        ""
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RadiusMd,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = stringResource(R.string.crates_delete_crate),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },

        text = {
            Text(
                text = stringResource(R.string.library_delete_crate_confirm, crateName, countSuffix),
                color = TextSecondary,
                fontSize = 14.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.action_delete), color = MusicRed, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = TextSecondary)
            }
        }
    )
}

@Composable
fun ManageCratesDialog(
    crates: List<CrateEntity>,
    trackCounts: Map<Long, Int> = emptyMap(),
    onRenameClick: (CrateEntity) -> Unit,
    onDeleteClick: (CrateEntity) -> Unit,
    onCreateNewClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RadiusMd,
        containerColor = SurfaceDark,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.library_crates_manage),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = onCreateNewClick,
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.crates_new_crate),
                        tint = MusicRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        text = {
            if (crates.isEmpty()) {
                Text(
                    text = stringResource(R.string.library_crates_empty_manage),
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    items(items = crates, key = { it.id }) { crate ->
                        val count = trackCounts[crate.id] ?: 0
                        val countText = androidx.compose.ui.res.pluralStringResource(R.plurals.track_count, count, count)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Folder,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = crate.name,
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = countText,
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onRenameClick(crate) },
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = stringResource(R.string.action_rename),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteClick(crate) },
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = MusicRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_done), color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun AddToCrateDialog(
    trackTitle: String,
    crates: List<CrateEntity>,
    assignedCrateIds: Set<Long>,
    onToggleCrate: (Long, Boolean) -> Unit,
    onCreateNewCrate: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RadiusMd,
        containerColor = SurfaceDark,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.action_add_to_crate),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = trackTitle,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (crates.isEmpty()) {
                    Text(
                        text = stringResource(R.string.library_crates_empty_assign),
                        color = TextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        items(items = crates, key = { it.id }) { crate ->
                            val isAssigned = assignedCrateIds.contains(crate.id)
                            val reducedMotion = LocalReducedMotion.current
                            val checkScale by animateFloatAsState(
                                targetValue = if (isAssigned) 1f else 0.6f,
                                animationSpec = DjMotion.bounceCheckSpring(reducedMotion),
                                label = "crate_check_${crate.id}"
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RadiusItem)
                                    .clickable(role = Role.Button) { onToggleCrate(crate.id, isAssigned) }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .sizeIn(minHeight = 48.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isAssigned,
                                    onCheckedChange = { onToggleCrate(crate.id, isAssigned) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MusicRed,
                                        checkmarkColor = BgBlack,
                                        uncheckedColor = TextSecondary
                                    ),
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = checkScale
                                        scaleY = checkScale
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = crate.name,
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // + New Crate Action Button inside dialog
                Box(
                    modifier = Modifier
                        .clip(RadiusPill)
                        .background(SurfaceRaised)
                        .clickable(role = Role.Button, onClick = onCreateNewCrate)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .sizeIn(minHeight = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = MusicRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.crates_new_crate),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },

        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_done), color = MusicRed, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
