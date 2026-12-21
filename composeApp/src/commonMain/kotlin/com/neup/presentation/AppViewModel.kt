package com.neup.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetUnseenReactionCountUseCase
import com.neup.presentation.model.AppMutation
import com.neup.presentation.model.AppUiState
import com.neup.presentation.ui.reaction.ReactionChangeBus
import com.neup.presentation.ui.reaction.model.ReactionChange
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    private val getUnseenReactionCountUseCase: GetUnseenReactionCountUseCase,
    private val reactionChangeBus: ReactionChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        observeReactionChange()
        fetchUnseenReactionCount()
    }

    private fun observeReactionChange() {
        viewModelScope.launch {
            reactionChangeBus.changes.collect { change ->
                when (change) {
                    ReactionChange.ReactionsSeen -> {
                        _uiState.update { reduce(it, AppMutation.ReactionsSeen) }
                    }
                }
            }
        }
    }

    private fun fetchUnseenReactionCount() {
        viewModelScope.launch {
            getUnseenReactionCountUseCase()
                .onSuccess { count ->
                    val mutation = AppMutation.UnseenReactionCountLoaded(count)
                    _uiState.update { reduce(it, mutation) }
                }
        }
    }
}