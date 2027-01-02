package com.neup.presentation.ui.feed.postdetail.model

sealed interface PostDetailUiEvent {

    data object NavigateBack : PostDetailUiEvent

    data class NavigateToPostEdit(val postId: Long) : PostDetailUiEvent

    data class NavigateToPostDetail(val postId: Long) : PostDetailUiEvent

    data class NavigateToRelatedPosts(val postId: Long) : PostDetailUiEvent

    data object NavigateToFeed : PostDetailUiEvent

    data object ShowLoadFailedSnackbar : PostDetailUiEvent

    data object ShowHighlightedCommentUnavailableSnackbar : PostDetailUiEvent

    data object ShowTooManyRequestsSnackbar : PostDetailUiEvent

    data object ShowReportedSnackbar : PostDetailUiEvent

    data object ShowReportFailedSnackbar : PostDetailUiEvent

    data object ShowCommentNotFoundSnackbar : PostDetailUiEvent

    data object ShowActionFailedSnackbar : PostDetailUiEvent

    data object ShowBookmarkFailedSnackbar : PostDetailUiEvent

    data object ShowLinkCopiedSnackbar : PostDetailUiEvent

    data object ShowShareFailedSnackbar : PostDetailUiEvent

    data object ShowContactCopiedSnackbar : PostDetailUiEvent

    data object ShowContactCopyFailedSnackbar : PostDetailUiEvent

    data object ShowCommentSubmitFailedSnackbar : PostDetailUiEvent

    data object ShowCommentDeleteFailedSnackbar : PostDetailUiEvent

    data object ShowPostDeletedSnackbar : PostDetailUiEvent

    data object ShowPostDeleteFailedSnackbar : PostDetailUiEvent
}