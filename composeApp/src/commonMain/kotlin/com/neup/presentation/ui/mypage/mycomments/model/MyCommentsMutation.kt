package com.neup.presentation.ui.mypage.mycomments.model

import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

internal sealed interface MyCommentsMutation {

    data class MyCommentsLoaded(
        val comments: CursorPageUiModel<MyCommentUiModel>
    ) : MyCommentsMutation

    data object MyCommentsLoadFailed : MyCommentsMutation

    data class NextMyCommentsLoaded(
        val comments: CursorPageUiModel<MyCommentUiModel>
    ) : MyCommentsMutation

    data object NextMyCommentsLoadFailed : MyCommentsMutation

    data class PostUpdated(val post: PostDetailUiModel) : MyCommentsMutation

    data class PostDeleted(val postId: Long) : MyCommentsMutation

    data class MyCommentCreated(val comment: MyCommentUiModel) : MyCommentsMutation

    data class MyCommentDeleted(val commentId: Long) : MyCommentsMutation
}