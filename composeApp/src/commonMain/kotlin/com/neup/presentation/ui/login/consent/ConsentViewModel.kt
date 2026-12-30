package com.neup.presentation.ui.login.consent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.auth.usecase.LogoutUseCase
import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import com.neup.domain.feature.user.usecase.GetLoginUserUseCase
import com.neup.domain.feature.user.usecase.UpdateMyConsentUseCase
import com.neup.presentation.LoginSession
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.analytics.updateAnalyticsUser
import com.neup.presentation.link.LegalUrls
import com.neup.presentation.link.LinkOpener
import com.neup.presentation.model.LoginState
import com.neup.presentation.model.LogoutReason
import com.neup.presentation.model.toLoginState
import com.neup.presentation.ui.login.consent.model.ConsentErrorCode
import com.neup.presentation.ui.login.consent.model.ConsentMutation
import com.neup.presentation.ui.login.consent.model.ConsentUiAction
import com.neup.presentation.ui.login.consent.model.ConsentUiEvent
import com.neup.presentation.ui.login.consent.model.ConsentUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConsentViewModel(
    private val getLoginUserUseCase: GetLoginUserUseCase,
    private val updateMyConsentUseCase: UpdateMyConsentUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val loginSession: LoginSession,
    private val linkOpener: LinkOpener
) : ViewModel() {
    private val _uiState = MutableStateFlow(ConsentUiState())
    val uiState: StateFlow<ConsentUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ConsentUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ConsentUiEvent> = _uiEvent.receiveAsFlow()

    private var observeLoginStateJob: Job? = null

    init {
        observeLoginState()
    }

    fun onAction(action: ConsentUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ConsentUiState, action: ConsentUiAction) {
        when (action) {
            is ConsentUiAction.StateOnly -> Unit

            ConsentUiAction.TermsClick -> linkOpener.open(LegalUrls.TERMS)

            ConsentUiAction.SubmitClick -> submitConsent(state)

            ConsentUiAction.PrivacyPolicyClick -> linkOpener.open(LegalUrls.PRIVACY_POLICY)

            ConsentUiAction.DeclineClick -> declineConsent(state)
        }
    }

    private fun sendEvent(event: ConsentUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeLoginState() {
        observeLoginStateJob = viewModelScope.launch {
            loginSession.loginState.collect { loginState ->
                when (loginState) {
                    LoginState.Checking -> Unit

                    LoginState.LoggedOut -> sendEvent(ConsentUiEvent.NavigateToLogin)

                    is LoginState.ConsentRequired -> {
                        val mutation = ConsentMutation.TermsVersionChanged(loginState.termsVersion)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is LoginState.LoggedIn -> {
                        val event = if (loginState.isNicknameConfirmed) {
                            ConsentUiEvent.NavigateBack
                        } else {
                            ConsentUiEvent.NavigateToNickname
                        }
                        sendEvent(event)
                    }
                }
            }
        }
    }

    private fun submitConsent(state: ConsentUiState) {
        if (!state.isSubmitEnabled) return

        val termsVersion = state.termsVersion ?: return
        val consent = ConsentUpdateBoard(
            termsVersion = termsVersion,
            isOver14 = state.isOver14Checked,
            isTermsAgreed = state.isTermsChecked,
            isAnalyticsAgreed = state.isAnalyticsChecked
        )
        viewModelScope.launch {
            updateMyConsentUseCase(consent)
                .onSuccess { updatedConsent ->
                    completeLogin(updatedConsent)
                }
                .onFailure { exception ->
                    handleSubmitFailure(exception)
                }
        }
    }

    private fun completeLogin(consent: ConsentBoard) {
        val consentState = loginSession.loginState.value as? LoginState.ConsentRequired ?: return
        val loginState = consent.toLoginState(consentState.loggedInState)

        loginSession.update(loginState)
        updateAnalyticsUser(loginState)
        trackEvent(AnalyticsEvent.LoginComplete(!consentState.loggedInState.isNicknameConfirmed))
    }

    private suspend fun handleSubmitFailure(exception: Throwable) {
        val event = when ((exception as? ApiErrorException)?.code) {
            ConsentErrorCode.TERMS_VERSION_MISMATCH -> refreshTermsVersion()
            ConsentErrorCode.TOO_MANY_REQUESTS -> ConsentUiEvent.ShowTooManyRequestsSnackbar
            else -> ConsentUiEvent.ShowSubmitFailedSnackbar
        }
        _uiState.update { reduce(it, ConsentMutation.RequestFailed) }
        sendEvent(event)
    }

    private suspend fun refreshTermsVersion(): ConsentUiEvent =
        getLoginUserUseCase().fold(
            onSuccess = { loginUser ->
                loginSession.update(loginUser.toLoginState())
                ConsentUiEvent.ShowTermsChangedSnackbar
            },
            onFailure = { ConsentUiEvent.ShowSubmitFailedSnackbar }
        )

    private fun declineConsent(state: ConsentUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            logoutUseCase()
                .onSuccess {
                    observeLoginStateJob?.cancel()
                    loginSession.completeLogout(LogoutReason.LOGOUT)
                }
                .onFailure {
                    _uiState.update { reduce(it, ConsentMutation.RequestFailed) }
                    sendEvent(ConsentUiEvent.ShowDeclineFailedSnackbar)
                }
        }
    }
}