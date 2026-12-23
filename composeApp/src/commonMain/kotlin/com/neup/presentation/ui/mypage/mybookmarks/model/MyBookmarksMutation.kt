package com.neup.presentation.ui.mypage.mybookmarks.model

import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.mypage.model.MyBookmarkUiModel

internal sealed interface MyBookmarksMutation {

    data class MyBookmarksLoaded(
        val bookmarks: CursorPageUiModel<MyBookmarkUiModel>
    ) : MyBookmarksMutation

    data object MyBookmarksLoadFailed : MyBookmarksMutation

    data class NextMyBookmarksLoaded(
        val bookmarks: CursorPageUiModel<MyBookmarkUiModel>
    ) : MyBookmarksMutation

    data object NextMyBookmarksLoadFailed : MyBookmarksMutation

    data class BookmarkChanged(val post: PostDetailUiModel) : MyBookmarksMutation
}