package com.neup.presentation.ui.mypage.model

data class MyPageData(
    val stats: MyPageStatsUiModel,
    val posts: List<MyPostUiModel>,
    val bookmarks: List<MyBookmarkUiModel>
)