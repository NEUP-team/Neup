package com.neup.presentation

import com.neup.presentation.model.LoginState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoginSession {
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Checking)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    fun update(loginState: LoginState) {
        _loginState.value = loginState
    }

    fun finishChecking(loginState: LoginState) {
        _loginState.compareAndSet(expect = LoginState.Checking, update = loginState)
    }
}