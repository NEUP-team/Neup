package com.neup.presentation.ui.feed.model

import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PostUiModelTest {
    @Test
    fun `유튜브 영상은 미리 보기 사진을 카드 사진으로 쓴다`() {
        val post = postBoard(guide(kind = "VIDEO", url = "https://youtu.be/xa0nTVffjYs"))

        assertEquals("https://i.ytimg.com/vi/xa0nTVffjYs/hqdefault.jpg", post.toUiModel().photoUrl)
    }

    @Test
    fun `사진은 주소의 공백을 빼고 카드 사진으로 쓴다`() {
        val post = postBoard(guide(kind = "PHOTO", url = " https://example.com/photo.jpg "))

        assertEquals("https://example.com/photo.jpg", post.toUiModel().photoUrl)
    }

    @Test
    fun `보여 줄 수 없는 자료는 카드 사진으로 쓰지 않는다`() {
        val guides = listOf(
            null,
            guide(kind = "VIDEO", url = "https://example.com/video"),
            guide(kind = "PHOTO", url = " "),
            guide(kind = "LINK", url = "https://example.com"),
            guide(kind = "NEW_KIND", url = "https://example.com/photo.jpg")
        )

        guides.forEach { guide -> assertNull(postBoard(guide).toUiModel().photoUrl) }
    }

    @Test
    fun `서버가 새 종류나 포인트를 보내도 목록이 열린다`() {
        val post = postBoard(guide = null).copy(
            category = "NEW_CATEGORY",
            hooks = listOf("COMFORT", "NEW_HOOK")
        )

        assertEquals(PostCategory.UNKNOWN, post.toUiModel().category)
        assertEquals(listOf(PostHook.COMFORT, PostHook.UNKNOWN), post.toUiModel().hooks)
    }

    private fun guide(kind: String, url: String): PostGuideBoard =
        PostGuideBoard(order = 1, kind = kind, title = "첫 자료", url = url)

    private fun postBoard(guide: PostGuideBoard?): PostBoard = PostBoard(
        id = 1L,
        author = PostAuthorBoard(id = 1L, nickname = "모카"),
        subjectName = "뜨개질",
        category = "HOBBY",
        reason = "손이 바빠서 좋아요.",
        hooks = listOf("COMFORT"),
        firstGuide = guide,
        thanksCount = 0,
        commentCount = 0,
        isThanked = false,
        isBookmarked = false,
        isHidden = false,
        createdAt = "2026-12-29T00:00:00Z"
    )
}