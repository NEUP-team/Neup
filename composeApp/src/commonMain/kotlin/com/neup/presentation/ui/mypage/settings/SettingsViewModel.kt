package com.neup.presentation.ui.mypage.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.auth.usecase.LogoutUseCase
import com.neup.domain.feature.user.usecase.WithdrawUseCase
import com.neup.presentation.LoginSession
import com.neup.presentation.link.LinkOpener
import com.neup.presentation.model.LogoutReason
import com.neup.presentation.ui.component.NeupLegalLinksDefaults
import com.neup.presentation.ui.mypage.settings.model.SettingsErrorCode
import com.neup.presentation.ui.mypage.settings.model.SettingsMutation
import com.neup.presentation.ui.mypage.settings.model.SettingsUiAction
import com.neup.presentation.ui.mypage.settings.model.SettingsUiEvent
import com.neup.presentation.ui.mypage.settings.model.SettingsUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val withdrawUseCase: WithdrawUseCase,
    private val loginSession: LoginSession,
    private val linkOpener: LinkOpener
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SettingsUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<SettingsUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observeLoginState()
    }

    fun onAction(action: SettingsUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: SettingsUiState, action: SettingsUiAction) {
        when (action) {
            is SettingsUiAction.StateOnly -> Unit

            SettingsUiAction.BackClick -> sendEvent(SettingsUiEvent.NavigateBack)

            SettingsUiAction.NicknameClick -> sendEvent(SettingsUiEvent.NavigateToNicknameEdit)

            SettingsUiAction.TermsClick -> linkOpener.open(NeupLegalLinksDefaults.TERMS_URL)

            SettingsUiAction.PrivacyPolicyClick -> {
                linkOpener.open(NeupLegalLinksDefaults.PRIVACY_POLICY_URL)
            }

            SettingsUiAction.LogoutClick -> logout(state)

            SettingsUiAction.WithdrawalConfirm -> withdraw(state)
        }
    }

    private fun sendEvent(event: SettingsUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeLoginState() {
        viewModelScope.launch {
            loginSession.loginState.collect { loginState ->
                _uiState.update { reduce(it, SettingsMutation.LoginStateChanged(loginState)) }
            }
        }
    }

    private fun logout(state: SettingsUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            logoutUseCase()
                .onSuccess {
                    loginSession.completeLogout(LogoutReason.LOGOUT)
                }
                .onFailure {
                    _uiState.update { reduce(it, SettingsMutation.RequestFailed) }
                    sendEvent(SettingsUiEvent.ShowLogoutFailedSnackbar)
                }
        }
    }

    private fun withdraw(state: SettingsUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            withdrawUseCase()
                .onSuccess {
                    loginSession.completeLogout(LogoutReason.WITHDRAWAL)
                }
                .onFailure { exception ->
                    _uiState.update { reduce(it, SettingsMutation.RequestFailed) }
                    sendEvent(withdrawalFailedEvent(exception))
                }
        }
    }

    private fun withdrawalFailedEvent(exception: Throwable): SettingsUiEvent =
        when ((exception as? ApiErrorException)?.code) {
            SettingsErrorCode.TOO_MANY_REQUESTS -> SettingsUiEvent.ShowTooManyRequestsSnackbar
            else -> SettingsUiEvent.ShowWithdrawalFailedSnackbar
        }
}