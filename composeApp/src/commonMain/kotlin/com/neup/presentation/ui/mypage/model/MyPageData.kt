package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

data class MyPageData(
    val stats: MyPageStatsUiModel,
    val thankedPosts: CursorPageUiModel<PostUiModel>,
    val posts: CursorPageUiModel<MyPostUiModel>
)