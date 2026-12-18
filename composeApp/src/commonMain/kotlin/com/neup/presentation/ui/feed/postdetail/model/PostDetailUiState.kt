package com.neup.presentation.ui.feed.postdetail.model

import com.neup.presentation.ui.model.LoadState

data class PostDetailUiState(
    val loadState: LoadState<PostDetailUiModel> = LoadState.Loading
)