package com.neup.presentation.ui.login.logincallback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.user.usecase.GetMyInfoUseCase
import com.neup.presentation.LoginSession
import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.login.logincallback.model.LoginCallbackUiEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class LoginCallbackViewModel(
    isLoginFailed: Boolean,
    private val getMyInfoUseCase: GetMyInfoUseCase,
    private val loginSession: LoginSession
) : ViewModel() {
    private val _uiEvent = Channel<LoginCallbackUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<LoginCallbackUiEvent> = _uiEvent.receiveAsFlow()

    init {
        completeLogin(isLoginFailed)
    }

    private fun sendEvent(event: LoginCallbackUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun fetchMyInfo() {
        viewModelScope.launch {
            getMyInfoUseCase()
                .onSuccess { user ->
                    loginSession.update(LoginState.LoggedIn(user.nickname))
                    val event = if (user.nickname == null) {
                        LoginCallbackUiEvent.NavigateToNickname
                    } else {
                        LoginCallbackUiEvent.NavigateToReturnRoute
                    }
                    sendEvent(event)
                }
                .onFailure {
                    failLogin()
                }
        }
    }

    private fun completeLogin(isLoginFailed: Boolean) {
        if (isLoginFailed) failLogin() else fetchMyInfo()
    }

    private fun failLogin() {
        sendEvent(LoginCallbackUiEvent.ShowLoginFailedSnackbar)
        sendEvent(LoginCallbackUiEvent.NavigateToLogin)
    }
}