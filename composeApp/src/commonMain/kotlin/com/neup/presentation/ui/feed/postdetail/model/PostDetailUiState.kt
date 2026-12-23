package com.neup.presentation.ui.feed.postdetail.model

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class PostDetailUiState(
    val loadState: LoadState<PostDetailData> = LoadState.Loading,
    val isCommentInputFilled: Boolean = false,
    val dialog: PostDetailDialog? = null,
    val deleteTargetCommentId: Long? = null,
    val isRequesting: Boolean = false,
    val isCommentListLoading: Boolean = false
) {
    val isThanksRequestEnabled: Boolean
        get() = loadState.loadedValue?.post?.isMine == false && !isRequesting

    val isBookmarkRequestEnabled: Boolean
        get() = loadState.loadedValue?.post?.isMine == false && !isRequesting

    val isCommentSubmitEnabled: Boolean
        get() = isCommentInputFilled && !isRequesting

    val isPostDeleteRequestEnabled: Boolean
        get() = loadState.loadedValue?.post?.isMine == true && !isRequesting

    internal val isCommentDeleteRequestEnabled: Boolean
        get() = deleteTargetCommentId != null && !isRequesting

    internal val isCommentsLoadMoreEnabled: Boolean
        get() = loadState.loadedValue?.comments?.hasNext == true && !isCommentListLoading

    companion object {
        const val RELATED_POST_COUNT = 3
        const val COMMENT_MAX_LENGTH = 200
    }
}