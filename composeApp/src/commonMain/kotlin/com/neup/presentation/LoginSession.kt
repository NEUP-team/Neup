package com.neup.presentation

import com.neup.presentation.model.LoginState
import com.neup.presentation.model.LogoutReason
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class LoginSession {
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Checking)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()
    val isLoggedIn: Flow<Boolean> = loginState
        .map { loginState -> loginState is LoginState.LoggedIn }
        .distinctUntilChanged()

    private val _logouts = MutableSharedFlow<LogoutReason>()
    val logouts: SharedFlow<LogoutReason> = _logouts.asSharedFlow()

    fun update(loginState: LoginState) {
        _loginState.value = loginState
    }

    fun finishChecking(loginState: LoginState) {
        _loginState.compareAndSet(expect = LoginState.Checking, update = loginState)
    }

    suspend fun completeLogout(reason: LogoutReason) {
        update(LoginState.LoggedOut)
        _logouts.emit(reason)
    }
}