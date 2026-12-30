package com.neup.presentation.ui.feed

import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.model.mapLoaded

internal fun reduce(state: FeedUiState, action: FeedUiAction): FeedUiState =
    when (action) {
        is FeedUiAction.SideEffectOnly -> state

        is FeedUiAction.CategoryClick -> {
            val selectedCategory =
                if (action.category == state.selectedCategory) null else action.category
            state.copy(
                loadState = LoadState.Loading,
                selectedCategory = selectedCategory,
                isListLoading = false
            )
        }

        is FeedUiAction.HookClick -> {
            val selectedHooks = if (action.hook in state.selectedHooks) {
                state.selectedHooks - action.hook
            } else {
                state.selectedHooks + action.hook
            }
            state.copy(
                loadState = LoadState.Loading,
                selectedHooks = selectedHooks,
                isListLoading = false
            )
        }

        FeedUiAction.ClearFiltersClick -> {
            state.copy(
                loadState = LoadState.Loading,
                selectedCategory = null,
                selectedHooks = emptyList(),
                isListLoading = false
            )
        }

        is FeedUiAction.ThanksClick -> {
            if (state.isReactionRequestable) state.copy(isRequesting = true) else state
        }

        is FeedUiAction.ThanksCancelClick -> {
            if (state.isReactionRequestable) state.copy(isRequesting = true) else state
        }

        is FeedUiAction.BookmarkClick -> {
            if (state.isReactionRequestable) state.copy(isRequesting = true) else state
        }

        is FeedUiAction.BookmarkCancelClick -> {
            if (state.isReactionRequestable) state.copy(isRequesting = true) else state
        }

        is FeedUiAction.PageClick -> {
            if (state.isPageRequestEnabled) state.copy(isListLoading = true) else state
        }

        FeedUiAction.PageInputClick -> state.copy(isPageInputDialogVisible = true)

        FeedUiAction.WelcomeHideTodayClick -> state.copy(isWelcomeBarVisible = false)

        FeedUiAction.WelcomeCloseClick -> state.copy(isWelcomeBarVisible = false)

        FeedUiAction.PageInputSubmit -> state.copy(isPageInputDialogVisible = false)

        FeedUiAction.PageInputDismiss -> state.copy(isPageInputDialogVisible = false)
    }

internal fun reduce(state: FeedUiState, mutation: FeedMutation): FeedUiState {
    val reduced = when (mutation) {
        FeedMutation.RequestFailed -> state

        is FeedMutation.PostsLoaded -> {
            val displayedPage = state.loadState.loadedValue?.page
            val isPageMoved = displayedPage != null && displayedPage != mutation.postPage.page
            val pageMoveCount =
                if (isPageMoved) state.pageMoveCount + 1 else state.pageMoveCount
            state.copy(
                loadState = LoadState.Loaded(mutation.postPage),
                isListLoading = false,
                pageMoveCount = pageMoveCount
            )
        }

        FeedMutation.PostsLoadFailed -> {
            state.copy(loadState = LoadState.Failed)
        }

        FeedMutation.PageLoadFailed -> state.copy(isListLoading = false)

        is FeedMutation.LoginStateChanged -> state.copy(loginState = mutation.loginState)

        is FeedMutation.ThanksChanged -> {
            val loadState = state.loadState.mapLoaded { postPage ->
                val posts = postPage.items.map { post ->
                    if (post.id == mutation.postId) {
                        post.copy(
                            thanksCount = mutation.thanksCount,
                            isThanked = mutation.isThanked
                        )
                    } else {
                        post
                    }
                }
                postPage.copy(items = posts)
            }
            state.copy(loadState = loadState)
        }

        is FeedMutation.BookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { postPage ->
                val posts = postPage.items.map { post ->
                    if (post.id == mutation.postId) {
                        post.copy(isBookmarked = mutation.isBookmarked)
                    } else {
                        post
                    }
                }
                postPage.copy(items = posts)
            }
            state.copy(loadState = loadState)
        }

        is FeedMutation.PostThanksChanged -> {
            val loadState = state.loadState.mapLoaded { postPage ->
                val posts = postPage.items.map { post ->
                    if (post.id == mutation.postId) {
                        post.copy(
                            thanksCount = mutation.thanksCount,
                            isThanked = mutation.isThanked
                        )
                    } else {
                        post
                    }
                }
                postPage.copy(items = posts)
            }
            state.copy(loadState = loadState)
        }

        is FeedMutation.PostBookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { postPage ->
                val posts = postPage.items.map { post ->
                    if (post.id == mutation.postId) {
                        post.copy(isBookmarked = mutation.isBookmarked)
                    } else {
                        post
                    }
                }
                postPage.copy(items = posts)
            }
            state.copy(loadState = loadState)
        }

        is FeedMutation.PostUpdated -> {
            val updatedPost = mutation.post
            val isCategoryMatched =
                state.selectedCategory == null || updatedPost.category == state.selectedCategory
            val isHookMatched = updatedPost.hooks.containsAll(state.selectedHooks)
            val isFilterMatched = isCategoryMatched && isHookMatched
            val loadState = state.loadState.mapLoaded { postPage ->
                val posts = postPage.items
                    .filter { post -> post.id != updatedPost.id || isFilterMatched }
                    .map { post ->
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
                val removedCount = postPage.items.size - posts.size
                postPage.copy(items = posts, totalCount = postPage.totalCount - removedCount)
            }
            state.copy(loadState = loadState)
        }

        is FeedMutation.PostDeleted -> {
            val loadState = state.loadState.mapLoaded { postPage ->
                val posts = postPage.items.filter { post -> post.id != mutation.postId }
                val removedCount = postPage.items.size - posts.size
                postPage.copy(items = posts, totalCount = postPage.totalCount - removedCount)
            }
            state.copy(loadState = loadState)
        }

        FeedMutation.WelcomeShown -> state.copy(isWelcomeBarVisible = true)
    }

    return if (mutation is FeedMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}