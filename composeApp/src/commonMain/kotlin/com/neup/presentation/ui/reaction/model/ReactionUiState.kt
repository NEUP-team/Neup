package com.neup.presentation.ui.reaction.model

import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class ReactionUiState(
    val loadState: LoadState<CursorPageUiModel<ReactionUiModel>> = LoadState.Loading,
    val isListLoading: Boolean = false,
    val isListLoadFailed: Boolean = false
) {
    internal val isEndReachEnabled: Boolean
        get() = isLoadMoreEnabled && !isListLoadFailed

    internal val isLoadMoreEnabled: Boolean
        get() = loadState.loadedValue?.hasNext == true && !isListLoading
}