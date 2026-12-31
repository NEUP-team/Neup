package com.neup.presentation.ui.login.logincallback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.user.usecase.GetLoginUserUseCase
import com.neup.presentation.LoginSession
import com.neup.presentation.RestrictionGuide
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.analytics.updateAnalyticsUser
import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.model.RestrictionType
import com.neup.presentation.model.toLoginState
import com.neup.presentation.ui.login.logincallback.model.LoginCallbackUiEvent
import com.neup.presentation.ui.model.ViolatedRule
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class LoginCallbackViewModel(
    isLoginFailed: Boolean,
    isSignupRequired: Boolean,
    private val isAccountRestored: Boolean,
    isAccountSuspended: Boolean,
    private val violatedRule: ViolatedRule,
    private val getLoginUserUseCase: GetLoginUserUseCase,
    private val loginSession: LoginSession,
    private val restrictionGuide: RestrictionGuide
) : ViewModel() {
    private val _uiEvent = Channel<LoginCallbackUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<LoginCallbackUiEvent> = _uiEvent.receiveAsFlow()

    init {
        completeLogin(
            isLoginFailed = isLoginFailed,
            isSignupRequired = isSignupRequired,
            isAccountSuspended = isAccountSuspended
        )
    }

    private fun sendEvent(event: LoginCallbackUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun fetchLoginUser() {
        viewModelScope.launch {
            getLoginUserUseCase()
                .onSuccess { loginUser ->
                    val isNicknameConfirmed = loginUser.user.isNicknameConfirmed
                    val isConsentRequired = loginUser.consent.isRequired
                    val loginState = loginUser.toLoginState()
                    loginSession.update(loginState)
                    if (!isConsentRequired) {
                        updateAnalyticsUser(loginState)
                        trackEvent(AnalyticsEvent.LoginComplete(!isNicknameConfirmed))
                    }
                    val event = when {
                        isConsentRequired -> LoginCallbackUiEvent.NavigateToConsent
                        isNicknameConfirmed -> LoginCallbackUiEvent.NavigateToReturnRoute
                        else -> LoginCallbackUiEvent.NavigateToNickname
                    }
                    if (isAccountRestored) {
                        sendEvent(LoginCallbackUiEvent.ShowAccountRestoredSnackbar)
                    }
                    sendEvent(event)
                }
                .onFailure {
                    failLogin()
                }
        }
    }

    private fun completeLogin(
        isLoginFailed: Boolean,
        isSignupRequired: Boolean,
        isAccountSuspended: Boolean
    ) {
        when {
            isAccountSuspended -> showAccountSuspended()
            isLoginFailed -> failLogin()
            isSignupRequired -> sendEvent(LoginCallbackUiEvent.NavigateToConsent)
            else -> fetchLoginUser()
        }
    }

    private fun showAccountSuspended() {
        val notice = RestrictionNotice(
            type = RestrictionType.ACCOUNT_SUSPENDED,
            violatedRule = violatedRule
        )
        restrictionGuide.show(notice)
        sendEvent(LoginCallbackUiEvent.NavigateToLogin)
    }

    private fun failLogin() {
        sendEvent(LoginCallbackUiEvent.ShowLoginFailedSnackbar)
        sendEvent(LoginCallbackUiEvent.NavigateToLogin)
    }
}