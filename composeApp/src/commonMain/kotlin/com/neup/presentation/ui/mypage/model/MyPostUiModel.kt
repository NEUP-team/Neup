package com.neup.presentation.ui.mypage.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.presentation.ui.model.CursorPageUiModel

data class MyPostUiModel(
    val id: Long,
    val subjectName: String,
    val thanksCount: Int,
    val isHidden: Boolean
)

fun PostBoard.toMyPostUiModel(): MyPostUiModel = MyPostUiModel(
    id = id,
    subjectName = subjectName,
    thanksCount = thanksCount,
    isHidden = isHidden
)

fun CursorPageBoard<PostBoard>.toMyPostsUiModel(): CursorPageUiModel<MyPostUiModel> =
    CursorPageUiModel(
        items = items.map { it.toMyPostUiModel() },
        nextCursor = nextCursor
    )