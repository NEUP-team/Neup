package com.neup.presentation.ui.mypage.myreports

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.myreports.model.MyReportsMutation
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiAction
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiState

internal fun reduce(state: MyReportsUiState, action: MyReportsUiAction): MyReportsUiState =
    when (action) {
        is MyReportsUiAction.SideEffectOnly -> state

        MyReportsUiAction.EndReach -> {
            if (state.isEndReachEnabled) state.copy(isListLoading = true) else state
        }

        MyReportsUiAction.LoadMoreClick -> {
            if (state.isLoadMoreEnabled) {
                state.copy(isListLoading = true, isListLoadFailed = false)
            } else {
                state
            }
        }
    }

internal fun reduce(state: MyReportsUiState, mutation: MyReportsMutation): MyReportsUiState =
    when (mutation) {
        is MyReportsMutation.MyReportsLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.reports))
        }

        MyReportsMutation.MyReportsLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyReportsMutation.NextMyReportsLoaded -> {
            val loadState = state.loadState.mapLoaded { reports ->
                reports.append(mutation.reports) { report -> report.id }
            }
            state.copy(loadState = loadState, isListLoading = false)
        }

        MyReportsMutation.NextMyReportsLoadFailed -> {
            state.copy(isListLoading = false, isListLoadFailed = true)
        }
    }