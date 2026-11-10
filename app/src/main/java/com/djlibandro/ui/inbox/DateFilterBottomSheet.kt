package com.djlibandro.ui.inbox

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.djlibandro.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateFilterBottomSheet(
    currentFilter: DateFilter,
    onSelectFilter: (DateFilter) -> Unit,
    onClearFilter: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCustomRangePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = stringResource(R.string.date_filter_title),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )

            HorizontalDivider(color = Hairline, thickness = 0.5.dp)

            DateOptionItem(
                icon = Icons.Outlined.Today,
                title = stringResource(R.string.date_filter_today),
                isSelected = currentFilter is DateFilter.Today,
                onClick = {
                    onSelectFilter(DateFilter.Today)
                    onDismiss()
                }
            )

            DateOptionItem(
                icon = Icons.Outlined.DateRange,
                title = stringResource(R.string.date_filter_7_days),
                isSelected = currentFilter is DateFilter.SevenDays,
                onClick = {
                    onSelectFilter(DateFilter.SevenDays)
                    onDismiss()
                }
            )

            DateOptionItem(
                icon = Icons.Outlined.CalendarMonth,
                title = stringResource(R.string.date_filter_30_days),
                isSelected = currentFilter is DateFilter.ThirtyDays,
                onClick = {
                    onSelectFilter(DateFilter.ThirtyDays)
                    onDismiss()
                }
            )

            DateOptionItem(
                icon = Icons.Outlined.DateRange,
                title = stringResource(R.string.date_filter_custom_range),
                isSelected = currentFilter is DateFilter.Custom,
                onClick = {
                    showCustomRangePicker = true
                }
            )

            if (currentFilter !is DateFilter.All) {
                HorizontalDivider(color = Hairline, thickness = 0.5.dp)

                DateOptionItem(
                    icon = Icons.Outlined.Clear,
                    title = stringResource(R.string.date_filter_clear),
                    isSelected = false,
                    isDestructive = true,
                    onClick = {
                        onClearFilter()
                        onDismiss()
                    }
                )
            }
        }
    }

    if (showCustomRangePicker) {
        val dateRangePickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showCustomRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = dateRangePickerState.selectedStartDateMillis
                        val end = dateRangePickerState.selectedEndDateMillis ?: start
                        if (start != null && end != null) {
                            onSelectFilter(DateFilter.Custom(start, end))
                            showCustomRangePicker = false
                            onDismiss()
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_apply), color = MusicRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomRangePicker = false }) {
                    Text(stringResource(R.string.action_cancel), color = TextSecondary)
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = SurfaceDark
            )
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier.weight(1f),
                colors = DatePickerDefaults.colors(
                    containerColor = SurfaceDark,
                    titleContentColor = TextPrimary,
                    headlineContentColor = TextPrimary,
                    selectedDayContainerColor = MusicRed,
                    selectedDayContentColor = TextPrimary,
                    dayInSelectionRangeContainerColor = MusicRed.copy(alpha = 0.3f),
                    dayInSelectionRangeContentColor = TextPrimary,
                    todayDateBorderColor = MusicRed
                )
            )
        }
    }
}

@Composable
private fun DateOptionItem(
    icon: ImageVector,
    title: String,
    isSelected: Boolean,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) MusicRed else if (isSelected) MusicRed else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                color = if (isDestructive) MusicRed else TextPrimary,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }

        if (isSelected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = stringResource(R.string.action_selected),
                tint = MusicRed,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
