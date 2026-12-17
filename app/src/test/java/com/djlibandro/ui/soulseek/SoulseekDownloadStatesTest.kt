package com.djlibandro.ui.soulseek

import com.djlibandro.libcore.EventEnvelope
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Test

class SoulseekDownloadStatesTest {
    private fun ev(type: String, dev: String, rid: String, user: String? = null, file: String? = null) =
        EventEnvelope(ts = "1-0000-$dev", dev = dev, type = type, payload = buildJsonObject {
            put("request_id", rid)
            if (user != null) put("user", user)
            if (file != null) put("file", file)
        })

    @Test
    fun requestBecomesDoneOrFailedFromHubEvents() {
        val states = soulseekDownloadStates(
            listOf(
                ev("download.requested", "poco_x8_pro", "r1", "JBFLY", "a.mp3"),
                ev("download.requested", "poco_x8_pro", "r2", "Nano", "b.mp3"),
                ev("download.requested", "poco_x8_pro", "r3", "Slow", "c.mp3"),
                ev("download.done", "pc_utama", "r1"),
                ev("download.failed", "pc_utama", "r2"),
                ev("download.done", "pc_utama", "unknown")
            )
        )
        assertEquals(SoulseekDownloadState.DONE, states["JBFLY|a.mp3"])
        assertEquals(SoulseekDownloadState.FAILED, states["Nano|b.mp3"])
        assertEquals(SoulseekDownloadState.REQUESTED, states["Slow|c.mp3"])
        assertEquals(3, states.size)
    }

    @Test
    fun retryAfterFailureThatSucceedsIsDone() {
        val states = soulseekDownloadStates(
            listOf(
                ev("download.requested", "poco_x8_pro", "r1", "U", "a.mp3"),
                ev("download.failed", "pc_utama", "r1"),
                ev("download.requested", "poco_x8_pro", "r2", "U", "a.mp3"),
                ev("download.done", "pc_utama", "r2")
            )
        )
        assertEquals(SoulseekDownloadState.DONE, states["U|a.mp3"])
    }
}
