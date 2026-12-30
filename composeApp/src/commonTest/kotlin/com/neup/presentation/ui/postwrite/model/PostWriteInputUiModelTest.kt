package com.neup.presentation.ui.postwrite.model

import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook
import kotlin.test.Test
import kotlin.test.assertEquals

class PostWriteInputUiModelTest {
    private val post = PostDetailBoard(
        id = 1L,
        author = PostAuthorBoard(id = 1L, nickname = "모카"),
        subjectName = "뜨개질",
        category = "HOBBY",
        reason = "손이 바빠서 좋아요.",
        hooks = listOf("COMFORT"),
        guides = listOf(
            guide(order = 2, kind = "LINK", title = "둘째"),
            guide(order = 1, kind = "VIDEO", title = "첫째")
        ),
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

    @Test
    fun `고칠 글의 자료는 순서대로 칸에 넣고 없는 다음 한 걸음은 빈칸으로 둔다`() {
        val input = post.toPostWriteInputUiModel()

        assertEquals("뜨개질", input.subjectName)
        assertEquals(PostCategory.HOBBY, input.category)
        assertEquals(listOf(PostHook.COMFORT), input.hooks)
        assertEquals(listOf("첫째", "둘째"), input.guides.map { it.title })
        assertEquals(PostGuideFormat.VIDEO, input.guides.first().format)
        assertEquals("", input.nextStep)
    }

    @Test
    fun `적어 둔 다음 한 걸음은 그대로 넣는다`() {
        val input = post.copy(nextStep = "목도리 뜨기").toPostWriteInputUiModel()

        assertEquals("목도리 뜨기", input.nextStep)
    }

    private fun guide(order: Int, kind: String, title: String): PostGuideBoard =
        PostGuideBoard(order = order, kind = kind, title = title, url = "https://example.com")
}