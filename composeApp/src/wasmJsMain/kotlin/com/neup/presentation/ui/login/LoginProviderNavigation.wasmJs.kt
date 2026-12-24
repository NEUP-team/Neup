package com.neup.presentation.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.neup.presentation.ui.login.model.LoginProvider
import kotlinx.browser.window

private const val AUTHORIZATION_PATH = "/oauth2/authorization"

@Composable
actual fun rememberLoginProviderNavigation(): LoginProviderNavigation =
    remember { WebLoginProviderNavigation() }

private class WebLoginProviderNavigation : LoginProviderNavigation {
    override fun navigateToProvider(provider: LoginProvider) {
        window.location.replace("$AUTHORIZATION_PATH/${provider.apiValue}")
    }
}