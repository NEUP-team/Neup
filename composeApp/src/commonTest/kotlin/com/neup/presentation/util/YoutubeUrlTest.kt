package com.neup.presentation.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private const val VIDEO_ID = "xa0nTVffjYs"
private const val EMBED_URL = "https://www.youtube.com/embed/$VIDEO_ID?enablejsapi=1"

class YoutubeUrlTest {
    @Test
    fun `유튜브 주소는 모양이 달라도 같은 영상으로 바꾼다`() {
        val urls = listOf(
            "https://www.youtube.com/watch?v=$VIDEO_ID",
            "https://m.youtube.com/watch?v=$VIDEO_ID",
            "https://music.youtube.com/watch?v=$VIDEO_ID",
            "https://youtu.be/$VIDEO_ID",
            "https://www.youtube.com/shorts/$VIDEO_ID",
            "https://www.youtube.com/embed/$VIDEO_ID",
            "https://www.youtube.com/live/$VIDEO_ID",
            "https://www.youtube.com/v/$VIDEO_ID"
        )

        urls.forEach { url -> assertEquals(EMBED_URL, url.toYoutubeEmbedUrl(), message = url) }
    }

    @Test
    fun `앞뒤 공백이 있거나 https가 없어도 바꾼다`() {
        assertEquals(EMBED_URL, "  https://youtu.be/$VIDEO_ID  ".toYoutubeEmbedUrl())
        assertEquals(EMBED_URL, "youtube.com/watch?v=$VIDEO_ID".toYoutubeEmbedUrl())
        assertEquals(EMBED_URL, "http://WWW.YouTube.com/watch?v=$VIDEO_ID".toYoutubeEmbedUrl())
    }

    @Test
    fun `공유할 때 붙는 값은 앞뒤 어디에 있어도 버린다`() {
        assertEquals(EMBED_URL, "https://youtu.be/$VIDEO_ID?si=abc".toYoutubeEmbedUrl())
        assertEquals(
            EMBED_URL,
            "https://www.youtube.com/watch?pp=abc&v=$VIDEO_ID&si=abc#top".toYoutubeEmbedUrl()
        )
    }

    @Test
    fun `시작 시각은 초로 바꾼다`() {
        val startUrl = "$EMBED_URL&start=90"

        assertEquals(startUrl, "https://youtu.be/$VIDEO_ID?t=90".toYoutubeEmbedUrl())
        assertEquals(startUrl, "https://youtu.be/$VIDEO_ID?t=90s".toYoutubeEmbedUrl())
        assertEquals(startUrl, "https://youtu.be/$VIDEO_ID?t=1m30s".toYoutubeEmbedUrl())
        assertEquals(startUrl, "https://youtu.be/$VIDEO_ID?start=90".toYoutubeEmbedUrl())
        assertEquals(
            "$EMBED_URL&start=3723",
            "https://youtu.be/$VIDEO_ID?t=1h2m3s".toYoutubeEmbedUrl()
        )
    }

    @Test
    fun `시작 시각을 읽을 수 없으면 처음부터 재생한다`() {
        listOf("0", "", "abc", "-5").forEach { time ->
            val url = "https://youtu.be/$VIDEO_ID?t=$time"
            assertEquals(EMBED_URL, url.toYoutubeEmbedUrl(), message = url)
        }
    }

    @Test
    fun `유튜브 영상 주소가 아니면 바꾸지 않는다`() {
        val urls = listOf(
            "",
            "https://example.com/watch?v=$VIDEO_ID",
            "https://youtube.com.example.com/watch?v=$VIDEO_ID",
            "https://example.com/?next=youtube.com/watch?v=$VIDEO_ID",
            "https://www.youtube.com/@channel",
            "https://www.youtube.com/playlist?list=$VIDEO_ID",
            "https://www.youtube.com/watch",
            "https://youtu.be/short"
        )

        urls.forEach { url -> assertNull(url.toYoutubeEmbedUrl(), message = url) }
    }

    @Test
    fun `영상 번호에 다른 글자가 섞이면 바꾸지 않는다`() {
        assertNull("https://youtu.be/xa0nTVffj\"><".toYoutubeEmbedUrl())
        assertNull("https://www.youtube.com/watch?v=${VIDEO_ID}extra".toYoutubeEmbedUrl())
    }

    @Test
    fun `영상 주소로 미리 보기 사진 주소를 만든다`() {
        assertEquals(
            "https://i.ytimg.com/vi/$VIDEO_ID/hqdefault.jpg",
            "https://youtu.be/$VIDEO_ID?t=90".toYoutubeThumbnailUrl()
        )
        assertNull("https://example.com/video".toYoutubeThumbnailUrl())
    }
}