package com.djlibandro.data.db

import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.data.db.entity.TrackWithLinks
import com.djlibandro.data.db.entity.hasActiveDownloadLink
import com.djlibandro.data.db.entity.isDownloadLinkActive
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackWithLinksTest {

    private fun createTrack(links: List<LinkEntity> = emptyList()): TrackWithLinks {
        val track = TrackEntity(
            id = 1L,
            scTrackId = 100L,
            title = "Test Track",
            artist = "Test Artist",
            permalinkUrl = "https://soundcloud.com/test/track",
            durationMs = 180000,
            state = "inbox",
            addedAt = 1000L,
            stateChangedAt = 1000L
        )
        return TrackWithLinks(track = track, links = links)
    }

    private fun createLink(category: String, status: String): LinkEntity {
        return LinkEntity(
            trackId = 1L,
            url = "https://example.com/download",
            kind = "download_button",
            category = category,
            host = "example.com",
            status = status
        )
    }

    @Test
    fun hasActiveDownloadLink_withoutLinks_returnsFalse() {
        val track = createTrack(links = emptyList())
        assertFalse(track.hasActiveDownloadLink())
    }

    @Test
    fun hasActiveDownloadLink_onlyNonDownloadLinks_returnsFalse() {
        val links = listOf(
            createLink(category = "social", status = "alive"),
            createLink(category = "stream", status = "unchecked")
        )
        val track = createTrack(links = links)
        assertFalse(track.hasActiveDownloadLink())
    }

    @Test
    fun hasActiveDownloadLink_singleDownloadDead_returnsFalse() {
        val links = listOf(
            createLink(category = "download", status = "dead")
        )
        val track = createTrack(links = links)
        assertFalse(track.hasActiveDownloadLink())
    }

    @Test
    fun hasActiveDownloadLink_downloadDeadAndActiveDownload_returnsTrue() {
        val links = listOf(
            createLink(category = "download", status = "dead"),
            createLink(category = "download", status = "alive")
        )
        val track = createTrack(links = links)
        assertTrue(track.hasActiveDownloadLink())
    }

    @Test
    fun hasActiveDownloadLink_downloadStatusOkOrUnchecked_returnsTrue() {
        val trackOk = createTrack(links = listOf(createLink(category = "download", status = "ok")))
        assertTrue(trackOk.hasActiveDownloadLink())

        val trackUnchecked = createTrack(links = listOf(createLink(category = "download", status = "unchecked")))
        assertTrue(trackUnchecked.hasActiveDownloadLink())
    }

    @Test
    fun isDownloadLinkActive_handlesNullStatusOkAndUnchecked() {
        // download status null -> true
        assertTrue(isDownloadLinkActive("download", null))
        // download status "ok" -> true
        assertTrue(isDownloadLinkActive("download", "ok"))
        // download status "unchecked" -> true
        assertTrue(isDownloadLinkActive("download", "unchecked"))
        // download status "alive" -> true
        assertTrue(isDownloadLinkActive("download", "alive"))
        // download status "dead" -> false
        assertFalse(isDownloadLinkActive("download", "dead"))
        // non-download with null status -> false
        assertFalse(isDownloadLinkActive("social", null))
        // null category with active status -> false
        assertFalse(isDownloadLinkActive(null, "alive"))
    }
}
