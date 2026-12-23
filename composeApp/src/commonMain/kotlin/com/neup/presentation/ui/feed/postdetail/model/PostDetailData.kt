package com.neup.presentation.ui.feed.postdetail.model

import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

data class PostDetailData(
    val post: PostDetailUiModel,
    val relatedPosts: CursorPageUiModel<PostUiModel>,
    val comments: CursorPageUiModel<PostCommentUiModel>
)