package com.neup.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.auth.usecase.RestoreLoginUseCase
import com.neup.domain.feature.post.usecase.GetUnseenReactionCountUseCase
import com.neup.domain.feature.user.usecase.GetLoginUserUseCase
import com.neup.domain.feature.user.usecase.GetMySanctionUseCase
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.analytics.updateAnalyticsUser
import com.neup.presentation.link.Contact
import com.neup.presentation.link.TextCopier
import com.neup.presentation.model.AppMutation
import com.neup.presentation.model.AppUiAction
import com.neup.presentation.model.AppUiEvent
import com.neup.presentation.model.AppUiState
import com.neup.presentation.model.LoginState
import com.neup.presentation.model.LogoutReason
import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.model.RestrictionType
import com.neup.presentation.model.toLoginState
import com.neup.presentation.model.toRestrictionNotice
import com.neup.presentation.ui.model.ViolatedRule
import com.neup.presentation.ui.reaction.ReactionChangeBus
import com.neup.presentation.ui.reaction.model.ReactionChange
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectIndexed
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

class AppViewModel(
    private val restoreLoginUseCase: RestoreLoginUseCase,
    private val getUnseenReactionCountUseCase: GetUnseenReactionCountUseCase,
    private val getLoginUserUseCase: GetLoginUserUseCase,
    private val getMySanctionUseCase: GetMySanctionUseCase,
    private val loginSession: LoginSession,
    private val loginGuide: LoginGuide,
    private val restrictionGuide: RestrictionGuide,
    private val textCopier: TextCopier,
    private val reactionChangeBus: ReactionChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<AppUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<AppUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observeLoginState()
        observeLoggedIn()
        observeLogout()
        observeConsentRequest()
        observeLoginGuide()
        observeRestrictionNotice()
        observeWriteSuspensionRequest()
        observeReactionChange()
        observeAnalyticsUser()
        restoreLogin()
    }

    fun onAction(action: AppUiAction) {
        when (action) {
            AppUiAction.LoginGuideRequest -> loginGuide.show()

            AppUiAction.LoginGuideConfirm -> {
                loginGuide.hide()
                sendEvent(AppUiEvent.NavigateToLogin)
            }

            AppUiAction.LoginGuideDismiss -> loginGuide.hide()

            AppUiAction.ContactCopyClick -> copyContact()

            AppUiAction.RestrictionNoticeDismiss -> restrictionGuide.hide()
        }
    }

    private fun sendEvent(event: AppUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeLoginState() {
        viewModelScope.launch {
            loginSession.loginState.collect { loginState ->
                _uiState.update { reduce(it, AppMutation.LoginStateChanged(loginState)) }
            }
        }
    }

    private fun observeLoggedIn() {
        viewModelScope.launch {
            loginSession.isLoggedIn.collect { isLoggedIn ->
                if (isLoggedIn) fetchUnseenReactionCount()
            }
        }
    }

    private fun observeLogout() {
        viewModelScope.launch {
            loginSession.logouts.collect { reason ->
                sendEvent(AppUiEvent.NavigateToFeed)
                when (reason) {
                    LogoutReason.LOGOUT -> sendEvent(AppUiEvent.ShowLoggedOutSnackbar)
                    LogoutReason.SIGNUP_DECLINE -> Unit
                    LogoutReason.CONSENT_DECLINE -> sendEvent(AppUiEvent.ShowConsentDeclinedSnackbar)
                    LogoutReason.WITHDRAWAL -> sendEvent(AppUiEvent.ShowWithdrawnSnackbar)
                }
            }
        }
    }

    private fun observeConsentRequest() {
        viewModelScope.launch {
            loginSession.consentRequests.collect { refreshConsent() }
        }
    }

    private fun observeLoginGuide() {
        viewModelScope.launch {
            loginGuide.isVisible.collect { isVisible ->
                _uiState.update { reduce(it, AppMutation.LoginGuideChanged(isVisible)) }
            }
        }
    }

    private fun observeRestrictionNotice() {
        viewModelScope.launch {
            restrictionGuide.notice.collect { notice ->
                _uiState.update { reduce(it, AppMutation.RestrictionNoticeChanged(notice)) }
            }
        }
    }

    private fun observeWriteSuspensionRequest() {
        viewModelScope.launch {
            restrictionGuide.writeSuspensionRequests.collect { violatedRule ->
                fetchWriteSuspension(violatedRule)
            }
        }
    }

    private fun observeReactionChange() {
        viewModelScope.launch {
            reactionChangeBus.changes.collect { change ->
                when (change) {
                    ReactionChange.ReactionsSeen -> {
                        _uiState.update { reduce(it, AppMutation.ReactionsSeen) }
                    }
                }
            }
        }
    }

    private fun observeAnalyticsUser() {
        viewModelScope.launch {
            loginSession.loginState
                .filter { loginState -> loginState != LoginState.Checking }
                .collectIndexed { index, loginState ->
                    val isLoggedIn = loginState is LoginState.LoggedIn
                    updateAnalyticsUser(loginState)
                    if (index == 0) trackEvent(AnalyticsEvent.AppOpen(isLoggedIn))
                }
        }
    }

    private fun fetchUnseenReactionCount() {
        viewModelScope.launch {
            getUnseenReactionCountUseCase()
                .onSuccess { count ->
                    val mutation = AppMutation.UnseenReactionCountLoaded(count)
                    _uiState.update { reduce(it, mutation) }
                }
        }
    }

    private suspend fun refreshConsent() {
        val loggedInState = loginSession.loginState.value as? LoginState.LoggedIn ?: return

        getLoginUserUseCase()
            .onSuccess { loginUser ->
                val loginState = loginUser.toLoginState()
                if (loginState !is LoginState.ConsentRequired) return
                if (loginSession.loginState.value != loggedInState) return

                loginSession.update(loginState)
                sendEvent(AppUiEvent.NavigateToConsent)
            }
    }

    private suspend fun fetchWriteSuspension(violatedRule: ViolatedRule) {
        getMySanctionUseCase()
            .onSuccess { sanction ->
                val notice = sanction.toRestrictionNotice(
                    now = Clock.System.now(),
                    endedRule = violatedRule
                )
                showWriteSuspension(notice)
            }
            .onFailure {
                val notice = RestrictionNotice(RestrictionType.WRITE_SUSPENDED, violatedRule)
                showWriteSuspension(notice)
            }
    }

    private fun showWriteSuspension(notice: RestrictionNotice) {
        if (loginSession.loginState.value.isLoginRequired) return

        restrictionGuide.show(notice)
    }

    private fun copyContact() {
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            val event = if (textCopier.copy(Contact.EMAIL)) {
                AppUiEvent.ShowContactCopiedSnackbar
            } else {
                AppUiEvent.ShowContactCopyFailedSnackbar
            }
            sendEvent(event)
        }
    }

    private fun restoreLogin() {
        viewModelScope.launch {
            restoreLoginUseCase()
                .onSuccess { loginUser ->
                    val loginState = loginUser?.toLoginState() ?: LoginState.LoggedOut
                    loginSession.finishChecking(loginState)
                    if (loginState is LoginState.ConsentRequired) {
                        sendEvent(AppUiEvent.NavigateToConsent)
                    }
                }
                .onFailure {
                    loginSession.finishChecking(LoginState.LoggedOut)
                }
        }
    }
}