package com.neup.presentation.ui.mypage.mythanks

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.postdetail.model.toPostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksMutation
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiAction
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MyThanksReducerTest {
    private val post = DummyData.dummyPosts.first().copy(id = 5L)
    private val otherPost = post.copy(id = 4L)
    private val firstPage = CursorPageUiModel(
        items = listOf(post, otherPost),
        nextCursor = "4"
    )
    private val loadedState = MyThanksUiState(loadState = LoadState.Loaded(firstPage))

    @Test
    fun `처음 불러오면 목록을 보여 주고 실패하면 실패로 바꾼다`() {
        val loadingState = MyThanksUiState()

        val firstState = reduce(loadingState, MyThanksMutation.MyThanksLoaded(firstPage))

        assertEquals(loadedState, firstState)
        assertEquals(
            LoadState.Failed,
            reduce(loadingState, MyThanksMutation.MyThanksLoadFailed).loadState
        )
    }

    @Test
    fun `끝까지 내리면 다음 목록을 부르고 부르는 동안에는 다시 부르지 않는다`() {
        val loadingState = reduce(loadedState, MyThanksUiAction.EndReach)

        assertTrue(loadingState.isListLoading)
        assertFalse(loadingState.isEndReachEnabled)
        assertFalse(loadingState.isLoadMoreEnabled)
        assertEquals(loadingState, reduce(loadingState, MyThanksUiAction.EndReach))
    }

    @Test
    fun `마지막 목록이거나 아직 불러오지 않았으면 더 부르지 않는다`() {
        val lastPageState = MyThanksUiState(
            loadState = LoadState.Loaded(firstPage.copy(nextCursor = null))
        )
        val states = listOf(lastPageState, MyThanksUiState())

        states.forEach { state ->
            assertEquals(state, reduce(state, MyThanksUiAction.EndReach))
            assertEquals(state, reduce(state, MyThanksUiAction.LoadMoreClick))
        }
    }

    @Test
    fun `다음 목록은 겹치는 것을 빼고 뒤에 붙인다`() {
        val nextPost = post.copy(id = 3L)
        val nextPage = CursorPageUiModel(
            items = listOf(otherPost, nextPost),
            nextCursor = null
        )
        val loadingState = reduce(loadedState, MyThanksUiAction.EndReach)

        val nextState = reduce(loadingState, MyThanksMutation.NextMyThanksLoaded(nextPage))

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
        val loadingState = reduce(loadedState, MyThanksUiAction.EndReach)
        val failedState = reduce(loadingState, MyThanksMutation.NextMyThanksLoadFailed)

        val retryingState = reduce(failedState, MyThanksUiAction.LoadMoreClick)

        assertEquals(firstPage, failedState.loadState.loadedValue)
        assertFalse(reduce(failedState, MyThanksUiAction.EndReach).isListLoading)
        assertTrue(retryingState.isListLoading)
        assertFalse(retryingState.isListLoadFailed)
    }

    @Test
    fun `누른 글은 맨 앞에 넣고 취소한 글은 뺀다`() {
        val postDetail = DummyData.dummyPostDetail.copy(id = 9L, isThanked = true)
        val canceledPost = DummyData.dummyPostDetail.copy(id = post.id, isThanked = false)

        val addedState = reduce(loadedState, MyThanksMutation.ThanksToggled(postDetail))
        val removedState = reduce(loadedState, MyThanksMutation.ThanksToggled(canceledPost))

        assertEquals(
            listOf(postDetail.toPostUiModel(), post, otherPost),
            addedState.loadState.loadedValue?.items
        )
        assertEquals(listOf(otherPost), removedState.loadState.loadedValue?.items)
    }

    @Test
    fun `이미 있는 글을 다시 누르면 겹치지 않고 맨 앞으로 옮긴다`() {
        val postDetail = DummyData.dummyPostDetail.copy(id = otherPost.id, isThanked = true)

        val movedState = reduce(loadedState, MyThanksMutation.ThanksToggled(postDetail))

        assertEquals(
            listOf(postDetail.toPostUiModel(), post),
            movedState.loadState.loadedValue?.items
        )
    }

    @Test
    fun `아직 불러오지 않았으면 눌러도 목록을 만들지 않는다`() {
        val postDetail = DummyData.dummyPostDetail.copy(isThanked = true)
        val mutation = MyThanksMutation.ThanksToggled(postDetail)

        assertEquals(MyThanksUiState(), reduce(MyThanksUiState(), mutation))
    }
}