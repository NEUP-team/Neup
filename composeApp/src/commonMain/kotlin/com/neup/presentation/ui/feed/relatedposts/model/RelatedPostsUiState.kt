package com.neup.presentation.ui.feed.relatedposts.model

import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.LoadState

data class RelatedPostsUiState(
    val loadState: LoadState<List<PostUiModel>> = LoadState.Loading
)