package com.djlibandro.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Apple Music Dark Mode Design Tokens (PRD Section 12).
 * Single action accent: Music Red #FA243C.
 */
val BgBlack = Color(0xFF000000)
val SurfaceDark = Color(0xFF1D1D1F)
val SurfaceRaised = Color(0xFF2C2C2E)
val SurfaceCard = Color(0xFF161618)
val Hairline = Color(0xFF38383A)
val HairlineSubtle = Color(0x33FFFFFF)

// Typography
val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xFF86868B)
val TextTertiary = Color(0xFF6E6E73)

// Brand Accent
val MusicRed = Color(0xFFFA243C)
val MusicRedDeep = Color(0xFFD6143A)

// Status Link Indicators (Never use red as link status to avoid collision with accent)
val LinkAlive = Color(0xFF30D158)        // Soft green
val LinkDead = Color(0xFF636366)         // Dim muted grey
val LinkUnverified = Color(0xFF8E8E93)   // Question grey
val LinkChecking = Color(0xFF0A84FF)     // Subtle blue
