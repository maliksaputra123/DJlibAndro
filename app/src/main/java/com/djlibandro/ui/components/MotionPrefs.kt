package com.djlibandro.ui.components

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Checks whether the system "Remove animations" accessibility setting is active
 * (Settings.Global.ANIMATOR_DURATION_SCALE == 0f).
 */
fun isReducedMotionEnabled(context: Context): Boolean {
    val scale = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    }.getOrDefault(1f)
    return scale == 0f
}

/**
 * Pure helper returning 0ms when reduced motion is active so callers collapse
 * transitions cleanly without duplicating checks.
 */
fun motionDurationMs(defaultMs: Int, reducedMotion: Boolean): Int =
    if (reducedMotion) 0 else defaultMs.coerceAtLeast(0)

val LocalReducedMotion = staticCompositionLocalOf { false }
