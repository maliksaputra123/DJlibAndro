package com.djlibandro.data.soundcloud

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundCloudUrlHelperTest {

    @Test
    fun sanitizeUrl_removesQueryParamsAndNormalizesMobile() {
        assertEquals(
            "https://soundcloud.com/artist/likes",
            SoundCloudUrlHelper.sanitizeUrl("https://m.soundcloud.com/artist/likes?si=12345&utm_source=clipboard")
        )
        assertEquals(
            "https://soundcloud.com/artist/track",
            SoundCloudUrlHelper.sanitizeUrl("m.soundcloud.com/artist/track")
        )
        assertEquals(
            "https://soundcloud.com/artist",
            SoundCloudUrlHelper.sanitizeUrl("soundcloud.com/artist/")
        )
    }

    @Test
    fun isPersonalYouUrl_detectsYouUrlsCorrectly() {
        assertTrue(SoundCloudUrlHelper.isPersonalYouUrl("https://soundcloud.com/you/likes"))
        assertTrue(SoundCloudUrlHelper.isPersonalYouUrl("https://m.soundcloud.com/you"))
        assertTrue(SoundCloudUrlHelper.isPersonalYouUrl("soundcloud.com/you/tracks?si=999"))
        assertTrue(SoundCloudUrlHelper.isPersonalYouUrl("https://soundcloud.com/you/"))

        // Legitimate user profiles starting with you... or containing you
        assertFalse(SoundCloudUrlHelper.isPersonalYouUrl("https://soundcloud.com/nyom-117054837/likes"))
        assertFalse(SoundCloudUrlHelper.isPersonalYouUrl("https://soundcloud.com/young-thug/likes"))
        assertFalse(SoundCloudUrlHelper.isPersonalYouUrl("https://soundcloud.com/beyonce/tracks"))
    }

    @Test
    fun toFriendlyErrorMessage_convertsTechnicalErrors() {
        assertEquals(
            "Couldn't find that profile. Check the link.",
            SoundCloudUrlHelper.toFriendlyErrorMessage(IOException("SoundCloud API error: HTTP 404"))
        )
        assertEquals(
            "SoundCloud isn't responding. Try again in a moment.",
            SoundCloudUrlHelper.toFriendlyErrorMessage(IOException("SoundCloud API error: HTTP 429"))
        )
        assertEquals(
            "SoundCloud isn't responding. Try again in a moment.",
            SoundCloudUrlHelper.toFriendlyErrorMessage(IOException("SoundCloud API error: HTTP 500"))
        )
        assertEquals(
            "SoundCloud isn't responding. Try again in a moment.",
            SoundCloudUrlHelper.toFriendlyErrorMessage(IOException("SoundCloud network request failed: timeout"))
        )
    }
}
