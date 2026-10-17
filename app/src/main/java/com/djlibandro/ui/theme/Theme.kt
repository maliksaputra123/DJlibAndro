package com.djlibandro.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val AppleMusicDarkColorScheme = darkColorScheme(
    primary = MusicRed,
    onPrimary = TextPrimary,
    primaryContainer = MusicRedDeep,
    onPrimaryContainer = TextPrimary,
    secondary = MusicRed,
    onSecondary = TextPrimary,
    background = BgBlack,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = Hairline,
    outlineVariant = HairlineSubtle
)

@Composable
fun DjlibandroTheme(
    content: @Composable () -> Unit
) {
    // App is strictly dark mode (PRD Section 2.2 / 12)
    val colorScheme = AppleMusicDarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = BgBlack.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = BgBlack.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DjlibandroTypography,
        shapes = DjlibandroShapes,
        content = content
    )
}
