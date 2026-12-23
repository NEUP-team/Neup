package com.neup.presentation.ui.mypage.myposts.model

import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.model.MyPostUiModel

data class MyPostsUiState(
    val loadState: LoadState<CursorPageUiModel<MyPostUiModel>> = LoadState.Loading,
    val isListLoading: Boolean = false,
    val isListLoadFailed: Boolean = false
) {
    internal val isEndReachEnabled: Boolean
        get() = isLoadMoreEnabled && !isListLoadFailed

    internal val isLoadMoreEnabled: Boolean
        get() = loadState.loadedValue?.hasNext == true && !isListLoading
}