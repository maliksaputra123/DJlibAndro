package com.djlibandro.data.links

import com.djlibandro.data.db.entity.LinkEntity
import java.net.URI

class LinkExtractor {

    companion object {
        private val URL_REGEX = Regex("https?://[^\\s<>\"']+", RegexOption.IGNORE_CASE)
        private val LEADING_PUNCT_REGEX = Regex("^[(\\[{\"‘“]+")
        private val TRAILING_PUNCT_REGEX = Regex("[.,;!?:)\\]}>\"'”’]+$")

        private val SOCIAL_DOMAINS = setOf(
            "instagram.com",
            "instagr.am",
            "twitter.com",
            "x.com",
            "t.co",
            "tiktok.com",
            "facebook.com",
            "fb.me",
            "fb.com",
            "spotify.com",
            "youtube.com",
            "youtu.be"
        )

        private val KNOWN_DOWNLOAD_HOSTS = listOf(
            "hypeddit.com",
            "pumpyoursound.com",
            "toneden.io",
            "droploud.com",
            "gaterush.com",
            "drive.google.com",
            "dropbox.com",
            "mega.nz",
            "mediafire.com",
            "bandcamp.com"
        )
    }

    /**
     * Extracts links from track metadata according to PRD Section 9.
     * Preserves exact URLs, normalizes hosts, cleans trailing punctuation,
     * deduplicates by normalized URL, and categorizes into 'download' vs 'social'.
     */
    fun extractLinks(
        trackId: Long,
        downloadable: Boolean,
        downloadUrl: String?,
        purchaseUrl: String?,
        description: String?,
        permalinkUrl: String
    ): List<LinkEntity> {
        val result = mutableListOf<LinkEntity>()
        val seenUrls = mutableSetOf<String>()
        // Prevent track's own permalink from being added as a download link
        if (permalinkUrl.isNotBlank()) {
            seenUrls.add(normalizeUrlForDeduplication(cleanUrl(permalinkUrl)))
        }

        // 1. Download button link: check real endpoint URL, never invent/guess URLs (PRD 3.5 & 9.1)
        if (downloadable && !downloadUrl.isNullOrBlank()) {
            val cleanedUrl = cleanUrl(downloadUrl)
            val host = extractHost(cleanedUrl)
            if (seenUrls.add(normalizeUrlForDeduplication(cleanedUrl))) {
                result.add(
                    LinkEntity(
                        trackId = trackId,
                        url = cleanedUrl,
                        kind = "download_button",
                        category = "download",
                        host = host,
                        status = "unchecked"
                    )
                )
            }
        }

        // 2. Buy link / purchase URL
        if (!purchaseUrl.isNullOrBlank()) {
            val cleanedUrl = cleanUrl(purchaseUrl)
            val host = extractHost(cleanedUrl)
            val category = if (isSocialHost(host)) "social" else "download"
            if (seenUrls.add(normalizeUrlForDeduplication(cleanedUrl))) {
                result.add(
                    LinkEntity(
                        trackId = trackId,
                        url = cleanedUrl,
                        kind = "buy_link",
                        category = category,
                        host = host,
                        status = "unchecked"
                    )
                )
            }
        }

        // 3. URLs in description
        if (!description.isNullOrBlank()) {
            val matches = URL_REGEX.findAll(description)
            for (match in matches) {
                val cleanedUrl = cleanUrl(match.value)
                if (cleanedUrl.isNotBlank() && seenUrls.add(normalizeUrlForDeduplication(cleanedUrl))) {
                    val host = extractHost(cleanedUrl)
                    val category = if (isSocialHost(host)) "social" else "download"
                    result.add(
                        LinkEntity(
                            trackId = trackId,
                            url = cleanedUrl,
                            kind = "description",
                            category = category,
                            host = host,
                            status = "unchecked"
                        )
                    )
                }
            }
        }

        return sortLinks(result)
    }

    fun isSocialHost(host: String): Boolean {
        val cleanHost = host.lowercase().removePrefix("www.")
        return SOCIAL_DOMAINS.any { domain ->
            cleanHost == domain || cleanHost.endsWith(".$domain")
        }
    }

    fun extractHost(url: String): String {
        val rawHost = try {
            val uri = URI(url)
            val host = uri.host?.lowercase() ?: ""
            host.removePrefix("www.")
        } catch (_: Exception) {
            url.substringAfter("://").substringBefore("/").substringBefore("?").lowercase().removePrefix("www.")
        }
        return if (rawHost.endsWith("soundcloud.com")) {
            "soundcloud.com"
        } else {
            rawHost
        }
    }

    private fun cleanUrl(url: String): String {
        val trimmed = url.trim()
        val withoutLeading = LEADING_PUNCT_REGEX.replace(trimmed, "")
        return TRAILING_PUNCT_REGEX.replace(withoutLeading, "")
    }

    private fun normalizeUrlForDeduplication(url: String): String {
        return url.trim().removeSuffix("/")
    }

    private fun sortLinks(links: List<LinkEntity>): List<LinkEntity> {
        return links.sortedWith(
            compareBy<LinkEntity> { link ->
                // Downloads come before social
                if (link.category == "download") 0 else 1
            }.thenBy { link ->
                // Kind priority
                when (link.kind) {
                    "download_button" -> 0
                    "buy_link" -> 1
                    else -> 2
                }
            }.thenBy { link ->
                // Known download host priority
                val index = KNOWN_DOWNLOAD_HOSTS.indexOf(link.host)
                if (index != -1) index else 999
            }
        )
    }
}
