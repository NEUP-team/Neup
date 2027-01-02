package com.neup.presentation.ui.mypage.mycomments.model

import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class MyCommentsUiState(
    val loadState: LoadState<CursorPageUiModel<MyCommentUiModel>> = LoadState.Loading,
    val isListLoading: Boolean = false,
    val isListLoadFailed: Boolean = false,
    val isCommentDeleteDialogVisible: Boolean = false,
    val deleteTargetComment: MyCommentUiModel? = null,
    val isRequesting: Boolean = false
) {
    internal val isEndReachEnabled: Boolean
        get() = isLoadMoreEnabled && !isListLoadFailed

    internal val isLoadMoreEnabled: Boolean
        get() = loadState.loadedValue?.hasNext == true && !isListLoading

    internal val isCommentDeleteRequestEnabled: Boolean
        get() = deleteTargetComment != null && !isRequesting
}