package com.neup.presentation.ui.feed.postdetail.model

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

internal sealed interface PostDetailMutation {

    sealed interface RequestFinished : PostDetailMutation

    data object RequestFailed : RequestFinished

    data class PostDetailLoaded(val data: PostDetailData) : PostDetailMutation

    data object PostDetailNotFound : RequestFinished

    data object PostDetailLoadFailed : PostDetailMutation

    data class RelatedPostsLoaded(
        val relatedPosts: CursorPageUiModel<PostUiModel>
    ) : PostDetailMutation

    data class NextCommentsLoaded(
        val comments: CursorPageUiModel<PostCommentUiModel>
    ) : PostDetailMutation

    data object NextCommentsLoadFailed : PostDetailMutation

    data class LoginStateChanged(val loginState: LoginState) : PostDetailMutation

    data class LoginGuideChanged(val isVisible: Boolean) : PostDetailMutation

    data class RestrictionNoticeChanged(val isVisible: Boolean) : PostDetailMutation

    data class ThanksChanged(
        val thanksCount: Int,
        val isThanked: Boolean
    ) : RequestFinished

    data class BookmarkChanged(val isBookmarked: Boolean) : RequestFinished

    data class CommentInputEdited(val isFilled: Boolean) : PostDetailMutation

    data class CommentSubmitStarted(val comment: PostCommentUiModel) : PostDetailMutation

    data class CommentCreated(val comment: PostCommentUiModel) : RequestFinished

    data object PostReported : RequestFinished

    data class CommentDeleted(val commentId: Long) : RequestFinished

    data class CommentReported(val commentId: Long) : RequestFinished

    data class PostUpdated(val post: PostDetailUiModel) : PostDetailMutation
}