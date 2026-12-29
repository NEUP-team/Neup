package com.neup.presentation.ui.mypage.myposts

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.myposts.model.MyPostsMutation
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiAction
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MyPostsReducerTest {
    private val post = DummyData.dummyMyPosts.first().copy(id = 5L)
    private val otherPost = post.copy(id = 4L)
    private val firstPage = CursorPageUiModel(
        items = listOf(post, otherPost),
        nextCursor = "4"
    )
    private val loadedState = MyPostsUiState(loadState = LoadState.Loaded(firstPage))

    @Test
    fun `처음 불러오면 목록을 보여 주고 실패하면 실패로 바꾼다`() {
        val loadingState = MyPostsUiState()

        val firstState = reduce(loadingState, MyPostsMutation.MyPostsLoaded(firstPage))

        assertEquals(loadedState, firstState)
        assertEquals(
            LoadState.Failed,
            reduce(loadingState, MyPostsMutation.MyPostsLoadFailed).loadState
        )
    }

    @Test
    fun `끝까지 내리면 다음 목록을 부르고 부르는 동안에는 다시 부르지 않는다`() {
        val loadingState = reduce(loadedState, MyPostsUiAction.EndReach)

        assertTrue(loadingState.isListLoading)
        assertFalse(loadingState.isEndReachEnabled)
        assertFalse(loadingState.isLoadMoreEnabled)
        assertEquals(loadingState, reduce(loadingState, MyPostsUiAction.EndReach))
    }

    @Test
    fun `마지막 목록이거나 아직 불러오지 않았으면 더 부르지 않는다`() {
        val lastPageState = MyPostsUiState(
            loadState = LoadState.Loaded(firstPage.copy(nextCursor = null))
        )
        val states = listOf(lastPageState, MyPostsUiState())

        states.forEach { state ->
            assertEquals(state, reduce(state, MyPostsUiAction.EndReach))
            assertEquals(state, reduce(state, MyPostsUiAction.LoadMoreClick))
        }
    }

    @Test
    fun `다음 목록은 겹치는 것을 빼고 뒤에 붙인다`() {
        val nextPost = post.copy(id = 3L)
        val nextPage = CursorPageUiModel(
            items = listOf(otherPost, nextPost),
            nextCursor = null
        )
        val loadingState = reduce(loadedState, MyPostsUiAction.EndReach)

        val nextState = reduce(loadingState, MyPostsMutation.NextMyPostsLoaded(nextPage))

        val combinedPage = nextState.loadState.loadedValue
        assertEquals(
            listOf(post, otherPost, nextPost),
            combinedPage?.items
        )
        assertFalse(nextState.isListLoading)
        assertFalse(nextState.isLoadMoreEnabled)
    }

    @Test
    fun `이어서 불러오지 못하면 보던 목록을 남기고 더 보기로만 다시 부른다`() {
        val loadingState = reduce(loadedState, MyPostsUiAction.EndReach)
        val failedState = reduce(loadingState, MyPostsMutation.NextMyPostsLoadFailed)

        val retryingState = reduce(failedState, MyPostsUiAction.LoadMoreClick)

        assertEquals(firstPage, failedState.loadState.loadedValue)
        assertFalse(reduce(failedState, MyPostsUiAction.EndReach).isListLoading)
        assertTrue(retryingState.isListLoading)
        assertFalse(retryingState.isListLoadFailed)
    }

    @Test
    fun `글을 고치면 그 글의 이름만 바뀐다`() {
        val postDetail = DummyData.dummyPostDetail.copy(id = post.id, subjectName = "고친 이름")

        val updatedState = reduce(loadedState, MyPostsMutation.PostUpdated(postDetail))

        assertEquals(
            listOf(post.copy(subjectName = "고친 이름"), otherPost),
            updatedState.loadState.loadedValue?.items
        )
    }

    @Test
    fun `글을 지우면 목록에서 빠지고 없는 글이면 그대로다`() {
        val deletedState = reduce(loadedState, MyPostsMutation.PostDeleted(post.id))
        val unchangedState = reduce(loadedState, MyPostsMutation.PostDeleted(postId = 99L))

        assertEquals(listOf(otherPost), deletedState.loadState.loadedValue?.items)
        assertEquals("4", deletedState.loadState.loadedValue?.nextCursor)
        assertEquals(loadedState, unchangedState)
    }
}