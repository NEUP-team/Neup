package com.neup.presentation.ui.reaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetReactionsUseCase
import com.neup.domain.feature.post.usecase.MarkReactionsSeenUseCase
import com.neup.domain.feature.post.usecase.ReadReactionUseCase
import com.neup.presentation.RestrictionGuide
import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.model.RestrictionType
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.model.ViolatedRule
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.reaction.model.ReactionChange
import com.neup.presentation.ui.reaction.model.ReactionKind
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
    private val getReactionsUseCase: GetReactionsUseCase,
    private val readReactionUseCase: ReadReactionUseCase,
    private val markReactionsSeenUseCase: MarkReactionsSeenUseCase,
    private val restrictionGuide: RestrictionGuide,
    private val reactionChangeBus: ReactionChangeBus,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReactionUiState())
    val uiState: StateFlow<ReactionUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ReactionUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ReactionUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observePostChange()
        fetchReactions()
    }

    fun onAction(action: ReactionUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ReactionUiState, action: ReactionUiAction) {
        when (action) {
            is ReactionUiAction.ReactionClick -> {
                readReaction(action.reactionId)
                openReaction(state, action.reactionId)
            }

            ReactionUiAction.EndReach -> fetchNextReactionsAtEnd(state)

            ReactionUiAction.LoadMoreClick -> fetchNextReactions(state)
        }
    }

    private fun sendEvent(event: ReactionUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> Unit

                    is PostChange.ThanksToggled -> Unit

                    is PostChange.BookmarkChanged -> Unit

                    is PostChange.Updated -> {
                        val mutation = ReactionMutation.PostUpdated(
                            postId = change.post.id,
                            subjectName = change.post.subjectName
                        )
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.Deleted -> {
                        val mutation = ReactionMutation.PostDeleted(change.postId)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.MyCommentCreated -> Unit

                    is PostChange.MyCommentDeleted -> Unit
                }
            }
        }
    }

    private fun fetchReactions() {
        viewModelScope.launch {
            getReactionsUseCase()
                .onSuccess { reactions ->
                    val mutation = ReactionMutation.ReactionsLoaded(reactions.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                    markReactionsSeen()
                }
                .onFailure {
                    _uiState.update { reduce(it, ReactionMutation.ReactionsLoadFailed) }
                    sendEvent(ReactionUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun fetchNextReactionsAtEnd(state: ReactionUiState) {
        if (!state.isEndReachEnabled) return

        fetchNextReactions(state)
    }

    private fun fetchNextReactions(state: ReactionUiState) {
        if (!state.isLoadMoreEnabled) return

        val cursor = state.loadState.loadedValue?.nextCursor ?: return

        viewModelScope.launch {
            getReactionsUseCase(cursor)
                .onSuccess { reactions ->
                    val mutation = ReactionMutation.NextReactionsLoaded(reactions.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, ReactionMutation.NextReactionsLoadFailed) }
                    sendEvent(ReactionUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun markReactionsSeen() {
        viewModelScope.launch {
            markReactionsSeenUseCase()
                .onSuccess { reactionChangeBus.send(ReactionChange.ReactionsSeen) }
        }
    }

    private fun readReaction(reactionId: Long) {
        viewModelScope.launch {
            readReactionUseCase(reactionId)
        }
    }

    private fun openReaction(state: ReactionUiState, reactionId: Long) {
        val reaction = state.loadState.loadedValue?.items?.find { it.id == reactionId } ?: return

        when (val kind = reaction.kind) {
            ReactionKind.Thanks,
            is ReactionKind.Comment,
            ReactionKind.PostHidden,
            ReactionKind.PostRestored,
            is ReactionKind.CommentRestored -> {
                sendEvent(ReactionUiEvent.NavigateToPostDetail(reaction.postId))
            }

            is ReactionKind.CommentHidden -> {
                showRestriction(RestrictionType.COMMENT_HIDDEN, reaction.violatedRule)
            }

            is ReactionKind.Warned -> {
                val type = if (kind.commentContent == null) {
                    RestrictionType.POST_WARNED
                } else {
                    RestrictionType.COMMENT_WARNED
                }
                showRestriction(type, reaction.violatedRule)
            }

            is ReactionKind.WriteSuspended -> {
                restrictionGuide.requestWriteSuspension(reaction.violatedRule)
            }

            ReactionKind.PostReportRemoved,
            ReactionKind.PostReportKept,
            ReactionKind.CommentReportRemoved,
            ReactionKind.CommentReportKept -> sendEvent(ReactionUiEvent.NavigateToMyReports)
        }
    }

    private fun showRestriction(type: RestrictionType, violatedRule: ViolatedRule) {
        restrictionGuide.show(RestrictionNotice(type = type, violatedRule = violatedRule))
    }
}