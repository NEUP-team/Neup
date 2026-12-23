package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.model.CursorPageUiModel

data class MyPageData(
    val stats: MyPageStatsUiModel,
    val posts: CursorPageUiModel<MyPostUiModel>,
    val bookmarks: CursorPageUiModel<MyBookmarkUiModel>
)