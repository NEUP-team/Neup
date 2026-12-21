package com.neup.presentation.ui.feed.postdetail.model

data class PostDetailPage(
    val post: PostDetailUiModel,
    val comments: List<PostCommentUiModel>
)