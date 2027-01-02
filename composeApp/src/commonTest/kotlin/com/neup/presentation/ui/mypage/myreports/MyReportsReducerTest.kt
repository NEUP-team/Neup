package com.neup.presentation.ui.mypage.myreports

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.myreports.model.MyReportsMutation
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiAction
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MyReportsReducerTest {
    private val report = DummyData.dummyMyReports.items.first().copy(id = 5L, postId = 7L)
    private val otherReport = DummyData.dummyMyReports.items.last().copy(id = 4L, postId = 2L)
    private val firstPage = CursorPageUiModel(
        items = listOf(report, otherReport),
        nextCursor = "4"
    )
    private val loadedState = MyReportsUiState(loadState = LoadState.Loaded(firstPage))

    @Test
    fun `처음 불러오면 목록을 보여 주고 실패하면 실패로 바꾼다`() {
        val loadingState = MyReportsUiState()

        val firstState = reduce(loadingState, MyReportsMutation.MyReportsLoaded(firstPage))

        assertEquals(loadedState, firstState)
        assertEquals(
            LoadState.Failed,
            reduce(loadingState, MyReportsMutation.MyReportsLoadFailed).loadState
        )
    }

    @Test
    fun `끝까지 내리면 다음 목록을 부르고 부르는 동안에는 다시 부르지 않는다`() {
        val loadingState = reduce(loadedState, MyReportsUiAction.EndReach)

        assertTrue(loadingState.isListLoading)
        assertFalse(loadingState.isEndReachEnabled)
        assertFalse(loadingState.isLoadMoreEnabled)
        assertEquals(loadingState, reduce(loadingState, MyReportsUiAction.EndReach))
    }

    @Test
    fun `마지막 목록이거나 아직 불러오지 않았으면 더 부르지 않는다`() {
        val lastPageState = MyReportsUiState(
            loadState = LoadState.Loaded(firstPage.copy(nextCursor = null))
        )
        val states = listOf(lastPageState, MyReportsUiState())

        states.forEach { state ->
            assertEquals(state, reduce(state, MyReportsUiAction.EndReach))
            assertEquals(state, reduce(state, MyReportsUiAction.LoadMoreClick))
        }
    }

    @Test
    fun `다음 목록은 겹치는 것을 빼고 뒤에 붙인다`() {
        val nextReport = report.copy(id = 3L)
        val nextPage = CursorPageUiModel(
            items = listOf(otherReport, nextReport),
            nextCursor = null
        )
        val loadingState = reduce(loadedState, MyReportsUiAction.EndReach)

        val nextState = reduce(loadingState, MyReportsMutation.NextMyReportsLoaded(nextPage))

        val combinedPage = nextState.loadState.loadedValue
        assertEquals(
            listOf(report, otherReport, nextReport),
            combinedPage?.items
        )
        assertFalse(nextState.isListLoading)
        assertFalse(nextState.isLoadMoreEnabled)
    }

    @Test
    fun `이어서 불러오지 못하면 보던 목록을 남기고 더 보기로만 다시 부른다`() {
        val loadingState = reduce(loadedState, MyReportsUiAction.EndReach)
        val failedState = reduce(loadingState, MyReportsMutation.NextMyReportsLoadFailed)

        val retryingState = reduce(failedState, MyReportsUiAction.LoadMoreClick)

        assertEquals(firstPage, failedState.loadState.loadedValue)
        assertFalse(reduce(failedState, MyReportsUiAction.EndReach).isListLoading)
        assertTrue(retryingState.isListLoading)
        assertFalse(retryingState.isListLoadFailed)
    }
}