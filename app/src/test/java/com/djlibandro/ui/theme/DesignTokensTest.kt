package com.djlibandro.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DesignTokensTest {

    @Test
    fun testCoreColorTokens() {
        assertEquals(Color(0xFF000000), BgBlack)
        assertEquals(Color(0xFF1D1D1F), SurfaceDark)
        assertEquals(Color(0xFF2C2C2E), SurfaceRaised)
        assertEquals(Color(0xFFFA243C), MusicRed)
        assertEquals(Color(0xFFF5F5F7), TextPrimary)
        // Updated for FIX-4 (Sim-Radio Palette.textSecondary dark)
        assertEquals(Color(0xFF8D8D93), TextSecondary)
        assertEquals(Color(0xFF808080), TextTertiary)
        assertEquals(Color(0xFF272729), ArtworkBackground)
        assertEquals(Color(0x33FFFFFF), ArtworkBorder)
        assertEquals(Color(0xFF1C1C1F), ButtonBackground)
        assertEquals(Color(0xFF464549), StrokeGray)
        assertEquals(Color(0xFF3A3A3C), RowPressed)
        assertEquals(Color(0x66666666), PlayerVeil)
        assertEquals(Color(0xD0C8C8C8), PlayerTranslucent)
    }

    @Test
    fun testLinkStatusColorsDoNotCollideWithBrandRed() {
        // PRD Section 12.2: Warna status link: JANGAN PAKAI MERAH (bentrok dengan aksen)
        assertNotEquals(MusicRed, LinkAlive)
        assertNotEquals(MusicRed, LinkDead)
        assertNotEquals(MusicRed, LinkUnverified)
        assertNotEquals(MusicRed, LinkChecking)
        assertNotEquals(MusicRed, LinkCheckingMuted)
        assertEquals(Color(0xFF86868B), LinkCheckingMuted)
        assertEquals(Color(0xFF1C1C1E), SegmentedTrack)
        assertEquals(Color(0xFF2C1619), EnergyCardSelectedBg)
    }

    @Test
    fun testShapeTokens() {
        // PRD Section 12.2: radius-sm / md / lg / pill = 10 / 18 / 30 / 980
        val size = androidx.compose.ui.geometry.Size(1000f, 1000f)
        val density = androidx.compose.ui.unit.Density(1f)
        assertEquals(10f, RadiusSm.topStart.toPx(size, density), 0.01f)
        assertEquals(18f, RadiusMd.topStart.toPx(size, density), 0.01f)
        assertEquals(30f, RadiusLg.topStart.toPx(size, density), 0.01f)
        assertEquals(980f, RadiusPill.topStart.toPx(size, density), 0.01f)
        assertEquals(24f, RadiusMiniPlayer.topStart.toPx(size, density), 0.01f)
        assertEquals(5f, RadiusArtworkRow.topStart.toPx(size, density), 0.01f)
        assertEquals(5.dp, RadiusArtworkMini)
        assertEquals(10.dp, RadiusArtworkFull)
    }

    @Test
    fun testDimensTokens() {
        assertEquals(48.dp, ScreenHeaderHeight)
        assertEquals(40.dp, HeaderPillHeight)
        assertEquals(108.dp, HeaderPillWidth)
        assertEquals(108.dp, ActionPillWidth)
        assertEquals(8.dp, ActionPillGap)
        assertEquals(30.dp, TabBarFadeHeight)
        assertEquals(56.dp, TabBarRowHeight)
        assertEquals(48.dp, MiniPlayerHeight)
        assertEquals(6.dp, MiniPlayerGap)
        assertEquals(300, PlayerAnimMillis)
    }

    @Test
    fun testFix6DimensTokens() {
        assertEquals(44.dp, NavBarHeight)
        assertEquals(52.dp, LargeTitleRowHeight)
        assertEquals(48.dp, RowArtworkSize)
        assertEquals(6.dp, RowArtworkRadius)
        assertEquals(7.dp, RowVerticalPadding)
        assertEquals(16.dp, RowHorizontalPadding)
        assertEquals(12.dp, RowArtworkGap)
        assertEquals(0.5.dp, HairlineThickness)
        assertEquals(32.dp, SegmentedHeight)
        assertEquals(9.dp, SegmentedRadius)
        assertEquals(44.dp, TextButtonMinHeight)
        assertEquals(36.dp, MiniArtworkSize)
        assertEquals(7.dp, MiniArtworkRadius)
        assertEquals(438.65f, PlayerSpringStiffness, 0.001f)
        assertEquals(1f, PlayerSpringDampingRatio, 0.001f)
        assertEquals(24.dp, PlayerDragCornerDp)
        val expectedStiffness = Math.pow((2 * Math.PI / 0.3), 2.0).toFloat()
        assertEquals(expectedStiffness, PlayerSpringStiffness, 0.01f)
    }

    @Test
    fun testFix6TypographyTokens() {
        assertEquals(34.sp, LargeTitle.fontSize)
        assertEquals(17.sp, NavTitle.fontSize)
        assertEquals(20.sp, SectionTitle.fontSize)
        assertEquals(16.sp, RowTitle.fontSize)
        assertEquals(14.sp, RowSubtitle.fontSize)
        assertEquals(17.sp, NavButton.fontSize)
        assertEquals(MusicRed, NavButton.color)
    }

    @Test
    fun testRowHeightAndHairlineStartCalculation() {
        // Baris lagu: padding (7dp atas + 7dp bawah) + artwork (48dp) = 62dp
        val rowHeight = RowVerticalPadding * 2 + RowArtworkSize
        assertEquals(62.dp, rowHeight)

        // Hairline start offset: padding horizontal (16dp) + artwork (48dp) + gap (12dp) = 76dp
        val hairlineStart = RowHorizontalPadding + RowArtworkSize + RowArtworkGap
        assertEquals(76.dp, hairlineStart)
    }

    @Test
    fun testArtworkLargeRequestPx() {
        assertEquals(500, com.djlibandro.ui.components.ArtworkLargeRequestPx)
    }
}

