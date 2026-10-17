package com.djlibandro.data.soundcloud

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArtworkUtilsTest {

    @Test
    fun testToThumbnailUrl_with500x500_replacesWithLarge() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t500x500.jpg"
        val expected = "https://i1.sndcdn.com/artworks-000123456789-abcdef-large.jpg"
        assertEquals(expected, original.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_withOriginal_replacesWithLarge() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-original.jpg"
        val expected = "https://i1.sndcdn.com/artworks-000123456789-abcdef-large.jpg"
        assertEquals(expected, original.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_withPngExtension_replacesCorrectly() {
        val original = "https://i1.sndcdn.com/avatars-000987654321-ghijkl-t500x500.png"
        val expected = "https://i1.sndcdn.com/avatars-000987654321-ghijkl-large.png"
        assertEquals(expected, original.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_alreadyLarge_remainsUnchanged() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-large.jpg"
        assertEquals(original, original.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_customHost_remainsUnchanged() {
        val original = "https://example.com/cover.jpg"
        assertEquals(original, original.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_withCropAvatar_replacesWithLarge() {
        val original = "https://i1.sndcdn.com/avatars-000987654321-ghijkl-crop.jpg"
        val expected = "https://i1.sndcdn.com/avatars-000987654321-ghijkl-large.jpg"
        assertEquals(expected, original.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_with300x300_replacesWithLarge() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t300x300.png"
        val expected = "https://i1.sndcdn.com/artworks-000123456789-abcdef-large.png"
        assertEquals(expected, original.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_withQueryParams_replacesCorrectly() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t500x500?version=123"
        val expected = "https://i1.sndcdn.com/artworks-000123456789-abcdef-large?version=123"
        assertEquals(expected, original.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_nullInput_returnsNull() {
        val nullStr: String? = null
        assertNull(nullStr.toThumbnailUrl())
    }

    @Test
    fun testToThumbnailUrl_emptyInput_returnsEmpty() {
        assertEquals("", "".toThumbnailUrl())
    }

    @Test
    fun testToLargeArtworkUrl_withLarge_replacesWith500x500() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-large.jpg"
        val expected = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t500x500.jpg"
        assertEquals(expected, original.toLargeArtworkUrl())
    }

    @Test
    fun testToLargeArtworkUrl_withCrop_replacesWith500x500() {
        val original = "https://i1.sndcdn.com/avatars-000987654321-ghijkl-crop.jpg"
        val expected = "https://i1.sndcdn.com/avatars-000987654321-ghijkl-t500x500.jpg"
        assertEquals(expected, original.toLargeArtworkUrl())
    }

    @Test
    fun testToLargeArtworkUrl_withOriginal_replacesWith500x500() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-original.jpg"
        val expected = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t500x500.jpg"
        assertEquals(expected, original.toLargeArtworkUrl())
    }

    @Test
    fun testToLargeArtworkUrl_with300x300_replacesWith500x500() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t300x300.png"
        val expected = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t500x500.png"
        assertEquals(expected, original.toLargeArtworkUrl())
    }

    @Test
    fun testToLargeArtworkUrl_already500x500_remainsUnchanged() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t500x500.jpg"
        assertEquals(original, original.toLargeArtworkUrl())
    }

    @Test
    fun testToLargeArtworkUrl_withQueryParams_replacesCorrectly() {
        val original = "https://i1.sndcdn.com/artworks-000123456789-abcdef-large.jpg?version=123"
        val expected = "https://i1.sndcdn.com/artworks-000123456789-abcdef-t500x500.jpg?version=123"
        assertEquals(expected, original.toLargeArtworkUrl())
    }

    @Test
    fun testToLargeArtworkUrl_nullInput_returnsNull() {
        val nullStr: String? = null
        assertNull(nullStr.toLargeArtworkUrl())
    }

    @Test
    fun testToLargeArtworkUrl_emptyInput_returnsEmpty() {
        assertEquals("", "".toLargeArtworkUrl())
    }
}
