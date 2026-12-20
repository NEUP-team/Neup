package com.neup.presentation.ui.postwrite

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PostWriteViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PostWriteUiState())
    val uiState: StateFlow<PostWriteUiState> = _uiState.asStateFlow()

    val reasonFieldState = TextFieldState()

    fun onAction(action: PostWriteUiAction) {
        _uiState.update { reduce(it, action) }
    }
}