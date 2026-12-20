package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue

data class MyPageUiState(
    val loadState: LoadState<List<MyPostUiModel>> = LoadState.Loading
) {
    val thanksCount: Int
        get() = loadState.loadedValue?.sumOf { post -> post.thanksCount } ?: 0
}