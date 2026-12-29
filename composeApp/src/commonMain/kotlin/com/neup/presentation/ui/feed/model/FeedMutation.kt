package com.neup.presentation.ui.feed.model

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel

internal sealed interface FeedMutation {

    sealed interface RequestFinished : FeedMutation

    data object RequestFailed : RequestFinished

    data class PostsLoaded(val postPage: PostPageUiModel) : FeedMutation

    data object PostsLoadFailed : FeedMutation

    data object PageLoadFailed : FeedMutation

    data class LoginStateChanged(val loginState: LoginState) : FeedMutation

    data class ThanksChanged(
        val postId: Long,
        val thanksCount: Int,
        val isThanked: Boolean
    ) : RequestFinished

    data class BookmarkChanged(
        val postId: Long,
        val isBookmarked: Boolean
    ) : RequestFinished

    data class PostThanksChanged(
        val postId: Long,
        val thanksCount: Int,
        val isThanked: Boolean
    ) : FeedMutation

    data class PostBookmarkChanged(
        val postId: Long,
        val isBookmarked: Boolean
    ) : FeedMutation

    data class PostUpdated(val post: PostDetailUiModel) : FeedMutation

    data class PostDeleted(val postId: Long) : FeedMutation

    data object WelcomeShown : FeedMutation
}