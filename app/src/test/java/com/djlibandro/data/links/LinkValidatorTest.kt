package com.djlibandro.data.links

import com.djlibandro.data.db.entity.LinkEntity
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class LinkValidatorTest {

    private fun createMockClient(responseProvider: (Request) -> Response): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                responseProvider(chain.request())
            }
            .build()
    }

    private fun buildResponse(request: Request, code: Int, url: String = request.url.toString()): Response {
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("Status $code")
            .body("".toResponseBody("text/plain".toMediaType()))
            .build()
    }

    @Test
    fun validateLink_success200_returnsAlive() {
        val client = createMockClient { req -> buildResponse(req, 200) }
        val validator = LinkValidator(client)
        val link = LinkEntity(id = 1L, trackId = 1L, url = "https://example.com/file", kind = "buy_link", host = "example.com")

        val result = validator.checkUrl(link.url)

        assertEquals("alive", result.status)
        assertEquals(200, result.httpCode)
        assertEquals("https://example.com/file", result.finalUrl)
    }

    @Test
    fun validateLink_404NotFound_returnsDead() {
        val client = createMockClient { req -> buildResponse(req, 404) }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("https://example.com/missing")

        assertEquals("dead", result.status)
        assertEquals(404, result.httpCode)
    }

    @Test
    fun validateLink_410Gone_returnsDead() {
        val client = createMockClient { req -> buildResponse(req, 410) }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("https://example.com/expired")

        assertEquals("dead", result.status)
        assertEquals(410, result.httpCode)
    }

    @Test
    fun validateLink_403or429_returnsBlocked() {
        val client403 = createMockClient { req -> buildResponse(req, 403) }
        val validator403 = LinkValidator(client403)
        assertEquals("blocked", validator403.checkUrl("https://example.com/protected").status)

        val client429 = createMockClient { req -> buildResponse(req, 429) }
        val validator429 = LinkValidator(client429)
        assertEquals("blocked", validator429.checkUrl("https://example.com/throttled").status)
    }

    @Test
    fun validateLink_head405_retriesWithGet_returnsAliveIfGetSucceeds() {
        var headCalled = false
        var getCalled = false

        val client = createMockClient { req ->
            if (req.method == "HEAD") {
                headCalled = true
                buildResponse(req, 405)
            } else {
                getCalled = true
                buildResponse(req, 200)
            }
        }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("https://cf-media.sndcdn.com/stream/track")

        assertEquals(true, headCalled)
        assertEquals(true, getCalled)
        assertEquals("alive", result.status)
        assertEquals(200, result.httpCode)
    }

    @Test
    fun validateLink_unknownHost_returnsDead() {
        val client = createMockClient { _ ->
            throw UnknownHostException("Unable to resolve host nonexistent-domain-12345.com")
        }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("https://nonexistent-domain-12345.com/track")

        assertEquals("dead", result.status)
    }

    @Test
    fun validateLink_timeout_returnsError() {
        val client = createMockClient { _ ->
            throw SocketTimeoutException("connect timed out")
        }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("https://slow-site.com/track")

        assertEquals("error", result.status)
    }

    @Test
    fun validateLink_head403_retriesWithGet_returnsAliveIfGetSucceeds() {
        var headCalled = false
        var getCalled = false

        val client = createMockClient { req ->
            if (req.method == "HEAD") {
                headCalled = true
                buildResponse(req, 403)
            } else {
                getCalled = true
                buildResponse(req, 200)
            }
        }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("https://cdn.hypeddit.com/gate/123")

        assertEquals(true, headCalled)
        assertEquals(true, getCalled)
        assertEquals("alive", result.status)
        assertEquals(200, result.httpCode)
    }

    @Test
    fun validateLink_malformedUrl_returnsErrorWithoutCrashing() {
        val client = createMockClient { req -> buildResponse(req, 200) }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("not_a_valid_url :// broken")
        assertEquals("error", result.status)
    }

    @Test
    fun validateLink_200WithDeletionMarker_returnsDead() {
        val client = createMockClient { req ->
            Response.Builder()
                .request(req)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .header("Content-Type", "text/html")
                .body("<html><body><h1>Error</h1><p>The file has been deleted by user</p></body></html>".toResponseBody("text/html".toMediaType()))
                .build()
        }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("https://mediafire.com/file/xyz/tune.mp3")
        assertEquals("dead", result.status)
        assertEquals(200, result.httpCode)
    }

    @Test
    fun validateLink_200WithCaptchaChallenge_returnsBlocked() {
        val client = createMockClient { req ->
            Response.Builder()
                .request(req)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .header("Content-Type", "text/html")
                .body("<html><body><title>Just a moment...</title><p>Please verify you are a human</p></body></html>".toResponseBody("text/html".toMediaType()))
                .build()
        }
        val validator = LinkValidator(client)

        val result = validator.checkUrl("https://pumpyoursound.com/f/12345")
        assertEquals("blocked", result.status)
        assertEquals(200, result.httpCode)
    }
}
