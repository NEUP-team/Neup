package com.neup.presentation.ui.feed.postdetail.model

internal sealed interface PostDetailMutation {

    data class PostDetailLoaded(val post: PostDetailUiModel) : PostDetailMutation

    data object PostDetailNotFound : PostDetailMutation

    data object PostDetailLoadFailed : PostDetailMutation
}