package com.djlibandro.ui.components

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Debug-only recomposition counter hook (stripped completely by R8 when BuildConfig.DEBUG == false).
 * Used exclusively by structural recomposition regression tests (W1 H2/H4).
 */
internal val LocalRecompositionObserver = staticCompositionLocalOf<((String) -> Unit)?> { null }
