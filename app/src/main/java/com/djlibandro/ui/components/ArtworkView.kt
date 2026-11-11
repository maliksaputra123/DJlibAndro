// Adapted from Sim-Radio-SwiftUI (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.djlibandro.ui.theme.ArtworkBackground
import com.djlibandro.ui.theme.ArtworkBorder
import com.djlibandro.ui.theme.TextSecondary

/**
 * Shared artwork component following Sim-Radio ArtworkView:
 * - Corner radius (default 5.dp for rows/mini, 10.dp for full player)
 * - Background: #272729 (ArtworkBackground)
 * - Border: 0.5.dp 20% white (ArtworkBorder)
 * - Placeholder: MusicNote icon
 * - Overlay slot for playing activity indicator or custom overlay
 */
@Composable
fun ArtworkView(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp? = null,
    cornerRadius: Dp = 5.dp,
    placeholderIcon: ImageVector = Icons.Default.MusicNote,
    placeholderMemoryCacheKey: String? = null,
    contentDescription: String? = null,
    overlayContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val sizeModifier = if (size != null) Modifier.size(size) else Modifier
    val context = androidx.compose.ui.platform.LocalContext.current

    Box(
        modifier = modifier
            .then(sizeModifier)
            .clip(shape)
            .background(ArtworkBackground)
            .border(width = 0.5.dp, color = ArtworkBorder, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        if (!artworkUrl.isNullOrBlank()) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val targetPx = if (size != null) with(density) { size.roundToPx().coerceAtLeast(1) } else 0
            val enableCrossfade = size == null || size > 72.dp
            val model = androidx.compose.runtime.remember(artworkUrl, placeholderMemoryCacheKey, targetPx, enableCrossfade) {
                coil.request.ImageRequest.Builder(context)
                    .data(artworkUrl)
                    .apply {
                        if (targetPx > 0) {
                            size(targetPx, targetPx)
                        }
                        if (!placeholderMemoryCacheKey.isNullOrBlank()) {
                            placeholderMemoryCacheKey(placeholderMemoryCacheKey)
                        }
                    }
                    .crossfade(enableCrossfade)
                    .build()
            }
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val iconSize = if (size != null) (size * 0.45f).coerceAtLeast(14.dp) else 24.dp
            Icon(
                imageVector = placeholderIcon,
                contentDescription = contentDescription,
                tint = TextSecondary,
                modifier = Modifier.size(iconSize)
            )
        }

        if (overlayContent != null) {
            overlayContent()
        }
    }
}
