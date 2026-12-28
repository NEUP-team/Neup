package com.neup.presentation.ui.feed.model

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

data class FeedUiState(
    val loginState: LoginState = LoginState.Checking,
    val loadState: LoadState<PostPageUiModel> = LoadState.Loading,
    val selectedCategory: PostCategory? = null,
    val selectedHook: PostHook? = null,
    val isRequesting: Boolean = false,
    val isListLoading: Boolean = false,
    val pageMoveCount: Int = 0,
    val isPageInputDialogVisible: Boolean = false
) {
    internal val isPageRequestEnabled: Boolean
        get() = loadState is LoadState.Loaded && !isListLoading

    internal val isReactionRequestable: Boolean
        get() = !isRequesting && loginState != LoginState.LoggedOut

    val loggedInUserId: Long?
        get() = (loginState as? LoginState.LoggedIn)?.userId

    companion object {
        const val PAGE_INPUT_MAX_LENGTH = 5
    }
}