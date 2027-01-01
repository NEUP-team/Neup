package com.neup.presentation.ui.feed.postdetail.model

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class PostDetailUiState(
    val loginState: LoginState = LoginState.Checking,
    val isLoginGuideDialogVisible: Boolean = false,
    val isRestrictionDialogVisible: Boolean = false,
    val loadState: LoadState<PostDetailData> = LoadState.Loading,
    val isCommentInputFilled: Boolean = false,
    val isPostReported: Boolean = false,
    val reportedCommentIds: Set<Long> = emptySet(),
    val expandedGuideOrders: Set<Int> = emptySet(),
    val dialog: PostDetailDialog? = null,
    val selectedReportReason: PostReportReason? = null,
    val deleteTargetCommentId: Long? = null,
    val reportTargetCommentId: Long? = null,
    val isRequesting: Boolean = false,
    val submittingComment: PostCommentUiModel? = null,
    val isCommentListLoading: Boolean = false,
    val isCommentListLoadFailed: Boolean = false
) {
    internal val isReportable: Boolean
        get() = !loginState.isLoginRequired

    val isThanksRequestEnabled: Boolean
        get() = loadState.loadedValue?.post?.isMine == false && !isRequesting

    internal val isThanksRequestable: Boolean
        get() = isThanksRequestEnabled && !loginState.isLoginRequired

    val isBookmarkRequestEnabled: Boolean
        get() = loadState.loadedValue?.post?.isMine == false && !isRequesting

    internal val isBookmarkRequestable: Boolean
        get() = isBookmarkRequestEnabled && !loginState.isLoginRequired

    val isCommentSubmitEnabled: Boolean
        get() = isCommentInputFilled && !isRequesting

    internal val isCommentSubmittable: Boolean
        get() = isCommentSubmitEnabled && !loginState.isLoginRequired

    val isAnyDialogVisible: Boolean
        get() = dialog != null || isLoginGuideDialogVisible || isRestrictionDialogVisible

    val isReportSubmitEnabled: Boolean
        get() = selectedReportReason != null && !isRequesting

    val isPostDeleteRequestEnabled: Boolean
        get() = loadState.loadedValue?.post?.isMine == true && !isRequesting

    internal val isCommentDeleteRequestEnabled: Boolean
        get() = deleteTargetCommentId != null && !isRequesting

    internal val isCommentsEndReachEnabled: Boolean
        get() = isCommentsLoadMoreEnabled && !isCommentListLoadFailed

    internal val isCommentsLoadMoreEnabled: Boolean
        get() = loadState.loadedValue?.comments?.hasNext == true && !isCommentListLoading

    companion object {
        const val RELATED_POST_COUNT = 3
        const val COMMENT_MAX_LENGTH = 200
        const val REPORT_DETAIL_MAX_LENGTH = 200
    }
}