package com.neup.presentation.ui.login.consent.model

internal sealed interface ConsentMutation {

    sealed interface RequestFinished : ConsentMutation

    data object RequestFailed : RequestFinished

    data class TermsVersionChanged(val termsVersion: Int) : ConsentMutation
}