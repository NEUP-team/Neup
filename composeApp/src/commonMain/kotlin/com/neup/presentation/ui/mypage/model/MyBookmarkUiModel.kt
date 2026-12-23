package com.neup.presentation.ui.mypage.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.PostCategory

data class MyBookmarkUiModel(
    val id: Long,
    val subjectName: String,
    val category: PostCategory,
    val authorNickname: String,
    val isBookmarked: Boolean
)

fun PostBoard.toMyBookmarkUiModel(): MyBookmarkUiModel = MyBookmarkUiModel(
    id = id,
    subjectName = subjectName,
    category = PostCategory.from(category),
    authorNickname = author.nickname,
    isBookmarked = true
)

fun CursorPageBoard<PostBoard>.toMyBookmarksUiModel(): CursorPageUiModel<MyBookmarkUiModel> =
    CursorPageUiModel(
        items = items.map { it.toMyBookmarkUiModel() },
        nextCursor = nextCursor
    )