package com.djlibandro

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationBackStackTest {

    @Test
    fun popBackStackSafely_neverEmptiesRootEntryOnRapidBack() {
        val stack = mutableListOf("Home", "Sources", "Settings")

        assertTrue(popBackStackSafely(stack))
        assertEquals(listOf("Home", "Sources"), stack)

        assertTrue(popBackStackSafely(stack))
        assertEquals(listOf("Home"), stack)

        // Rapid extra back presses must leave root intact
        repeat(10) {
            assertFalse(popBackStackSafely(stack))
            assertEquals(listOf("Home"), stack)
        }
    }
}
