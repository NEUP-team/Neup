package com.neup.presentation.ui.mypage.mybookmarks

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.model.toMyBookmarkUiModel
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksMutation
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiAction
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MyBookmarksReducerTest {
    private val bookmark = DummyData.dummyMyBookmarks.first().copy(id = 5L)
    private val otherBookmark = bookmark.copy(id = 4L)
    private val firstPage = CursorPageUiModel(
        items = listOf(bookmark, otherBookmark),
        nextCursor = "4"
    )
    private val loadedState = MyBookmarksUiState(loadState = LoadState.Loaded(firstPage))

    @Test
    fun `처음 불러오면 목록을 보여 주고 실패하면 실패로 바꾼다`() {
        val loadingState = MyBookmarksUiState()

        val firstState = reduce(loadingState, MyBookmarksMutation.MyBookmarksLoaded(firstPage))

        assertEquals(loadedState, firstState)
        assertEquals(
            LoadState.Failed,
            reduce(loadingState, MyBookmarksMutation.MyBookmarksLoadFailed).loadState
        )
    }

    @Test
    fun `끝까지 내리면 다음 목록을 부르고 부르는 동안에는 다시 부르지 않는다`() {
        val loadingState = reduce(loadedState, MyBookmarksUiAction.EndReach)

        assertTrue(loadingState.isListLoading)
        assertFalse(loadingState.isEndReachEnabled)
        assertFalse(loadingState.isLoadMoreEnabled)
        assertEquals(loadingState, reduce(loadingState, MyBookmarksUiAction.EndReach))
    }

    @Test
    fun `마지막 목록이거나 아직 불러오지 않았으면 더 부르지 않는다`() {
        val lastPageState = MyBookmarksUiState(
            loadState = LoadState.Loaded(firstPage.copy(nextCursor = null))
        )
        val states = listOf(lastPageState, MyBookmarksUiState())

        states.forEach { state ->
            assertEquals(state, reduce(state, MyBookmarksUiAction.EndReach))
            assertEquals(state, reduce(state, MyBookmarksUiAction.LoadMoreClick))
        }
    }

    @Test
    fun `다음 목록은 겹치는 것을 빼고 뒤에 붙인다`() {
        val nextBookmark = bookmark.copy(id = 3L)
        val nextPage = CursorPageUiModel(
            items = listOf(otherBookmark, nextBookmark),
            nextCursor = null
        )
        val loadingState = reduce(loadedState, MyBookmarksUiAction.EndReach)

        val nextState = reduce(loadingState, MyBookmarksMutation.NextMyBookmarksLoaded(nextPage))

        val combinedPage = nextState.loadState.loadedValue
        assertEquals(
            listOf(bookmark, otherBookmark, nextBookmark),
            combinedPage?.items
        )
        assertFalse(nextState.isListLoading)
        assertFalse(nextState.isLoadMoreEnabled)
    }

    @Test
    fun `이어서 불러오지 못하면 보던 목록을 남기고 더 보기로만 다시 부른다`() {
        val loadingState = reduce(loadedState, MyBookmarksUiAction.EndReach)
        val failedState = reduce(loadingState, MyBookmarksMutation.NextMyBookmarksLoadFailed)

        val retryingState = reduce(failedState, MyBookmarksUiAction.LoadMoreClick)

        assertEquals(firstPage, failedState.loadState.loadedValue)
        assertFalse(reduce(failedState, MyBookmarksUiAction.EndReach).isListLoading)
        assertTrue(retryingState.isListLoading)
        assertFalse(retryingState.isListLoadFailed)
    }

    @Test
    fun `담은 글은 맨 앞에 넣고 취소한 글은 뺀다`() {
        val postDetail = DummyData.dummyPostDetail.copy(id = 9L, isBookmarked = true)
        val canceledPost = DummyData.dummyPostDetail.copy(id = bookmark.id, isBookmarked = false)

        val addedState = reduce(loadedState, MyBookmarksMutation.BookmarkChanged(postDetail))
        val removedState = reduce(loadedState, MyBookmarksMutation.BookmarkChanged(canceledPost))

        assertEquals(
            listOf(postDetail.toMyBookmarkUiModel(), bookmark, otherBookmark),
            addedState.loadState.loadedValue?.items
        )
        assertEquals(listOf(otherBookmark), removedState.loadState.loadedValue?.items)
    }

    @Test
    fun `아직 불러오지 않았으면 담아도 목록을 만들지 않는다`() {
        val postDetail = DummyData.dummyPostDetail.copy(isBookmarked = true)
        val mutation = MyBookmarksMutation.BookmarkChanged(postDetail)

        assertEquals(MyBookmarksUiState(), reduce(MyBookmarksUiState(), mutation))
    }
}