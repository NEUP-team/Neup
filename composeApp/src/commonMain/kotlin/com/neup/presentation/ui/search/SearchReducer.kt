package com.neup.presentation.ui.search

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded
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

        is SearchMutation.PostUpdated -> {
            val updatedPost = mutation.post
            val loadState = state.loadState.mapLoaded { postPage ->
                val posts = postPage.items.map { post ->
                    if (post.id == updatedPost.id) {
                        post.copy(
                            subjectName = updatedPost.subjectName,
                            category = updatedPost.category,
                            reason = updatedPost.reason,
                            hooks = updatedPost.hooks,
                            photoUrl = updatedPost.photoUrl
                        )
                    } else {
                        post
                    }
                }
                postPage.copy(items = posts)
            }
            state.copy(loadState = loadState)
        }

        is SearchMutation.PostDeleted -> {
            val loadState = state.loadState.mapLoaded { postPage ->
                val posts = postPage.items.filter { post -> post.id != mutation.postId }
                val removedCount = postPage.items.size - posts.size
                postPage.copy(items = posts, totalCount = postPage.totalCount - removedCount)
            }
            state.copy(loadState = loadState)
        }
    }