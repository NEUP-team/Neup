package com.neup.presentation.ui.mypage.model

data class MyPagePage(
    val posts: List<MyPostUiModel>,
    val bookmarks: List<MyBookmarkUiModel>
)