package com.neup.presentation.ui.mypage.model

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

private const val PREVIEW_COUNT = 3

data class MyPageUiState(
    val loginState: LoginState = LoginState.Checking,
    val loadState: LoadState<MyPageData> = LoadState.Loading
) {
    val thankedPosts: List<PostUiModel>
        get() = loadState.loadedValue?.thankedPosts?.items ?: emptyList()

    val posts: List<MyPostUiModel>
        get() = loadState.loadedValue?.posts?.items?.take(PREVIEW_COUNT) ?: emptyList()
}