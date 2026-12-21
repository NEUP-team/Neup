package com.neup.presentation.ui.reaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetReactionsUseCase
import com.neup.presentation.ui.reaction.model.ReactionMutation
import com.neup.presentation.ui.reaction.model.ReactionUiAction
import com.neup.presentation.ui.reaction.model.ReactionUiEvent
import com.neup.presentation.ui.reaction.model.ReactionUiState
import com.neup.presentation.ui.reaction.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReactionViewModel(
    private val getReactionsUseCase: GetReactionsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReactionUiState())
    val uiState: StateFlow<ReactionUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ReactionUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ReactionUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchReactions()
    }

    fun onAction(action: ReactionUiAction) {
        when (action) {
            is ReactionUiAction.ReactionClick -> {
                sendEvent(ReactionUiEvent.NavigateToPostDetail(action.postId))
            }
        }
    }

    private fun sendEvent(event: ReactionUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun fetchReactions() {
        viewModelScope.launch {
            getReactionsUseCase()
                .onSuccess { reactions ->
                    val reactionUiModels = reactions.mapNotNull { it.toUiModel() }
                    val mutation = ReactionMutation.ReactionsLoaded(reactionUiModels)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, ReactionMutation.ReactionsLoadFailed) }
                    sendEvent(ReactionUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }
}