package com.neup.presentation.ui.feed.postdetail.model

internal sealed interface PostDetailMutation {

    sealed interface RequestFinished : PostDetailMutation

    data object RequestFailed : RequestFinished

    data class PostDetailLoaded(val page: PostDetailPage) : PostDetailMutation

    data object PostDetailNotFound : PostDetailMutation

    data object PostDetailLoadFailed : PostDetailMutation

    data object ThanksSent : RequestFinished

    data object ThanksCanceled : RequestFinished

    data object BookmarkAdded : RequestFinished

    data object BookmarkRemoved : RequestFinished

    data class CommentInputEdited(val isFilled: Boolean) : PostDetailMutation

    data class CommentCreated(val comment: PostCommentUiModel) : RequestFinished

    data class CommentDeleted(val commentId: Long) : RequestFinished

    data class PostUpdated(val post: PostDetailUiModel) : PostDetailMutation
}