package com.neup.presentation.ui.search

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.model.PostPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.search.model.SearchMutation
import com.neup.presentation.ui.search.model.SearchUiAction
import com.neup.presentation.ui.search.model.SearchUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchReducerTest {
    private val post = DummyData.dummyPosts.first().copy(id = 1L)
    private val postPage = PostPageUiModel(
        items = listOf(post),
        page = 1,
        totalPages = 1,
        totalCount = 1
    )
    private val loadedState = SearchUiState(
        searchedKeyword = "뜨개질",
        loadState = LoadState.Loaded(postPage)
    )

    @Test
    fun `검색 결과를 불러오면 보여 주고 실패하면 실패로 바꾼다`() {
        val searchingState = reduce(SearchUiState(), SearchMutation.SearchStarted("뜨개질"))

        assertEquals(loadedState, reduce(searchingState, SearchMutation.PostsLoaded(postPage)))
        assertEquals(
            LoadState.Failed,
            reduce(searchingState, SearchMutation.PostsLoadFailed).loadState
        )
    }

    @Test
    fun `검색어를 채웠는지 지웠는지 기억한다`() {
        val filledState = reduce(SearchUiState(), SearchMutation.KeywordInputEdited(true))
        val clearedState = reduce(filledState, SearchMutation.KeywordInputEdited(false))

        assertTrue(filledState.isKeywordInputFilled)
        assertFalse(clearedState.isKeywordInputFilled)
    }

    @Test
    fun `페이지는 결과가 있을 때만 부르고 실패하면 보던 결과를 남긴다`() {
        val loadingState = reduce(loadedState, SearchUiAction.PageClick(2))

        assertTrue(loadingState.isListLoading)
        assertEquals(loadingState, reduce(loadingState, SearchUiAction.PageClick(3)))
        assertEquals(SearchUiState(), reduce(SearchUiState(), SearchUiAction.PageClick(2)))
        assertEquals(loadedState, reduce(loadingState, SearchMutation.PageLoadFailed))
    }

    @Test
    fun `페이지 입력 창은 보내거나 닫으면 사라진다`() {
        val openedState = reduce(loadedState, SearchUiAction.PageInputClick)

        assertTrue(openedState.isPageInputDialogVisible)
        assertEquals(loadedState, reduce(openedState, SearchUiAction.PageInputSubmit))
        assertEquals(loadedState, reduce(openedState, SearchUiAction.PageInputDismiss))
    }

    @Test
    fun `결과에 없는 글이 바뀌거나 지워지면 그대로다`() {
        val otherPost = DummyData.dummyPostDetail.copy(id = 99L)

        assertEquals(loadedState, reduce(loadedState, SearchMutation.PostUpdated(otherPost)))
        assertEquals(loadedState, reduce(loadedState, SearchMutation.PostDeleted(otherPost.id)))
    }

    @Test
    fun `검색하기 전에 온 변화는 버린다`() {
        val postUpdated = SearchMutation.PostUpdated(DummyData.dummyPostDetail)

        assertEquals(SearchUiState(), reduce(SearchUiState(), postUpdated))
        assertEquals(SearchUiState(), reduce(SearchUiState(), SearchMutation.PostDeleted(1L)))
    }

    @Test
    fun `검색하기 전에는 불러오는 중으로 보지 않는다`() {
        assertFalse(SearchUiState().isSearching)
    }

    @Test
    fun `다시 검색하면 앞 결과를 지우고 새로 불러온다`() {
        val pageLoadingState = loadedState.copy(isListLoading = true)

        val searchingState = reduce(pageLoadingState, SearchMutation.SearchStarted("러닝"))

        assertEquals("러닝", searchingState.searchedKeyword)
        assertTrue(searchingState.isSearching)
        assertFalse(searchingState.isListLoading)
    }

    @Test
    fun `고친 글은 검색어와 맞지 않아도 결과에 남는다`() {
        val postDetail = DummyData.dummyPostDetail.copy(
            id = post.id,
            subjectName = "고친 이름",
            photoUrl = null
        )

        val updatedState = reduce(loadedState, SearchMutation.PostUpdated(postDetail))

        val updatedPost = updatedState.loadState.loadedValue?.items?.single()
        assertEquals("고친 이름", updatedPost?.subjectName)
        assertNull(updatedPost?.photoUrl)
    }

    @Test
    fun `지운 글은 결과와 글 수에서 빠진다`() {
        val deletedState = reduce(loadedState, SearchMutation.PostDeleted(post.id))

        val remainingPage = deletedState.loadState.loadedValue
        assertEquals(emptyList(), remainingPage?.items)
        assertEquals(0, remainingPage?.totalCount)
    }
}