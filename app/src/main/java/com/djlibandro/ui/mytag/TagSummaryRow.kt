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

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.djlibandro.R
import com.djlibandro.ui.theme.RadiusPill

fun formatTagSummary(genre: String?, energy: String?, vocal: String?, status: String?): String? {
    if (genre == null && energy == null && vocal == null && (status == null || status == "Untested")) {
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
        modifier = modifier
            .clip(RadiusPill)
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(vertical = 2.dp)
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
                text = stringResource(R.string.mytag_add_tags),
                color = MusicRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
