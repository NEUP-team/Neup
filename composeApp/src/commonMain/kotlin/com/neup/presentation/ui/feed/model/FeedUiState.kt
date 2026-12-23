package com.neup.presentation.ui.feed.model

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

data class FeedUiState(
    val loadState: LoadState<PostPageUiModel> = LoadState.Loading,
    val selectedCategory: PostCategory? = null,
    val selectedHook: PostHook? = null,
    val isListLoading: Boolean = false,
    val pageMoveCount: Int = 0,
    val isPageInputDialogVisible: Boolean = false
) {
    internal val isPageRequestEnabled: Boolean
        get() = loadState is LoadState.Loaded && !isListLoading

    companion object {
        const val PAGE_INPUT_MAX_LENGTH = 5
    }
}