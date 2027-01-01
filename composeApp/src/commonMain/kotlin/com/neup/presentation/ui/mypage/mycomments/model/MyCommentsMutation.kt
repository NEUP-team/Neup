package com.neup.presentation.ui.mypage.mycomments.model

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
}