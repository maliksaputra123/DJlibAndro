package com.djlibandro.ui

import com.djlibandro.ui.components.motionDurationMs
import org.junit.Assert.assertEquals
import org.junit.Test

class Stage4MotionTest {

    @Test
    fun motionDurationMs_returnsZeroWhenReducedMotionEnabled() {
        assertEquals(0, motionDurationMs(150, reducedMotion = true))
        assertEquals(0, motionDurationMs(300, reducedMotion = true))
        assertEquals(150, motionDurationMs(150, reducedMotion = false))
        assertEquals(0, motionDurationMs(-10, reducedMotion = false))
    }
}
