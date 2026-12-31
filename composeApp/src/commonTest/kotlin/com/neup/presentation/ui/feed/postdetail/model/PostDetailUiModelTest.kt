package com.neup.presentation.ui.feed.postdetail.model

import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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

    @Test
    fun `카드 사진은 사진과 유튜브 영상 중 가장 앞의 것을 쓴다`() {
        val link = guide(kind = "LINK", url = "https://example.com")
        val photo = guide(kind = "PHOTO", url = "https://example.com/photo.jpg")
        val video = guide(kind = "VIDEO", url = "https://youtu.be/xa0nTVffjYs")

        assertEquals(photo.url, postDetailBoard(listOf(link, photo, video)).toUiModel().photoUrl)
        assertEquals(
            "https://i.ytimg.com/vi/xa0nTVffjYs/hqdefault.jpg",
            postDetailBoard(listOf(link, video, photo)).toUiModel().photoUrl
        )
        assertNull(postDetailBoard(listOf(link)).toUiModel().photoUrl)
    }

    private fun openOf(kind: String, url: String): PostGuideOpen =
        guide(kind = kind, url = url).toUiModel().open

    private fun guide(kind: String, url: String): PostGuideBoard =
        PostGuideBoard(order = 1, kind = kind, title = "첫 자료", url = url)

    private fun postDetailBoard(guides: List<PostGuideBoard>): PostDetailBoard = PostDetailBoard(
        id = 1L,
        author = PostAuthorBoard(id = 1L, nickname = "모카"),
        subjectName = "뜨개질",
        category = "HOBBY",
        reason = "손이 바빠서 좋아요.",
        hooks = listOf("COMFORT"),
        guides = guides,
        nextStep = null,
        thanksCount = 0,
        commentCount = 0,
        isThanked = false,
        isBookmarked = false,
        isMine = true,
        isHidden = false,
        isUnderReview = false,
        createdAt = "2026-12-29T00:00:00Z"
    )
}