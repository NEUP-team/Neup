package com.neup.presentation.ui.login.consent

import com.neup.presentation.ui.login.consent.model.ConsentMutation
import com.neup.presentation.ui.login.consent.model.ConsentUiAction
import com.neup.presentation.ui.login.consent.model.ConsentUiState

internal fun reduce(state: ConsentUiState, action: ConsentUiAction): ConsentUiState =
    when (action) {
        is ConsentUiAction.SideEffectOnly -> state

        is ConsentUiAction.Over14Toggle -> state.copy(isOver14Checked = action.isChecked)

        is ConsentUiAction.TermsToggle -> state.copy(isTermsChecked = action.isChecked)

        is ConsentUiAction.AnalyticsToggle -> state.copy(isAnalyticsChecked = action.isChecked)

        ConsentUiAction.SubmitClick -> {
            if (state.isSubmitEnabled) state.copy(isRequesting = true) else state
        }

        ConsentUiAction.DeclineClick -> state.copy(isRequesting = true)
    }

internal fun reduce(state: ConsentUiState, mutation: ConsentMutation): ConsentUiState {
    val reduced = when (mutation) {
        ConsentMutation.RequestFailed -> state

        is ConsentMutation.TermsVersionChanged -> {
            val isSameVersion = state.termsVersion == mutation.termsVersion
            state.copy(
                termsVersion = mutation.termsVersion,
                isTermsChecked = state.isTermsChecked && isSameVersion
            )
        }
    }

    return if (mutation is ConsentMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}