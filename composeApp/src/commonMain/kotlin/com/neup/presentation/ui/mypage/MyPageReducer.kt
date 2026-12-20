package com.neup.presentation.ui.mypage

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiState

internal fun reduce(state: MyPageUiState, mutation: MyPageMutation): MyPageUiState =
    when (mutation) {
        is MyPageMutation.MyPostsLoaded -> state.copy(loadState = LoadState.Loaded(mutation.posts))

        MyPageMutation.MyPostsLoadFailed -> state.copy(loadState = LoadState.Failed)
    }