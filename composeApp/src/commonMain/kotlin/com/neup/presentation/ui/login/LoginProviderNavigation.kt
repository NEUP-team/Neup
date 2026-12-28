package com.neup.presentation.ui.login

import com.neup.presentation.ui.login.model.LoginProvider

interface LoginProviderNavigation {
    fun navigateToProvider(provider: LoginProvider)
}