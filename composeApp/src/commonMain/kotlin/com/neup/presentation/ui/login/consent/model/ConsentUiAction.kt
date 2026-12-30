package com.neup.presentation.ui.login.consent.model

sealed interface ConsentUiAction {

    sealed interface StateOnly : ConsentUiAction

    sealed interface SideEffectOnly : ConsentUiAction

    data class Over14Toggle(val isChecked: Boolean) : StateOnly

    data class TermsToggle(val isChecked: Boolean) : StateOnly

    data object TermsClick : SideEffectOnly

    data class AnalyticsToggle(val isChecked: Boolean) : StateOnly

    data object SubmitClick : ConsentUiAction

    data object PrivacyPolicyClick : SideEffectOnly

    data object DeclineClick : ConsentUiAction
}