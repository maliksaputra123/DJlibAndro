package com.djlibandro.data.soundcloud

import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.IOException
import java.net.UnknownHostException

class SoundCloudFriendlyErrorTest {

    @Test
    fun toFriendlyErrorMessage_doesNotContainExceptionOrJavaClassNames() {
        val testErrors = listOf(
            IOException("HTTP 503"),
            UnknownHostException("Unable to resolve host: No address associated with hostname"),
            Exception("Unexpected error occurred"),
            RuntimeException("java.lang.NullPointerException")
        )

        for (err in testErrors) {
            val message = SoundCloudUrlHelper.toFriendlyErrorMessage(err)
            assertFalse(
                "Error message should not contain 'Exception': $message",
                message.contains("Exception", ignoreCase = true)
            )
            assertFalse(
                "Error message should not contain 'java.': $message",
                message.contains("java.", ignoreCase = true)
            )
        }
    }
}
