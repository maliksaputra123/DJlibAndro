package com.djlibandro.ui.mytag

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.TextSecondary

fun formatTagSummary(genre: String?, energy: String?, vocal: String?, status: String?): String? {
    if (genre == null && energy == null && vocal == null) {
        return null
    }
    val parts = listOfNotNull(
        genre?.takeIf { it.isNotBlank() },
        energy?.takeIf { it.isNotBlank() },
        vocal?.takeIf { it.isNotBlank() },
        status?.takeIf { it.isNotBlank() }
    )
    return if (parts.isEmpty()) null else parts.joinToString(" · ")
}

@Composable
fun TagSummaryRow(
    genre: String?,
    energy: String?,
    vocal: String?,
    status: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summaryText = formatTagSummary(genre, energy, vocal, status)

    Box(
        modifier = modifier.clickable(
            role = Role.Button,
            onClick = onClick
        )
    ) {
        if (summaryText != null) {
            Text(
                text = summaryText,
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Text(
                text = "Add tags",
                color = MusicRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
