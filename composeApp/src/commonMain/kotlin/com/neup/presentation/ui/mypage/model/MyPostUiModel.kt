package com.neup.presentation.ui.mypage.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.PostCategory

data class MyPostUiModel(
    val id: Long,
    val subjectName: String,
    val category: PostCategory,
    val thanksCount: Int,
    val isHidden: Boolean
)

fun PostBoard.toMyPostUiModel(): MyPostUiModel = MyPostUiModel(
    id = id,
    subjectName = subjectName,
    category = PostCategory.from(category),
    thanksCount = thanksCount,
    isHidden = isHidden
)

fun CursorPageBoard<PostBoard>.toMyPostsUiModel(): CursorPageUiModel<MyPostUiModel> =
    CursorPageUiModel(
        items = items.map { it.toMyPostUiModel() },
        nextCursor = nextCursor
    )