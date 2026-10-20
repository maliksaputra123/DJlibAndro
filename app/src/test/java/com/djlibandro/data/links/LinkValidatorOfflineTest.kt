package com.djlibandro.data.links

import com.djlibandro.data.db.entity.LinkEntity
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import okio.BufferedSource
import okio.ForwardingSource
import okio.buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.UnknownHostException
import java.util.concurrent.atomic.AtomicLong

class LinkValidatorOfflineTest {

    @Test
    fun unknownHostException_whenOffline_returnsError() = runBlocking {
        val mockClient = OkHttpClient.Builder()
            .addInterceptor {
                throw UnknownHostException("Unable to resolve host")
            }
            .build()
        val validator = LinkValidator(client = mockClient, isOnline = { false })
        val link = LinkEntity(
            id = 1L,
            trackId = 1L,
            url = "https://example.com/download",
            kind = "download_button",
            category = "download",
            host = "example.com",
            status = "unchecked",
            httpCode = null,
            finalUrl = null,
            checkedAt = null
        )
        var resultStatus: String? = null
        validator.validateLink(link) { _, status, _, _, _ ->
            resultStatus = status
        }
        assertEquals("error", resultStatus)
    }

    @Test
    fun unknownHostException_whenOnline_returnsDead() = runBlocking {
        val mockClient = OkHttpClient.Builder()
            .addInterceptor {
                throw UnknownHostException("Unable to resolve host")
            }
            .build()
        val validator = LinkValidator(client = mockClient, isOnline = { true })
        val link = LinkEntity(
            id = 1L,
            trackId = 1L,
            url = "https://example.com/download",
            kind = "download_button",
            category = "download",
            host = "example.com",
            status = "unchecked",
            httpCode = null,
            finalUrl = null,
            checkedAt = null
        )
        var resultStatus: String? = null
        validator.validateLink(link) { _, status, _, _, _ ->
            resultStatus = status
        }
        assertEquals("dead", resultStatus)
    }

    @Test
    fun largeBody_readsAtMost64KbPlusBuffer() = runBlocking {
        val totalBytesRead = AtomicLong(0L)
        val fiveMb = 5 * 1024 * 1024
        val data = ByteArray(fiveMb) { 'x'.code.toByte() }

        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                if (request.method == "HEAD") {
                    Response.Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .header("Content-Type", "text/html; charset=utf-8")
                        .body("".toResponseBody("text/html".toMediaType()))
                        .build()
                } else {
                    val rawBuffer = Buffer().write(data)
                    val countingSource = object : ForwardingSource(rawBuffer) {
                        override fun read(sink: Buffer, byteCount: Long): Long {
                            val count = super.read(sink, byteCount)
                            if (count > 0) {
                                totalBytesRead.addAndGet(count)
                            }
                            return count
                        }
                    }
                    val body = object : ResponseBody() {
                        override fun contentType() = "text/html".toMediaType()
                        override fun contentLength() = fiveMb.toLong()
                        override fun source(): BufferedSource = countingSource.buffer()
                    }
                    Response.Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .header("Content-Type", "text/html; charset=utf-8")
                        .body(body)
                        .build()
                }
            }
            .build()

        val validator = LinkValidator(client = mockClient, isOnline = { true })
        val link = LinkEntity(
            id = 2L,
            trackId = 1L,
            url = "https://example.com/large-file.zip",
            kind = "download_button",
            category = "download",
            host = "example.com",
            status = "unchecked",
            httpCode = null,
            finalUrl = null,
            checkedAt = null
        )
        var resultStatus: String? = null
        validator.validateLink(link) { _, status, _, _, _ ->
            resultStatus = status
        }

        assertEquals("alive", resultStatus)
        val read = totalBytesRead.get()
        println("Measured bytes read from 5 MB response body: $read")
        assertTrue(
            "Bytes read ($read) must be <= 65536 + 16384 and far less than 5 MB",
            read in 1..(65_536 + 16_384)
        )
    }
}
