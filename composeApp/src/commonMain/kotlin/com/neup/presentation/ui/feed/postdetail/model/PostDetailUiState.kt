package com.neup.presentation.ui.feed.postdetail.model

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class PostDetailUiState(
    val loadState: LoadState<PostDetailPage> = LoadState.Loading,
    val isCommentInputFilled: Boolean = false,
    val isRequesting: Boolean = false
) {
    val isThanksRequestEnabled: Boolean
        get() = loadState.loadedValue?.post?.isMine == false && !isRequesting

    val isCommentSubmitEnabled: Boolean
        get() = isCommentInputFilled && !isRequesting

    companion object {
        const val COMMENT_MAX_LENGTH = 200
    }
}