package com.neup.presentation.ui.mypage.myreports.model

import com.neup.presentation.ui.model.CursorPageUiModel

internal sealed interface MyReportsMutation {

    data class MyReportsLoaded(
        val reports: CursorPageUiModel<MyReportUiModel>
    ) : MyReportsMutation

    data object MyReportsLoadFailed : MyReportsMutation

    data class NextMyReportsLoaded(
        val reports: CursorPageUiModel<MyReportUiModel>
    ) : MyReportsMutation

    data object NextMyReportsLoadFailed : MyReportsMutation
}