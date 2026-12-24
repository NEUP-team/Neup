package com.neup.presentation.ui.mypage.model

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel

internal sealed interface MyPageMutation {

    sealed interface RequestFinished : MyPageMutation

    data object RequestFailed : RequestFinished

    data class MyPageLoaded(val data: MyPageData) : MyPageMutation

    data object MyPageLoadFailed : MyPageMutation

    data class LoginStateChanged(val loginState: LoginState) : MyPageMutation

    data object LoggedOut : RequestFinished

    data class BookmarkChanged(val post: PostDetailUiModel) : MyPageMutation

    data class PostUpdated(val post: PostDetailUiModel) : MyPageMutation

    data class PostDeleted(
        val postId: Long,
        val thanksCount: Int
    ) : MyPageMutation
}