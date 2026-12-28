package com.neup.presentation.ui.login

import androidx.lifecycle.ViewModel
import com.neup.presentation.ui.login.model.LoginUiAction

class LoginViewModel(
    private val loginProviderNavigation: LoginProviderNavigation
) : ViewModel() {
    fun onAction(action: LoginUiAction) {
        when (action) {
            is LoginUiAction.ProviderClick -> {
                loginProviderNavigation.navigateToProvider(action.provider)
            }
        }
    }
}