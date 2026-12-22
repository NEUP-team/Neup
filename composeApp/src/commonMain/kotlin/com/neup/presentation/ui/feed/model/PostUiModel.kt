package com.neup.presentation.ui.feed.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

data class PostUiModel(
    val id: Long,
    val authorNickname: String,
    val subjectName: String,
    val category: PostCategory,
    val reason: String,
    val hooks: List<PostHook>,
    val thanksCount: Int
)

fun PostBoard.toUiModel(): PostUiModel = PostUiModel(
    id = id,
    authorNickname = author.nickname,
    subjectName = subjectName,
    category = PostCategory.from(category),
    reason = reason,
    hooks = hooks.map { PostHook.from(it) },
    thanksCount = thanksCount
)

fun CursorPageBoard<PostBoard>.toUiModel(): CursorPageUiModel<PostUiModel> = CursorPageUiModel(
    items = items.map { it.toUiModel() },
    nextCursor = nextCursor
)