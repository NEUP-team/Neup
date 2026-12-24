package com.neup.presentation.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.presentation.ui.login.model.LoginUiAction
import com.neup.presentation.ui.login.model.LoginUiEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val _uiEvent = Channel<LoginUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<LoginUiEvent> = _uiEvent.receiveAsFlow()

    fun onAction(action: LoginUiAction) {
        when (action) {
            is LoginUiAction.ProviderClick -> {
                sendEvent(LoginUiEvent.NavigateToProvider(action.provider))
            }
        }
    }

    private fun sendEvent(event: LoginUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }
}