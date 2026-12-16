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
val TextSecondary = Color(0xFF8D8D93)   // repo: Palette.textSecondary (dark)
val TextTertiary = Color(0xFF808080)    // repo: Palette.textTertiary (dark)

// Repo Sim-Radio Palette tokens
val ArtworkBackground = Color(0xFF272729)
val ArtworkBorder = Color(0x33FFFFFF)
val ButtonBackground = Color(0xFF1C1C1F)
val StrokeGray = Color(0xFF464549)      // repo: Palette.stroke (dark)
val RowPressed = Color(0xFF3A3A3C)      // abu sistem iOS (systemGray4 dark)
val PlayerVeil = Color(0x66666666)      // white 0.4 @ 0.4 (Sim-Radio)
val PlayerTranslucent = Color(0xD0C8C8C8) // white 0.784 @ 0.816

// Brand Accent
val MusicRed = Color(0xFFFA243C)
val MusicRedDeep = Color(0xFFD6143A)
val ActiveRowTint = Color(0x1AFA243C) // MusicRed 10%, estimasi (F7-P5)

// Status Link Indicators (Never use red as link status to avoid collision with accent)
val LinkAlive = Color(0xFF30D158)          // Soft green
val LinkDead = Color(0xFF636366)           // Dim muted grey
val LinkUnverified = Color(0xFF8E8E93)     // Question grey
val LinkChecking = Color(0xFF0A84FF)       // Subtle blue
val LinkCheckingMuted = Color(0xFF86868B)  // Muted grey checking label in track lists

// Component surface & semantic tokens
val SegmentedTrack = Color(0xFF1C1C1E)
val SegmentedThumb = Color(0xFF636366)
val EnergyCardSelectedBg = Color(0xFF2C1619)
val ChevronMuted = Color(0xFF6E6E73)       // >= 4.1:1 contrast on BgBlack
val PureWhite = Color(0xFFFFFFFF)
val PureBlack = Color(0xFF000000)
val OnAccent = Color(0xFFFFFFFF)
val ArtworkOverlay = Color(0x66000000)     // 40% dark scrim over artwork for active/selected states
