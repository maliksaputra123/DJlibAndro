package com.djlibandro.data.soundcloud

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SoundCloudClientTest {

    private fun createMockClient(handler: (Request) -> Response): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain -> handler(chain.request()) }
            .build()
    }

    private fun jsonResponse(request: Request, json: String, code: Int = 200): Response {
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("OK")
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }

    @Test
    fun parseResolve_userProfile_returnsUser() {
        val json = """
            {
                "kind": "user",
                "id": 123456,
                "username": "skrillex",
                "permalink_url": "https://soundcloud.com/skrillex",
                "avatar_url": "https://i1.sndcdn.com/avatars-001.jpg"
            }
        """.trimIndent()

        val resolved = soundCloudJson.decodeFromString<SoundCloudResolveDto>(json)
        assertEquals("user", resolved.kind)
        assertEquals(123456L, resolved.id)
        assertEquals("skrillex", resolved.username)
    }

    @Test
    fun parseResolve_playlist_returnsPlaylist() {
        val json = """
            {
                "kind": "playlist",
                "id": 987654,
                "title": "Summer Vibes 2026",
                "permalink_url": "https://soundcloud.com/curator/sets/summer-vibes-2026",
                "tracks": [
                    {
                        "id": 111,
                        "title": "Track One",
                        "duration": 180000,
                        "permalink_url": "https://soundcloud.com/artist/track-one"
                    }
                ]
            }
        """.trimIndent()

        val resolved = soundCloudJson.decodeFromString<SoundCloudResolveDto>(json)
        assertEquals("playlist", resolved.kind)
        assertEquals(987654L, resolved.id)
        assertEquals("Summer Vibes 2026", resolved.title)
        assertEquals(1, resolved.tracks?.size)
    }

    @Test
    fun parseResolve_playlist_withUnhydratedTrackStubs_doesNotThrow() {
        val json = """{"kind":"playlist","id":1,"title":"x","tracks":[{"id":10,"title":"a"},{"id":11,"kind":"track"}]}"""
        val resolved = soundCloudJson.decodeFromString<SoundCloudResolveDto>(json)
        assertEquals("playlist", resolved.kind)
        assertEquals(1L, resolved.id)
        assertEquals("x", resolved.title)
    }

    @Test
    fun parseCollection_likes_parsesCollectionAndNextHref() {
        val json = """
            {
                "collection": [
                    {
                        "created_at": "2026-10-16T12:00:00Z",
                        "track": {
                            "id": 555,
                            "title": "Club Banger",
                            "user": {
                                "id": 88,
                                "username": "ProducerX"
                            },
                            "duration": 210000,
                            "downloadable": true,
                            "download_url": "https://api-v2.soundcloud.com/tracks/555/download",
                            "purchase_url": "https://hypeddit.com/producerx/club-banger",
                            "description": "DL: https://hypeddit.com/producerx/club-banger",
                            "permalink_url": "https://soundcloud.com/producerx/club-banger"
                        }
                    }
                ],
                "next_href": "https://api-v2.soundcloud.com/users/123/likes?offset=2026-10-16&limit=50"
            }
        """.trimIndent()

        val collection = soundCloudJson.decodeFromString<SoundCloudCollectionDto>(json)
        assertEquals(1, collection.collection.size)
        val track = collection.collection[0].toTrack()
        assertNotNull(track)
        assertEquals(555L, track?.id)
        assertEquals("Club Banger", track?.title)
        assertEquals("ProducerX", track?.user?.username)
        assertEquals(true, track?.downloadable)
        assertNotNull(collection.next_href)
    }

    @Test
    fun parseStreamResponse_returnsStreamUrl() {
        val json = """{"url": "https://cf-media.sndcdn.com/preview/media.mp3?token=xyz"}"""
        val response = soundCloudJson.decodeFromString<SoundCloudStreamResponseDto>(json)
        assertEquals("https://cf-media.sndcdn.com/preview/media.mp3?token=xyz", response.url)
    }

    @Test
    fun parseResolve_trackWithMedia_parsesMediaTranscodings() {
        val json = """
            {
                "kind": "track",
                "id": 999111,
                "title": "Solo Track",
                "permalink_url": "https://soundcloud.com/artist/solo-track",
                "media": {
                    "transcodings": [
                        {
                            "url": "https://api-v2.soundcloud.com/media/stream/hls",
                            "format": {
                                "protocol": "hls",
                                "mime_type": "audio/mp4; codecs=\"mp4a.40.2\""
                            }
                        }
                    ]
                }
            }
        """.trimIndent()

        val resolved = soundCloudJson.decodeFromString<SoundCloudResolveDto>(json)
        assertEquals("track", resolved.kind)
        assertEquals(999111L, resolved.id)
        assertNotNull(resolved.media)
        assertEquals(1, resolved.media?.transcodings?.size)
        assertEquals("hls", resolved.media?.transcodings?.get(0)?.format?.protocol)
    }

    @Test
    fun parsePlaylist_withUnhydratedTrackStubs_preservesStubIds() {
        val json = """{"id":1,"title":"Playlist X","tracks":[{"id":10,"title":"Track 10"},{"id":11,"kind":"track"}]}"""
        val playlist = soundCloudJson.decodeFromString<SoundCloudPlaylistDto>(json)
        assertEquals(1L, playlist.id)
        assertEquals("Playlist X", playlist.title)
        assertEquals(2, playlist.tracks.size)
        assertEquals(10L, playlist.tracks[0].id)
        assertEquals("Track 10", playlist.tracks[0].title)
        assertEquals(11L, playlist.tracks[1].id)
        assertNull(playlist.tracks[1].title)
    }

    @Test
    fun parseBatchTracks_returnsHydratedTracks() {
        val json = """[{"id":11,"title":"Hydrated Track 11","duration":120000}]"""
        val tracks = soundCloudJson.decodeFromString<List<SoundCloudTrackDto>>(json)
        assertEquals(1, tracks.size)
        assertEquals(11L, tracks[0].id)
        assertEquals("Hydrated Track 11", tracks[0].title)
    }
}
