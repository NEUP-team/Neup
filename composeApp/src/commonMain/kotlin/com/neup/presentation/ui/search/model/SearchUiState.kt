package com.neup.presentation.ui.search.model

import com.neup.presentation.ui.feed.model.PostPageUiModel
import com.neup.presentation.ui.model.LoadState

data class SearchUiState(
    val isKeywordInputFilled: Boolean = false,
    val searchedKeyword: String? = null,
    val loadState: LoadState<PostPageUiModel> = LoadState.Loading,
    val isListLoading: Boolean = false,
    val isPageInputDialogVisible: Boolean = false
) {
    val isSearching: Boolean
        get() = searchedKeyword != null && loadState is LoadState.Loading

    internal val isPageRequestEnabled: Boolean
        get() = loadState is LoadState.Loaded && !isListLoading

    companion object {
        const val KEYWORD_MAX_LENGTH = 30
    }
}