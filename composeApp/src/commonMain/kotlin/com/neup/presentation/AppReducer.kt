package com.neup.presentation

import com.neup.presentation.model.AppMutation
import com.neup.presentation.model.AppUiState

internal fun reduce(state: AppUiState, mutation: AppMutation): AppUiState =
    when (mutation) {
        is AppMutation.LoginStateChanged -> {
            state.copy(
                loginState = mutation.loginState,
                hasNewReaction = state.hasNewReaction && !mutation.loginState.isLoginRequired
            )
        }

        is AppMutation.LoginGuideChanged -> {
            state.copy(isLoginGuideDialogVisible = mutation.isVisible)
        }

        is AppMutation.RestrictionNoticeChanged -> state.copy(restrictionNotice = mutation.notice)

        is AppMutation.UnseenReactionCountLoaded -> state.copy(hasNewReaction = mutation.count > 0)

        AppMutation.ReactionsSeen -> state.copy(hasNewReaction = false)
    }