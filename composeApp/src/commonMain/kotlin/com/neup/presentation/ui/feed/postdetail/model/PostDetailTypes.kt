package com.neup.presentation.ui.feed.postdetail.model

sealed interface PostDetailLoadState {

    data object Loading : PostDetailLoadState

    data class Loaded(val post: PostDetailUiModel) : PostDetailLoadState

    data object NotFound : PostDetailLoadState

    data object Failed : PostDetailLoadState
}