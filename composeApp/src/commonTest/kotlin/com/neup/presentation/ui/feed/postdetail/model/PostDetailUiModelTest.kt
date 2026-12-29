package com.neup.presentation.ui.feed.postdetail.model

import com.neup.domain.feature.post.model.PostGuideBoard
import kotlin.test.Test
import kotlin.test.assertEquals

class PostDetailUiModelTest {
    @Test
    fun `유튜브 영상은 글 안에서 재생한다`() {
        val expectedOpen = PostGuideOpen.Video(
            embedUrl = "https://www.youtube.com/embed/xa0nTVffjYs?enablejsapi=1",
            url = "https://youtu.be/xa0nTVffjYs"
        )

        assertEquals(expectedOpen, openOf(kind = "VIDEO", url = " https://youtu.be/xa0nTVffjYs "))
    }

    @Test
    fun `유튜브가 아닌 영상은 링크로 연다`() {
        assertEquals(
            PostGuideOpen.Link("https://example.com/video"),
            openOf(kind = "VIDEO", url = "https://example.com/video")
        )
    }

    @Test
    fun `주소가 비었거나 모르는 종류면 열지 않는다`() {
        assertEquals(PostGuideOpen.None, openOf(kind = "LINK", url = " "))
        assertEquals(PostGuideOpen.None, openOf(kind = "NEW_KIND", url = "https://example.com"))
    }

    private fun openOf(kind: String, url: String): PostGuideOpen =
        PostGuideBoard(order = 1, kind = kind, title = "첫 자료", url = url).toUiModel().open
}