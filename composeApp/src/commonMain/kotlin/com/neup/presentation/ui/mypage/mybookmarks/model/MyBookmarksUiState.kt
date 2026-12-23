package com.neup.presentation.ui.mypage.mybookmarks.model

import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.model.MyBookmarkUiModel

data class MyBookmarksUiState(
    val loadState: LoadState<CursorPageUiModel<MyBookmarkUiModel>> = LoadState.Loading,
    val isListLoading: Boolean = false,
    val isListLoadFailed: Boolean = false
) {
    val visibleLoadState: LoadState<CursorPageUiModel<MyBookmarkUiModel>>
        get() = loadState.mapLoaded { bookmarks ->
            val visibleItems = bookmarks.items.filter { bookmark -> bookmark.isBookmarked }
            bookmarks.copy(items = visibleItems)
        }

    internal val isEndReachEnabled: Boolean
        get() = isLoadMoreEnabled && !isListLoadFailed

    internal val isLoadMoreEnabled: Boolean
        get() = loadState.loadedValue?.hasNext == true && !isListLoading
}