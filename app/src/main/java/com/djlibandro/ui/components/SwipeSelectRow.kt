package com.djlibandro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.MusicRed

/**
 * Wraps row content with swipe-to-select functionality (FIX-15 P3).
 * Swiping left (EndToStart) triggers onSwipeSelect, but always snaps back (returns false).
 * Positional threshold is ~30% of width (FIX-15 prompt spec).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeSelectRow(
    onSwipeSelect: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val currentOnSwipeSelect by rememberUpdatedState(onSwipeSelect)
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                currentOnSwipeSelect()
            }
            false   // Baris selalu kembali ke posisi semula; yang berubah hanya status centang
        },
        positionalThreshold = { distance -> distance * 0.3f }
    )

    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgBlack)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MusicRed,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        content = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgBlack)
            ) {
                content()
            }
        }
    )
}
