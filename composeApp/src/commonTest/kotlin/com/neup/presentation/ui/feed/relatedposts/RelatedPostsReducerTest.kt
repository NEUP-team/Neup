package com.neup.presentation.ui.feed.relatedposts

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsMutation
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiAction
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiState
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RelatedPostsReducerTest {
    private val post = DummyData.dummyPosts.first().copy(id = 5L)
    private val otherPost = post.copy(id = 4L)
    private val firstPage = CursorPageUiModel(
        items = listOf(post, otherPost),
        nextCursor = "4"
    )
    private val loadedState = RelatedPostsUiState(loadState = LoadState.Loaded(firstPage))

    @Test
    fun `처음 불러오면 목록을 보여 주고 실패하면 실패로 바꾼다`() {
        val loadingState = RelatedPostsUiState()

        val firstState = reduce(loadingState, RelatedPostsMutation.RelatedPostsLoaded(firstPage))

        assertEquals(loadedState, firstState)
        assertEquals(
            LoadState.Failed,
            reduce(loadingState, RelatedPostsMutation.RelatedPostsLoadFailed).loadState
        )
    }

    @Test
    fun `끝까지 내리면 다음 목록을 부르고 부르는 동안에는 다시 부르지 않는다`() {
        val loadingState = reduce(loadedState, RelatedPostsUiAction.EndReach)

        assertTrue(loadingState.isListLoading)
        assertFalse(loadingState.isEndReachEnabled)
        assertFalse(loadingState.isLoadMoreEnabled)
        assertEquals(loadingState, reduce(loadingState, RelatedPostsUiAction.EndReach))
    }

    @Test
    fun `마지막 목록이거나 아직 불러오지 않았으면 더 부르지 않는다`() {
        val lastPageState = RelatedPostsUiState(
            loadState = LoadState.Loaded(firstPage.copy(nextCursor = null))
        )
        val states = listOf(lastPageState, RelatedPostsUiState())

        states.forEach { state ->
            assertEquals(state, reduce(state, RelatedPostsUiAction.EndReach))
            assertEquals(state, reduce(state, RelatedPostsUiAction.LoadMoreClick))
        }
    }

    @Test
    fun `다음 목록은 겹치는 것을 빼고 뒤에 붙인다`() {
        val nextPost = post.copy(id = 3L)
        val nextPage = CursorPageUiModel(
            items = listOf(otherPost, nextPost),
            nextCursor = null
        )
        val loadingState = reduce(loadedState, RelatedPostsUiAction.EndReach)

        val nextState = reduce(loadingState, RelatedPostsMutation.NextRelatedPostsLoaded(nextPage))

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
        val loadingState = reduce(loadedState, RelatedPostsUiAction.EndReach)
        val failedState = reduce(loadingState, RelatedPostsMutation.NextRelatedPostsLoadFailed)

        val retryingState = reduce(failedState, RelatedPostsUiAction.LoadMoreClick)

        assertEquals(firstPage, failedState.loadState.loadedValue)
        assertFalse(reduce(failedState, RelatedPostsUiAction.EndReach).isListLoading)
        assertTrue(retryingState.isListLoading)
        assertFalse(retryingState.isListLoadFailed)
    }

    @Test
    fun `글이 없으면 없는 글로 바꾼다`() {
        val notFoundState = reduce(RelatedPostsUiState(), RelatedPostsMutation.RelatedPostsNotFound)

        assertEquals(LoadState.NotFound, notFoundState.loadState)
    }

    @Test
    fun `덕분에 빠졌어요 수는 바뀐 글만 고친다`() {
        val mutation = RelatedPostsMutation.PostThanksChanged(postId = post.id, thanksCount = 99)

        val changedState = reduce(loadedState, mutation)

        assertEquals(
            listOf(post.copy(thanksCount = 99), otherPost),
            changedState.loadState.loadedValue?.items
        )
    }
}