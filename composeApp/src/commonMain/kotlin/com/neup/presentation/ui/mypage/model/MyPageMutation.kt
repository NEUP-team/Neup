package com.neup.presentation.ui.mypage.model

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel

internal sealed interface MyPageMutation {

    data class MyPageLoaded(val data: MyPageData) : MyPageMutation

    data object MyPageLoadFailed : MyPageMutation

    data class MyStatsLoaded(val stats: MyPageStatsUiModel) : MyPageMutation

    data class LoginStateChanged(val loginState: LoginState) : MyPageMutation

    data class ThanksToggled(val post: PostDetailUiModel) : MyPageMutation

    data class BookmarkChanged(val isBookmarked: Boolean) : MyPageMutation

    data class PostUpdated(val post: PostDetailUiModel) : MyPageMutation

    data class PostDeleted(
        val postId: Long,
        val thanksCount: Int
    ) : MyPageMutation

    data object MyCommentCreated : MyPageMutation

    data object MyCommentDeleted : MyPageMutation
}