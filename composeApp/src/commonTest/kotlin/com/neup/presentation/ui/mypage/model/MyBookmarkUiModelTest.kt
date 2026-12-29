package com.neup.presentation.ui.mypage.model

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.CursorPageUiModel
import kotlin.test.Test
import kotlin.test.assertEquals

class MyBookmarkUiModelTest {
    private val post = DummyData.dummyPostDetail.copy(id = 1L, isBookmarked = true)
    private val bookmark = post.toMyBookmarkUiModel()
    private val otherBookmark = bookmark.copy(id = 2L)
    private val bookmarks = CursorPageUiModel(
        items = listOf(otherBookmark, bookmark),
        nextCursor = "1"
    )

    @Test
    fun `이미 담은 글을 다시 담으면 맨 앞으로 옮기고 두 번 넣지 않는다`() {
        assertEquals(listOf(bookmark, otherBookmark), bookmarks.updateBookmark(post).items)
    }

    @Test
    fun `목록에 없는 글을 취소하면 그대로다`() {
        val canceledPost = post.copy(id = 99L, isBookmarked = false)

        assertEquals(bookmarks, bookmarks.updateBookmark(canceledPost))
    }
}