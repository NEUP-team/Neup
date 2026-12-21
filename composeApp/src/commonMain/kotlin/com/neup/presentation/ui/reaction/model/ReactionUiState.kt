package com.neup.presentation.ui.reaction.model

import com.neup.presentation.ui.model.LoadState

data class ReactionUiState(
    val loadState: LoadState<List<ReactionUiModel>> = LoadState.Loading
)