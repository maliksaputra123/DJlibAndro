package com.djlibandro.data.soundcloud

private val SOUNDCLOUD_IMAGE_REGEX = Regex("-(t500x500|crop|t300x300|original)(?=[.?]|$)")

/**
 * Returns a small thumbnail variant of a SoundCloud artwork/avatar URL (100x100)
 * instead of full 500x500, crop, or original resolution, saving bandwidth, memory,
 * and decode overhead on low-end devices like the Samsung Galaxy J7 Prime.
 */
fun String?.toThumbnailUrl(): String? {
    if (this == null) return null
    return replace(SOUNDCLOUD_IMAGE_REGEX, "-large")
}

private val SOUNDCLOUD_THUMBNAIL_REGEX = Regex("-(large|crop|t300x300|original)(?=[.?]|$)")

/**
 * Returns a high-resolution 500x500 variant of a SoundCloud artwork URL
 * for the full-screen Now Playing sheet.
 */
fun String?.toLargeArtworkUrl(): String? {
    if (this == null) return null
    return replace(SOUNDCLOUD_THUMBNAIL_REGEX, "-t500x500")
}

