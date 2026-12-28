package com.neup.presentation.util

private const val EMBED_URL_PREFIX = "https://www.youtube.com/embed/"
private const val THUMBNAIL_URL_PREFIX = "https://i.ytimg.com/vi/"
private const val THUMBNAIL_FILE_NAME = "hqdefault.jpg"
private const val SHORT_LINK_HOST = "youtu.be"
private const val SECONDS_PER_HOUR = 3600
private const val SECONDS_PER_MINUTE = 60
private val youtubeHosts = setOf(
    "youtube.com",
    "www.youtube.com",
    "m.youtube.com",
    "music.youtube.com",
    "youtube-nocookie.com",
    "www.youtube-nocookie.com"
)
private val videoIdPathPrefixes = listOf("shorts/", "embed/", "live/", "v/")
private val videoIdRegex = Regex("""[A-Za-z0-9_-]{11}""")
private val startTimeRegex = Regex("""(?:(\d+)h)?(?:(\d+)m)?(?:(\d+)s)?""")

fun String.toYoutubeEmbedUrl(): String? {
    val address = trim().removePrefix("https://").removePrefix("http://")
    val host = address.substringBefore("/").substringBefore("?").lowercase()
    val path = address.substringAfter("/", "").substringBefore("?").substringBefore("#")
    val query = address.substringAfter("?", "").substringBefore("#")
    val parameters = query.split("&").associate { parameter ->
        parameter.substringBefore("=") to parameter.substringAfter("=", "")
    }

    val videoId = when {
        host == SHORT_LINK_HOST -> path.substringBefore("/")

        host !in youtubeHosts -> null

        path == "watch" -> parameters["v"]

        else -> {
            videoIdPathPrefixes.firstOrNull { prefix -> path.startsWith(prefix) }
                ?.let { prefix -> path.removePrefix(prefix).substringBefore("/") }
        }
    }?.takeIf { videoIdRegex.matches(it) } ?: return null

    val startSeconds = (parameters["t"] ?: parameters["start"])?.toStartSeconds()

    val embedUrl = "$EMBED_URL_PREFIX$videoId?enablejsapi=1"

    return if (startSeconds != null && startSeconds > 0) {
        "$embedUrl&start=$startSeconds"
    } else {
        embedUrl
    }
}

fun String.toYoutubeThumbnailUrl(): String? {
    val videoId = toYoutubeEmbedUrl()?.removePrefix(EMBED_URL_PREFIX)?.substringBefore("?")
        ?: return null

    return "$THUMBNAIL_URL_PREFIX$videoId/$THUMBNAIL_FILE_NAME"
}

private fun String.toStartSeconds(): Int? {
    toIntOrNull()?.let { return it }
    if (isEmpty()) return null

    val match = startTimeRegex.matchEntire(this) ?: return null
    val (hours, minutes, seconds) = match.destructured

    val hourSeconds = (hours.toIntOrNull() ?: 0) * SECONDS_PER_HOUR
    val minuteSeconds = (minutes.toIntOrNull() ?: 0) * SECONDS_PER_MINUTE

    return hourSeconds + minuteSeconds + (seconds.toIntOrNull() ?: 0)
}