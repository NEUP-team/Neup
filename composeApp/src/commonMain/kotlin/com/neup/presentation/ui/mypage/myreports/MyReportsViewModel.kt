package com.neup.presentation.ui.mypage.myreports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetMyReportsUseCase
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.myreports.model.MyReportTarget
import com.neup.presentation.ui.mypage.myreports.model.MyReportUiModel
import com.neup.presentation.ui.mypage.myreports.model.MyReportsMutation
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiAction
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiEvent
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiState
import com.neup.presentation.ui.mypage.myreports.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyReportsViewModel(
    private val getMyReportsUseCase: GetMyReportsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyReportsUiState())
    val uiState: StateFlow<MyReportsUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyReportsUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyReportsUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchMyReports()
    }

    fun onAction(action: MyReportsUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: MyReportsUiState, action: MyReportsUiAction) {
        when (action) {
            MyReportsUiAction.BackClick -> sendEvent(MyReportsUiEvent.NavigateBack)

            is MyReportsUiAction.ReportClick -> sendEvent(postDetailEvent(action.report))

            MyReportsUiAction.EndReach -> fetchNextMyReportsAtEnd(state)

            MyReportsUiAction.LoadMoreClick -> fetchNextMyReports(state)
        }
    }

    private fun sendEvent(event: MyReportsUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun fetchMyReports() {
        viewModelScope.launch {
            getMyReportsUseCase()
                .onSuccess { reports ->
                    val reportsUiModel = reports.toUiModel()
                    val mutation = MyReportsMutation.MyReportsLoaded(reportsUiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyReportsMutation.MyReportsLoadFailed) }
                    sendEvent(MyReportsUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun postDetailEvent(report: MyReportUiModel): MyReportsUiEvent =
        when (val target = report.target) {
            is MyReportTarget.Post -> MyReportsUiEvent.NavigateToPostDetail(report.postId)

            is MyReportTarget.Comment -> {
                MyReportsUiEvent.NavigateToCommentPostDetail(
                    postId = report.postId,
                    commentId = target.commentId
                )
            }
        }

    private fun fetchNextMyReportsAtEnd(state: MyReportsUiState) {
        if (!state.isEndReachEnabled) return

        fetchNextMyReports(state)
    }

    private fun fetchNextMyReports(state: MyReportsUiState) {
        if (!state.isLoadMoreEnabled) return

        val cursor = state.loadState.loadedValue?.nextCursor ?: return

        viewModelScope.launch {
            getMyReportsUseCase(cursor)
                .onSuccess { reports ->
                    val reportsUiModel = reports.toUiModel()
                    val mutation = MyReportsMutation.NextMyReportsLoaded(reportsUiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyReportsMutation.NextMyReportsLoadFailed) }
                    sendEvent(MyReportsUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }
}