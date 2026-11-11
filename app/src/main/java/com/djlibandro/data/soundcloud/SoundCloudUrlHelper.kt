package com.djlibandro.data.soundcloud

import androidx.annotation.StringRes
import com.djlibandro.DjLibAndroApplication
import com.djlibandro.R
import java.net.URI

object SoundCloudUrlHelper {

    /**
     * Sanitizes a SoundCloud URL:
     * - Trims whitespace
     * - Strips tracking query parameters (?si=..., etc.)
     * - Converts mobile links (m.soundcloud.com) to soundcloud.com
     * - Ensures https:// scheme
     */
    fun sanitizeUrl(rawUrl: String): String {
        var url = rawUrl.trim()
        if (url.contains("?")) {
            url = url.substringBefore("?")
        }
        if (url.contains("#")) {
            url = url.substringBefore("#")
        }
        // Normalize mobile soundcloud
        url = url.replace("://m.soundcloud.com", "://soundcloud.com")
        if (url.startsWith("m.soundcloud.com")) {
            url = url.replaceFirst("m.soundcloud.com", "soundcloud.com")
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }
        return url.trimEnd('/')
    }

    /**
     * Checks if the URL contains a personal /you reference (e.g. soundcloud.com/you/likes).
     */
    fun isPersonalYouUrl(rawUrl: String): Boolean {
        val sanitized = sanitizeUrl(rawUrl)
        return try {
            val uri = URI(sanitized)
            val path = uri.path ?: ""
            val segments = path.split('/').filter { it.isNotBlank() }
            segments.any { it.equals("you", ignoreCase = true) }
        } catch (_: Exception) {
            sanitized.contains("/you/", ignoreCase = true) || sanitized.endsWith("/you", ignoreCase = true)
        }
    }

    @StringRes
    fun toFriendlyErrorRes(error: Throwable?): Int {
        val message = error?.message ?: ""
        return when {
            message.contains("HTTP 404", ignoreCase = true) -> R.string.soundcloud_error_not_found
            message.contains("HTTP 403", ignoreCase = true) ||
            message.contains("HTTP 429", ignoreCase = true) ||
            message.contains("HTTP 500", ignoreCase = true) ||
            message.contains("HTTP 502", ignoreCase = true) ||
            message.contains("HTTP 503", ignoreCase = true) ||
            message.contains("HTTP 504", ignoreCase = true) -> R.string.soundcloud_error_not_responding
            error is java.io.IOException || message.contains("network", ignoreCase = true) -> R.string.soundcloud_error_not_responding
            error is kotlinx.serialization.SerializationException -> R.string.soundcloud_error_unexpected_format
            else -> R.string.soundcloud_error_cannot_connect
        }
    }

    /**
     * Converts technical error messages to human-friendly copy with clear next steps.
     */
    fun toFriendlyErrorMessage(error: Throwable?): String {
        val resId = toFriendlyErrorRes(error)
        DjLibAndroApplication.instance?.let { return it.getString(resId) }
        return when (resId) {
            R.string.soundcloud_error_not_found -> "Couldn't find that profile. Check the link."
            R.string.soundcloud_error_not_responding -> "SoundCloud isn't responding. Try again in a moment."
            R.string.soundcloud_error_unexpected_format -> "SoundCloud returned data in an unexpected format. Try again later."
            else -> "Couldn't connect to SoundCloud. Try again in a moment."
        }
    }
}
