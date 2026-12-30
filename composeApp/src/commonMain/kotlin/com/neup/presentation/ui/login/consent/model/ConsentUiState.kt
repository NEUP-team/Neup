package com.neup.presentation.ui.login.consent.model

data class ConsentUiState(
    val termsVersion: Int? = null,
    val isOver14Checked: Boolean = false,
    val isTermsChecked: Boolean = false,
    val isAnalyticsChecked: Boolean = false,
    val isRequesting: Boolean = false
) {
    val isSubmitEnabled: Boolean
        get() = termsVersion != null && isOver14Checked && isTermsChecked && !isRequesting
}