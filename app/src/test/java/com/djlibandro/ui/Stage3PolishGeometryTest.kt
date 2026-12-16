package com.djlibandro.ui

import com.djlibandro.ui.components.adaptiveFullArtworkSizeDp
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage3PolishGeometryTest {

    @Test
    fun adaptiveFullArtwork_fitsControlsOnPocoAndCompact360x640AtFont20() {
        // Poco X8 Pro 390x848 @ 1.0x: full width (340dp) fits comfortably
        val pocoNormal = adaptiveFullArtworkSizeDp(390f, 848f, 1.0f)
        assertTrue("Expected ~340dp on Poco 1.0x, got $pocoNormal", pocoNormal in 339f..341f)

        // Poco X8 Pro 390x848 @ 2.0x: leaves >= 358dp for title/scrubber/transport/volume
        val pocoFont20 = adaptiveFullArtworkSizeDp(390f, 848f, 2.0f)
        assertTrue("Expected artwork <= 340dp on Poco 2.0x, got $pocoFont20", pocoFont20 <= 340f)
        assertTrue("Expected >= 350dp remaining on Poco 2.0x", 848f - pocoFont20 >= 350f)

        // J7 Prime 360x640 @ 1.0x and 2.0x: shrinks artwork so Shuffle + transport + volume stay visible
        val j7Normal = adaptiveFullArtworkSizeDp(360f, 640f, 1.0f)
        assertTrue("Expected <= 310dp on 360x640 1.0x, got $j7Normal", j7Normal <= 310f)
        assertTrue("Expected >= 290dp remaining on 360x640 1.0x", 640f - j7Normal >= 290f)

        val j7Font20 = adaptiveFullArtworkSizeDp(360f, 640f, 2.0f)
        assertTrue("Expected smaller artwork at 2.0x on 360x640, got $j7Font20", j7Font20 < j7Normal)
        assertTrue("Expected >= 350dp remaining on 360x640 2.0x", 640f - j7Font20 >= 350f)
    }
}
