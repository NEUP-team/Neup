package com.neup.presentation.ui.login

import androidx.lifecycle.ViewModel
import com.neup.presentation.link.LegalUrls
import com.neup.presentation.link.LinkOpener
import com.neup.presentation.ui.login.model.LoginUiAction

class LoginViewModel(
    private val loginProviderNavigation: LoginProviderNavigation,
    private val linkOpener: LinkOpener
) : ViewModel() {
    fun onAction(action: LoginUiAction) {
        when (action) {
            is LoginUiAction.ProviderClick -> {
                loginProviderNavigation.navigateToProvider(action.provider)
            }

            LoginUiAction.TermsClick -> linkOpener.open(LegalUrls.TERMS)

            LoginUiAction.PrivacyPolicyClick -> {
                linkOpener.open(LegalUrls.PRIVACY_POLICY)
            }
        }
    }
}