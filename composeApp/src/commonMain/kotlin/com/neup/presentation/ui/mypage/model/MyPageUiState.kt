package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class MyPageUiState(
    val loadState: LoadState<MyPageData> = LoadState.Loading
) {
    val bookmarks: List<MyBookmarkUiModel>
        get() = loadState.loadedValue?.bookmarks?.filter { it.isBookmarked } ?: emptyList()

    val bookmarkCount: Int
        get() {
            val data = loadState.loadedValue ?: return 0
            val removedCount = data.bookmarks.count { bookmark -> !bookmark.isBookmarked }

            return data.stats.bookmarkCount - removedCount
        }
}