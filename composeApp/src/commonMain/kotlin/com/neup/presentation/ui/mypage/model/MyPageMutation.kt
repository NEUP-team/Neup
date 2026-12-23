package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

internal sealed interface MyPageMutation {

    data class MyPageLoaded(val data: MyPageData) : MyPageMutation

    data object MyPageLoadFailed : MyPageMutation

    data class NextPostsLoaded(
        val posts: CursorPageUiModel<MyPostUiModel>
    ) : MyPageMutation

    data object NextPostsLoadFailed : MyPageMutation

    data class NextBookmarksLoaded(
        val bookmarks: CursorPageUiModel<MyBookmarkUiModel>
    ) : MyPageMutation

    data object NextBookmarksLoadFailed : MyPageMutation

    data class BookmarkChanged(
        val postId: Long,
        val isBookmarked: Boolean
    ) : MyPageMutation

    data class PostUpdated(val post: PostDetailUiModel) : MyPageMutation

    data class PostDeleted(val postId: Long) : MyPageMutation
}