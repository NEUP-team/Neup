package com.neup.presentation.ui.mypage.model

data class MyPageData(
    val posts: List<MyPostUiModel>,
    val bookmarks: List<MyBookmarkUiModel>
)