package com.djlibandro.ui.components

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.djlibandro.ui.theme.ArtworkBackground
import kotlin.math.roundToInt

const val ArtworkLargeRequestPx = 500

fun artworkLargeRequest(context: Context, largeUrl: String, thumbKey: String?): ImageRequest =
    ImageRequest.Builder(context)
        .data(largeUrl)
        .size(ArtworkLargeRequestPx)
        .apply { if (!thumbKey.isNullOrBlank()) placeholderMemoryCacheKey(thumbKey) }
        .crossfade(120)
        .listener(
            onStart = { com.djlibandro.ui.diag.PlayerDiag.log("ART", "onStart kind=large") },
            onSuccess = { _, result ->
                com.djlibandro.ui.diag.PlayerDiag.log(
                    "ART",
                    "onSuccess kind=large px=${result.drawable.intrinsicWidth}x${result.drawable.intrinsicHeight}"
                )
            },
            onError = { _, error ->
                com.djlibandro.ui.diag.PlayerDiag.log("ART", "onError kind=large msg=${error.throwable.message}")
            }
        )
        .build()

/**
 * Single morphing artwork component adapting continuously between mini player capsule and full screen player.
 * Rect, corner radius, and shadow elevation are evaluated only in layout/draw lambdas without triggering recomposition per frame.
 */
@Composable
fun MorphingArtwork(
    url: String?,
    placeholderKey: String?,
    rect: () -> PlayerArtworkRect,
    radius: () -> Float,
    shadowElevation: () -> Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageRequest = remember(url, placeholderKey) {
        if (!url.isNullOrBlank()) {
            artworkLargeRequest(context, url, placeholderKey)
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .offset {
                val r = rect()
                IntOffset(r.left.roundToInt(), r.top.roundToInt())
            }
            .layout { measurable, _ ->
                val r = rect()
                val w = r.width.roundToInt().coerceAtLeast(1)
                val h = r.height.roundToInt().coerceAtLeast(1)
                val placeable = measurable.measure(Constraints.fixed(w, h))
                layout(w, h) {
                    placeable.place(0, 0)
                }
            }
            .graphicsLayer {
                val r = radius().coerceAtLeast(0f)
                val s = shadowElevation().coerceAtLeast(0f)
                this.shadowElevation = s
                shape = RoundedCornerShape(r)
                clip = false
                spotShadowColor = Color.Black.copy(alpha = 0.33f)
                ambientShadowColor = Color.Black.copy(alpha = 0.33f)
            }
            .graphicsLayer {
                val r = radius().coerceAtLeast(0f)
                shape = RoundedCornerShape(r)
                clip = true
            }
            .drawWithContent {
                drawContent()
                val r = radius().coerceAtLeast(0f)
                val strokeWidth = 0.5.dp.toPx()
                val halfStroke = strokeWidth / 2f
                if (size.width > strokeWidth && size.height > strokeWidth) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.2f),
                        topLeft = Offset(halfStroke, halfStroke),
                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                        cornerRadius = CornerRadius((r - halfStroke).coerceAtLeast(0f), (r - halfStroke).coerceAtLeast(0f)),
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .background(ArtworkBackground)
        )
    }
}
