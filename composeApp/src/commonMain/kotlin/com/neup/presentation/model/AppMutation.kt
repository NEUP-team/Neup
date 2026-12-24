package com.neup.presentation.model

internal sealed interface AppMutation {

    data class LoginStateChanged(val loginState: LoginState) : AppMutation

    data class UnseenReactionCountLoaded(val count: Int) : AppMutation

    data object ReactionsSeen : AppMutation
}