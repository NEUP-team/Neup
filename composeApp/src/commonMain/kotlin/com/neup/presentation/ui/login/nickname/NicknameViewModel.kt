package com.neup.presentation.ui.login.nickname

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.user.usecase.UpdateNicknameUseCase
import com.neup.presentation.LoginSession
import com.neup.presentation.model.LoginState
import com.neup.presentation.model.toLoginState
import com.neup.presentation.ui.login.nickname.model.NicknameError
import com.neup.presentation.ui.login.nickname.model.NicknameErrorCode
import com.neup.presentation.ui.login.nickname.model.NicknameMutation
import com.neup.presentation.ui.login.nickname.model.NicknameUiAction
import com.neup.presentation.ui.login.nickname.model.NicknameUiEvent
import com.neup.presentation.ui.login.nickname.model.NicknameUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NicknameViewModel(
    private val updateNicknameUseCase: UpdateNicknameUseCase,
    private val loginSession: LoginSession
) : ViewModel() {
    private val _uiState = MutableStateFlow(NicknameUiState())
    val uiState: StateFlow<NicknameUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<NicknameUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<NicknameUiEvent> = _uiEvent.receiveAsFlow()

    val inputFieldState = TextFieldState()

    init {
        observeInput()
        observeLoginState()
    }

    fun onAction(action: NicknameUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: NicknameUiState, action: NicknameUiAction) {
        when (action) {
            NicknameUiAction.SubmitClick -> submitNickname(state)
        }
    }

    private fun sendEvent(event: NicknameUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeInput() {
        viewModelScope.launch {
            snapshotFlow { inputFieldState.text.toString() }
                .collect { nickname ->
                    val mutation = NicknameMutation.InputEdited(isValidNickname(nickname))
                    _uiState.update { reduce(it, mutation) }
                }
        }
    }

    private fun observeLoginState() {
        viewModelScope.launch {
            loginSession.loginState.collect { loginState ->
                when (loginState) {
                    LoginState.Checking -> Unit

                    LoginState.LoggedOut -> sendEvent(NicknameUiEvent.NavigateToLogin)

                    is LoginState.LoggedIn -> handleLoggedIn(loginState)
                }
            }
        }
    }

    private fun handleLoggedIn(loginState: LoginState.LoggedIn) {
        if (loginState.isNicknameConfirmed) {
            sendEvent(NicknameUiEvent.NavigateToReturnRoute)
            return
        }

        val nickname = loginState.nickname ?: return
        inputFieldState.setTextAndPlaceCursorAtEnd(nickname)
    }

    private fun submitNickname(state: NicknameUiState) {
        if (!state.isSubmittable) return

        val nickname = inputFieldState.text.toString()
        viewModelScope.launch {
            updateNicknameUseCase(nickname)
                .onSuccess { user ->
                    loginSession.update(user.toLoginState())
                }
                .onFailure { exception ->
                    handleSubmitFailure(exception)
                }
        }
    }

    private fun handleSubmitFailure(exception: Throwable) {
        val error = when ((exception as? ApiErrorException)?.code) {
            NicknameErrorCode.INVALID_REQUEST -> NicknameError.FORMAT
            NicknameErrorCode.NICKNAME_DUPLICATED -> NicknameError.DUPLICATED
            else -> null
        }

        if (error == null) {
            _uiState.update { reduce(it, NicknameMutation.RequestFailed) }
            sendEvent(NicknameUiEvent.ShowSubmitFailedSnackbar)
        } else {
            _uiState.update { reduce(it, NicknameMutation.NicknameRejected(error)) }
        }
    }

    private fun isValidNickname(nickname: String): Boolean =
        nickname.length >= NicknameUiState.NICKNAME_MIN_LENGTH && nicknamePattern.matches(nickname)

    companion object {
        private val nicknamePattern = Regex("[가-힣a-zA-Z0-9_]+")
    }
}