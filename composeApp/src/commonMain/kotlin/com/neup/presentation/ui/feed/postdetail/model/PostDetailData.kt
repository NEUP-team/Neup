package com.neup.presentation.ui.feed.postdetail.model

import com.neup.presentation.ui.feed.model.PostUiModel

data class PostDetailData(
    val post: PostDetailUiModel,
    val relatedPosts: List<PostUiModel>,
    val comments: List<PostCommentUiModel>
)