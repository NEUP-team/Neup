package com.neup.presentation.ui.postwrite

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.model.PostCreateBoard
import com.neup.domain.feature.post.usecase.CreatePostUseCase
import com.neup.presentation.ui.postwrite.model.PostWriteMutation
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiEvent
import com.neup.presentation.ui.postwrite.model.PostWriteUiState
import com.neup.presentation.ui.postwrite.model.toBoard
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostWriteViewModel(
    private val createPostUseCase: CreatePostUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(PostWriteUiState())
    val uiState: StateFlow<PostWriteUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PostWriteUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PostWriteUiEvent> = _uiEvent.receiveAsFlow()

    val reasonFieldState = TextFieldState()

    init {
        observeReasonText()
    }

    fun onAction(action: PostWriteUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: PostWriteUiState, action: PostWriteUiAction) {
        when (action) {
            is PostWriteUiAction.StateOnly -> Unit

            PostWriteUiAction.SubmitClick -> submitPost(state)

            PostWriteUiAction.LeaveConfirm -> sendEvent(PostWriteUiEvent.ProceedLeave)

            PostWriteUiAction.LeaveDismiss -> sendEvent(PostWriteUiEvent.CancelLeave)
        }
    }

    private fun sendEvent(event: PostWriteUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeReasonText() {
        viewModelScope.launch {
            snapshotFlow { reasonFieldState.text.toString() }
                .collect { reason ->
                    val mutation = PostWriteMutation.ReasonEdited(isBlank = reason.isBlank())
                    _uiState.update { reduce(it, mutation) }
                }
        }
    }

    private fun submitPost(state: PostWriteUiState) {
        if (!state.isSubmittable) return

        val category = state.category ?: return
        val starters = state.starters
            .filter { starter -> starter.isComplete }
            .mapIndexed { index, starter ->
                val order = index + 1
                starter.toBoard(order)
            }
        val nextStep = state.nextStep.trim()
        val post = PostCreateBoard(
            subjectName = state.subjectName.trim(),
            category = category.name,
            reason = reasonFieldState.text.toString().trim(),
            starters = starters,
            nextStep = nextStep.ifEmpty { null },
            hooks = state.hooks.map { hook -> hook.name }
        )

        viewModelScope.launch {
            createPostUseCase(post)
                .onSuccess { postId ->
                    sendEvent(PostWriteUiEvent.NavigateToPostDetail(postId))
                }
                .onFailure {
                    _uiState.update { reduce(it, PostWriteMutation.RequestFailed) }
                    sendEvent(PostWriteUiEvent.ShowSubmitFailedSnackbar)
                }
        }
    }
}