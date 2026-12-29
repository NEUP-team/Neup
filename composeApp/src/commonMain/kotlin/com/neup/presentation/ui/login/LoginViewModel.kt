package com.neup.presentation.ui.login

import androidx.lifecycle.ViewModel
import com.neup.presentation.link.LinkOpener
import com.neup.presentation.ui.component.NeupLegalLinksDefaults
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

            LoginUiAction.TermsClick -> linkOpener.open(NeupLegalLinksDefaults.TERMS_URL)

            LoginUiAction.PrivacyPolicyClick -> {
                linkOpener.open(NeupLegalLinksDefaults.PRIVACY_POLICY_URL)
            }
        }
    }
}