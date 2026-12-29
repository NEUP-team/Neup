package com.neup.presentation.ui.search

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.search.model.SearchMutation
import com.neup.presentation.ui.search.model.SearchUiAction
import com.neup.presentation.ui.search.model.SearchUiState

internal fun reduce(state: SearchUiState, action: SearchUiAction): SearchUiState =
    when (action) {
        is SearchUiAction.SideEffectOnly -> state

        is SearchUiAction.PageClick -> {
            if (state.isPageRequestEnabled) state.copy(isListLoading = true) else state
        }

        SearchUiAction.PageInputClick -> state.copy(isPageInputDialogVisible = true)

        SearchUiAction.PageInputSubmit -> state.copy(isPageInputDialogVisible = false)

        SearchUiAction.PageInputDismiss -> state.copy(isPageInputDialogVisible = false)
    }

internal fun reduce(state: SearchUiState, mutation: SearchMutation): SearchUiState =
    when (mutation) {
        is SearchMutation.PostsLoaded -> {
            state.copy(
                loadState = LoadState.Loaded(mutation.postPage),
                isListLoading = false
            )
        }

        SearchMutation.PostsLoadFailed -> state.copy(loadState = LoadState.Failed)

        SearchMutation.PageLoadFailed -> state.copy(isListLoading = false)

        is SearchMutation.KeywordInputEdited -> {
            state.copy(isKeywordInputFilled = mutation.isFilled)
        }

        is SearchMutation.SearchStarted -> {
            state.copy(
                searchedKeyword = mutation.keyword,
                loadState = LoadState.Loading,
                isListLoading = false
            )
        }
    }