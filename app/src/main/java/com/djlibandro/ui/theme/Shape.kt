package com.djlibandro.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Shape tokens matching PRD Section 12 & Apple Music spec:
 * radius 10 / 18 / 30 / pill 980dp.
 */
val RadiusXs = RoundedCornerShape(7.dp)
val RadiusItem = RoundedCornerShape(8.dp)
val RadiusSm = RoundedCornerShape(10.dp)
val RadiusCard = RoundedCornerShape(12.dp)
val RadiusMd = RoundedCornerShape(18.dp)
val RadiusLg = RoundedCornerShape(30.dp)
val RadiusPill = RoundedCornerShape(980.dp)
val RadiusMiniPlayer = RoundedCornerShape(24.dp)
val RadiusArtworkRow = RoundedCornerShape(5.dp)
val RadiusArtworkMini = 5.dp
val RadiusArtworkFull = 10.dp

val DjlibandroShapes = Shapes(
    extraSmall = RadiusSm,
    small = RadiusSm,
    medium = RadiusMd,
    large = RadiusLg,
    extraLarge = RadiusMd
)

