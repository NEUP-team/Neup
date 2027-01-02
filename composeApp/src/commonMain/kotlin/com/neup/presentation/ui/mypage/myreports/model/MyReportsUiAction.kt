package com.neup.presentation.ui.mypage.myreports.model

sealed interface MyReportsUiAction {

    sealed interface SideEffectOnly : MyReportsUiAction

    data object BackClick : SideEffectOnly

    data class ReportClick(val report: MyReportUiModel) : SideEffectOnly

    data object EndReach : MyReportsUiAction

    data object LoadMoreClick : MyReportsUiAction
}