package com.neup.presentation.ui.mypage.mybookmarks

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksMutation
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiAction
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiState

internal fun reduce(state: MyBookmarksUiState, action: MyBookmarksUiAction): MyBookmarksUiState =
    when (action) {
        is MyBookmarksUiAction.SideEffectOnly -> state

        MyBookmarksUiAction.EndReach -> {
            if (state.isEndReachEnabled) state.copy(isListLoading = true) else state
        }

        MyBookmarksUiAction.LoadMoreClick -> {
            if (state.isLoadMoreEnabled) {
                state.copy(isListLoading = true, isListLoadFailed = false)
            } else {
                state
            }
        }
    }

internal fun reduce(state: MyBookmarksUiState, mutation: MyBookmarksMutation): MyBookmarksUiState =
    when (mutation) {
        is MyBookmarksMutation.MyBookmarksLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.bookmarks))
        }

        MyBookmarksMutation.MyBookmarksLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyBookmarksMutation.NextMyBookmarksLoaded -> {
            val loadState = state.loadState.mapLoaded { bookmarks ->
                bookmarks.append(mutation.bookmarks) { bookmark -> bookmark.id }
            }
            state.copy(loadState = loadState, isListLoading = false)
        }

        MyBookmarksMutation.NextMyBookmarksLoadFailed -> {
            state.copy(isListLoading = false, isListLoadFailed = true)
        }

        is MyBookmarksMutation.BookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { bookmarks ->
                val updatedBookmarks = bookmarks.items.map { bookmark ->
                    if (bookmark.id == mutation.postId) {
                        bookmark.copy(isBookmarked = mutation.isBookmarked)
                    } else {
                        bookmark
                    }
                }
                bookmarks.copy(items = updatedBookmarks)
            }
            state.copy(loadState = loadState)
        }
    }