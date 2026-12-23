package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class MyPageUiState(
    val loadState: LoadState<MyPageData> = LoadState.Loading,
    val isPostListLoading: Boolean = false,
    val isBookmarkListLoading: Boolean = false
) {
    val bookmarks: List<MyBookmarkUiModel>
        get() = loadState.loadedValue?.bookmarks?.items?.filter { it.isBookmarked } ?: emptyList()

    val bookmarkCount: Int
        get() {
            val data = loadState.loadedValue ?: return 0
            val removedCount = data.bookmarks.items.count { bookmark -> !bookmark.isBookmarked }

            return data.stats.bookmarkCount - removedCount
        }

    internal val isPostsLoadMoreEnabled: Boolean
        get() = loadState.loadedValue?.posts?.hasNext == true && !isPostListLoading

    internal val isBookmarksLoadMoreEnabled: Boolean
        get() = loadState.loadedValue?.bookmarks?.hasNext == true && !isBookmarkListLoading
}