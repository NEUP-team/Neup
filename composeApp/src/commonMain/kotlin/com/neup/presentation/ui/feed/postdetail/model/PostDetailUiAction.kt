package com.neup.presentation.ui.feed.postdetail.model

sealed interface PostDetailUiAction {

    sealed interface StateOnly : PostDetailUiAction

    sealed interface SideEffectOnly : PostDetailUiAction

    data object BackClick : SideEffectOnly

    data object ContactCopyClick : SideEffectOnly

    data object PostReportClick : PostDetailUiAction

    data class GuideToggle(val guideOrder: Int) : PostDetailUiAction

    data class GuideLinkClick(
        val guideOrder: Int,
        val url: String
    ) : SideEffectOnly

    data object ThanksClick : PostDetailUiAction

    data object ThanksCancelClick : PostDetailUiAction

    data object ShareClick : SideEffectOnly

    data object BookmarkClick : PostDetailUiAction

    data object BookmarkCancelClick : PostDetailUiAction

    data object EditClick : SideEffectOnly

    data object PostDeleteClick : StateOnly

    data class RelatedPostClick(val postId: Long) : SideEffectOnly

    data object RelatedPostsViewAllClick : SideEffectOnly

    data object DisabledCommentInputClick : SideEffectOnly

    data object CommentSubmitClick : PostDetailUiAction

    data class CommentDeleteClick(val commentId: Long) : StateOnly

    data class CommentReportClick(val commentId: Long) : PostDetailUiAction

    data object CommentsEndReach : PostDetailUiAction

    data object CommentsLoadMoreClick : PostDetailUiAction

    data object FeedClick : SideEffectOnly

    data class ReportReasonSelect(val reason: PostReportReason) : StateOnly

    data object PostReportConfirm : PostDetailUiAction

    data object PostReportDismiss : StateOnly

    data object PostDeleteConfirm : PostDetailUiAction

    data object PostDeleteDismiss : StateOnly

    data object CommentDeleteConfirm : PostDetailUiAction

    data object CommentDeleteDismiss : StateOnly

    data object CommentReportConfirm : PostDetailUiAction

    data object CommentReportDismiss : StateOnly
}