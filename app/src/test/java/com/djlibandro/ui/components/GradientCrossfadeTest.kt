package com.djlibandro.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class GradientCrossfadeTest {

    @Test
    fun testGradientCrossfadeAlphas() {
        // (0f) = (1f, 0f)
        assertEquals(Pair(1f, 0f), gradientCrossfadeAlphas(0f))

        // (0.31f) = (1f, 0.31f)
        val (oldAlpha031, newAlpha031) = gradientCrossfadeAlphas(0.31f)
        assertEquals(1f, oldAlpha031, 0.0001f)
        assertEquals(0.31f, newAlpha031, 0.0001f)

        // (1f) = (1f, 1f)
        assertEquals(Pair(1f, 1f), gradientCrossfadeAlphas(1f))

        // Negative values clamped to 0f
        assertEquals(Pair(1f, 0f), gradientCrossfadeAlphas(-1f))

        // Values > 1f clamped to 1f
        assertEquals(Pair(1f, 1f), gradientCrossfadeAlphas(2f))

        // Invariant: oldAlpha must ALWAYS be 1f across any fade progress
        val testSteps = listOf(-10f, -0.5f, 0f, 0.01f, 0.25f, 0.5f, 0.75f, 0.99f, 1f, 1.5f, 100f)
        for (step in testSteps) {
            val (oldAlpha, _) = gradientCrossfadeAlphas(step)
            assertEquals("oldAlpha must always be 1f at step $step", 1f, oldAlpha, 0.0f)
        }
    }
}
