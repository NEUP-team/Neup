package com.neup.presentation.ui.login

import androidx.compose.runtime.Composable
import com.neup.presentation.ui.login.model.LoginProvider

interface LoginProviderNavigation {
    fun navigateToProvider(provider: LoginProvider)
}

@Composable
expect fun rememberLoginProviderNavigation(): LoginProviderNavigation