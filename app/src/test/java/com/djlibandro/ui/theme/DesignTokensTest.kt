package com.djlibandro.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
        assertEquals(Color(0xFF86868B), TextSecondary)
    }

    @Test
    fun testLinkStatusColorsDoNotCollideWithBrandRed() {
        // PRD Section 12.2: Warna status link: JANGAN PAKAI MERAH (bentrok dengan aksen)
        assertNotEquals(MusicRed, LinkAlive)
        assertNotEquals(MusicRed, LinkDead)
        assertNotEquals(MusicRed, LinkUnverified)
        assertNotEquals(MusicRed, LinkChecking)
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
    }
}
