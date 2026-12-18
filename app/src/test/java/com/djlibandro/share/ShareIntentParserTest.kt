package com.djlibandro.share

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ShareIntentParserTest {

    @Test
    fun picksSoundCloudLinkFromAppShareText() {
        val text = "Listen to Party Funk by Akalex on #SoundCloud\nhttps://on.soundcloud.com/AbC123?si=xyz&utm_source=clipboard"
        assertEquals("https://on.soundcloud.com/AbC123", ShareIntentParser.soundCloudUrl(text))
    }

    @Test
    fun normalisesMobileLinkAndSkipsOtherSites() {
        val text = "see https://youtube.com/watch?v=1 and https://m.soundcloud.com/akalex/party-funk."
        assertEquals("https://soundcloud.com/akalex/party-funk", ShareIntentParser.soundCloudUrl(text))
        assertNull(ShareIntentParser.soundCloudUrl("https://evil.com/soundcloud.com/x"))
        assertNull(ShareIntentParser.soundCloudUrl(null))
    }

    @Test
    fun parsesIntents() {
        val link = Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, "https://soundcloud.com/a/b")
        assertEquals(SharedItem.SoundCloudLink("https://soundcloud.com/a/b"), ShareIntentParser.parse(link))

        val uri = Uri.parse("content://media/external/audio/media/7")
        val audio = Intent(Intent.ACTION_SEND).setType("audio/mpeg").putExtra(Intent.EXTRA_STREAM, uri)
        assertEquals(SharedItem.AudioFile(uri), ShareIntentParser.parse(audio))

        val other = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "hello")
        assertEquals(SharedItem.Unsupported, ShareIntentParser.parse(other))
        assertNull(ShareIntentParser.parse(Intent(Intent.ACTION_MAIN)))
        assertNull(ShareIntentParser.parse(null))
    }
}
