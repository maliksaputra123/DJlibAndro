package com.djlibandro.ui.components

import com.djlibandro.data.db.entity.LinkEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class LinkDisplayStateTest {

    @Test
    fun testLinkDisplayState() {
        val now = 100_000L

        // unchecked + null -> UNVERIFIED
        assertEquals(LinkDisplayState.UNVERIFIED, linkDisplayState("unchecked", null, now))

        // unchecked + now - 5s -> CHECKING
        assertEquals(LinkDisplayState.CHECKING, linkDisplayState("unchecked", now - 5_000L, now))

        // unchecked + now - 31s -> UNVERIFIED
        assertEquals(LinkDisplayState.UNVERIFIED, linkDisplayState("unchecked", now - 31_000L, now))

        // alive -> ALIVE
        assertEquals(LinkDisplayState.ALIVE, linkDisplayState("alive", null, now))
        assertEquals(LinkDisplayState.ALIVE, linkDisplayState("alive", now - 5_000L, now))

        // dead -> DEAD
        assertEquals(LinkDisplayState.DEAD, linkDisplayState("dead", null, now))
        assertEquals(LinkDisplayState.DEAD, linkDisplayState("dead", now - 5_000L, now))

        // checkedAt in the future -> UNVERIFIED
        assertEquals(LinkDisplayState.UNVERIFIED, linkDisplayState("unchecked", now + 5_000L, now))

        // blocked / error -> UNVERIFIED
        assertEquals(LinkDisplayState.UNVERIFIED, linkDisplayState("blocked", now - 5_000L, now))
        assertEquals(LinkDisplayState.UNVERIFIED, linkDisplayState("error", now - 5_000L, now))
    }

    @Test
    fun testResolveLinkStateAndCountWithNowMs() {
        val now = 100_000L

        // Unchecked links with checkedAt = null are UNVERIFIED, not checking
        val unverifiedLinks = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "unchecked", checkedAt = null)
        )
        assertEquals(Pair("unverified", 1), resolveLinkStateAndCount(unverifiedLinks, now))

        // In-flight checking within 30s
        val inFlightLinks = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "unchecked", checkedAt = now - 5_000L)
        )
        assertEquals(Pair("checking", 1), resolveLinkStateAndCount(inFlightLinks, now))

        // Expired in-flight (> 30s)
        val expiredLinks = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "unchecked", checkedAt = now - 35_000L)
        )
        assertEquals(Pair("unverified", 1), resolveLinkStateAndCount(expiredLinks, now))

        // Mixed unchecked and dead links (must resolve to unverified with total count)
        val mixedUncheckedAndDead = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "unchecked", checkedAt = null),
            LinkEntity(id = 2, trackId = 1, host = "toneden.io", url = "https://toneden.io/2", kind = "download_button", category = "download", status = "dead", checkedAt = null)
        )
        assertEquals(Pair("unverified", 2), resolveLinkStateAndCount(mixedUncheckedAndDead, now))

        // Mixed unchecked and alive links (alive takes precedence)
        val mixedUncheckedAndAlive = listOf(
            LinkEntity(id = 1, trackId = 1, host = "hypeddit.com", url = "https://hypeddit.com/1", kind = "download_button", category = "download", status = "unchecked", checkedAt = null),
            LinkEntity(id = 2, trackId = 1, host = "toneden.io", url = "https://toneden.io/2", kind = "download_button", category = "download", status = "alive", checkedAt = null)
        )
        assertEquals(Pair("alive", 2), resolveLinkStateAndCount(mixedUncheckedAndAlive, now))
    }
}
