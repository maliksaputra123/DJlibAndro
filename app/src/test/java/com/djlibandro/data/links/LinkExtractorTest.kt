package com.djlibandro.data.links

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkExtractorTest {

    private val extractor = LinkExtractor()

    @Test
    fun extractDownloadButton_createsDownloadCategoryLink() {
        val links = extractor.extractLinks(
            trackId = 101L,
            downloadable = true,
            downloadUrl = "https://api-v2.soundcloud.com/tracks/123/download",
            purchaseUrl = null,
            description = null,
            permalinkUrl = "https://soundcloud.com/artist/track-name"
        )

        assertEquals(1, links.size)
        val link = links[0]
        assertEquals(101L, link.trackId)
        assertEquals("download_button", link.kind)
        assertEquals("download", link.category)
        assertEquals("soundcloud.com", link.host)
        assertEquals("unchecked", link.status)
    }

    @Test
    fun extractBuyLink_createsBuyLink() {
        val links = extractor.extractLinks(
            trackId = 102L,
            downloadable = false,
            downloadUrl = null,
            purchaseUrl = "https://hypeddit.com/track/xyz123",
            description = null,
            permalinkUrl = "https://soundcloud.com/artist/track-2"
        )

        assertEquals(1, links.size)
        val link = links[0]
        assertEquals("buy_link", link.kind)
        assertEquals("download", link.category)
        assertEquals("hypeddit.com", link.host)
        assertEquals("https://hypeddit.com/track/xyz123", link.url)
    }

    @Test
    fun extractDescriptionLinks_cleansTrailingPunctuation() {
        val desc = """
            Free download here: (https://hypeddit.com/track/free-dl).
            Check mirror: https://www.dropbox.com/s/xyz/tune.wav, or https://drive.google.com/file/d/123!
        """.trimIndent()

        val links = extractor.extractLinks(
            trackId = 103L,
            downloadable = false,
            downloadUrl = null,
            purchaseUrl = null,
            description = desc,
            permalinkUrl = "https://soundcloud.com/artist/track-3"
        )

        assertEquals(3, links.size)
        val urls = links.map { it.url }
        assertTrue(urls.contains("https://hypeddit.com/track/free-dl"))
        assertTrue(urls.contains("https://www.dropbox.com/s/xyz/tune.wav"))
        assertTrue(urls.contains("https://drive.google.com/file/d/123"))
    }

    @Test
    fun extractLinks_separatesSocialLinksIntoSocialCategory() {
        val desc = """
            Follow me on Instagram: https://instagram.com/djartist
            Twitter/X: https://x.com/djartist
            Spotify: https://open.spotify.com/artist/12345
            SoundCloud: https://soundcloud.com/djartist
            Download link: https://pumpyoursound.com/f/track-123
        """.trimIndent()

        val links = extractor.extractLinks(
            trackId = 104L,
            downloadable = false,
            downloadUrl = null,
            purchaseUrl = null,
            description = desc,
            permalinkUrl = "https://soundcloud.com/artist/track-4"
        )

        val downloadLinks = links.filter { it.category == "download" }
        val socialLinks = links.filter { it.category == "social" }

        assertEquals(2, downloadLinks.size)
        val downloadHosts = downloadLinks.map { it.host }.toSet()
        assertTrue(downloadHosts.contains("pumpyoursound.com"))
        assertTrue(downloadHosts.contains("soundcloud.com"))

        assertEquals(3, socialLinks.size)
        val socialHosts = socialLinks.map { it.host }.toSet()
        assertTrue(socialHosts.contains("instagram.com"))
        assertTrue(socialHosts.contains("x.com"))
        assertTrue(socialHosts.contains("spotify.com") || socialHosts.contains("open.spotify.com"))
        assertFalse(socialHosts.contains("soundcloud.com"))
    }

    @Test
    fun extractLinks_deduplicatesIdenticalUrls() {
        val desc = "Download: https://hypeddit.com/abc https://hypeddit.com/abc"
        val links = extractor.extractLinks(
            trackId = 105L,
            downloadable = false,
            downloadUrl = null,
            purchaseUrl = "https://hypeddit.com/abc",
            description = desc,
            permalinkUrl = "https://soundcloud.com/artist/track-5"
        )

        // buy_link takes precedence or only one entry per URL
        assertEquals(1, links.size)
        assertEquals("buy_link", links[0].kind)
    }

    @Test
    fun isSocialHost_correctlyIdentifiesDomainsWithoutSubdomainFalsePositives() {
        assertTrue(extractor.isSocialHost("instagram.com"))
        assertTrue(extractor.isSocialHost("www.instagram.com"))
        assertTrue(extractor.isSocialHost("x.com"))
        assertTrue(extractor.isSocialHost("twitter.com"))
        assertTrue(extractor.isSocialHost("tiktok.com"))
        assertTrue(extractor.isSocialHost("open.spotify.com"))

        // False positive tests
        assertFalse(extractor.isSocialHost("soundcloud.com"))
        assertFalse(extractor.isSocialHost("dropbox.com"))
        assertFalse(extractor.isSocialHost("pumpyoursound.com"))
        assertFalse(extractor.isSocialHost("hypeddit.com"))
        assertFalse(extractor.isSocialHost("drive.google.com"))
    }

    @Test
    fun extractLinks_ignoresSelfPermalinkInDescription() {
        val permalink = "https://soundcloud.com/artist/my-track"
        val desc = "Listen to my track: $permalink and dl: https://mediafire.com/file123"
        val links = extractor.extractLinks(
            trackId = 106L,
            downloadable = false,
            downloadUrl = null,
            purchaseUrl = null,
            description = desc,
            permalinkUrl = permalink
        )
        val urls = links.map { it.url }
        assertFalse(urls.contains(permalink))
        assertTrue(urls.contains("https://mediafire.com/file123"))
    }

    @Test
    fun extractDownloadButton_nullDownloadUrl_doesNotFabricateLink() {
        // PRD 3.5 & 9.1: Do not invent URLs if download_url is null
        val links = extractor.extractLinks(
            trackId = 106L,
            downloadable = true,
            downloadUrl = null,
            purchaseUrl = null,
            description = null,
            permalinkUrl = "https://soundcloud.com/artist/track-6"
        )
        assertEquals(0, links.size)
    }

    @Test
    fun extractDescriptionLinks_stripsEnclosingBracketsAndQuotes() {
        val desc = """
            Download [https://hypeddit.com/track/bracket]
            Listen {https://hypeddit.com/track/brace}
            Quoted “https://hypeddit.com/track/curlyquote”
        """.trimIndent()

        val links = extractor.extractLinks(
            trackId = 107L,
            downloadable = false,
            downloadUrl = null,
            purchaseUrl = null,
            description = desc,
            permalinkUrl = "https://soundcloud.com/artist/track-7"
        )

        assertEquals(3, links.size)
        val urls = links.map { it.url }
        assertTrue(urls.contains("https://hypeddit.com/track/bracket"))
        assertTrue(urls.contains("https://hypeddit.com/track/brace"))
        assertTrue(urls.contains("https://hypeddit.com/track/curlyquote"))
    }

    @Test
    fun isSocialHost_recognizesShortDomains() {
        assertTrue(extractor.isSocialHost("youtu.be"))
        assertTrue(extractor.isSocialHost("t.co"))
        assertTrue(extractor.isSocialHost("instagr.am"))
        assertTrue(extractor.isSocialHost("fb.me"))
    }
}
