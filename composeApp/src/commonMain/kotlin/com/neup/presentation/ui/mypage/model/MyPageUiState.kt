package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class MyPageUiState(
    val loadState: LoadState<MyPageData> = LoadState.Loading
) {
    val postCount: Int
        get() = loadState.loadedValue?.posts?.size ?: 0

    val thanksCount: Int
        get() = loadState.loadedValue?.posts?.sumOf { post -> post.thanksCount } ?: 0

    val bookmarks: List<MyBookmarkUiModel>
        get() = loadState.loadedValue?.bookmarks?.filter { it.isBookmarked } ?: emptyList()

    val bookmarkCount: Int
        get() = bookmarks.size
}