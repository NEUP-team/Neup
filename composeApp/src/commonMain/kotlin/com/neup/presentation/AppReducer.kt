package com.neup.presentation

import com.neup.presentation.model.AppMutation
import com.neup.presentation.model.AppUiState
import com.neup.presentation.model.LoginState

internal fun reduce(state: AppUiState, mutation: AppMutation): AppUiState =
    when (mutation) {
        is AppMutation.LoginStateChanged -> {
            val isLoggedOut = mutation.loginState == LoginState.LoggedOut
            state.copy(
                loginState = mutation.loginState,
                hasNewReaction = state.hasNewReaction && !isLoggedOut
            )
        }

        is AppMutation.LoginGuideChanged -> {
            state.copy(isLoginGuideDialogVisible = mutation.isVisible)
        }

        is AppMutation.UnseenReactionCountLoaded -> state.copy(hasNewReaction = mutation.count > 0)

        AppMutation.ReactionsSeen -> state.copy(hasNewReaction = false)
    }