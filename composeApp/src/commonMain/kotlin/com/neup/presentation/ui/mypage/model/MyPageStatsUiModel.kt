package com.neup.presentation.ui.mypage.model

import com.neup.domain.feature.post.model.PostStatsBoard

data class MyPageStatsUiModel(
    val postCount: Int,
    val thanksCount: Int,
    val thankedPostCount: Int?,
    val bookmarkCount: Int
)

fun PostStatsBoard.toUiModel(): MyPageStatsUiModel = MyPageStatsUiModel(
    postCount = postCount,
    thanksCount = thanksCount,
    thankedPostCount = thankedPostCount,
    bookmarkCount = bookmarkCount
)