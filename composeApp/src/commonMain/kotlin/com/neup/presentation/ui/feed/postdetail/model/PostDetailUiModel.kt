package com.neup.presentation.ui.feed.postdetail.model

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostStarterBoard
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.PostStarterKind

data class PostDetailUiModel(
    val id: Long,
    val authorNickname: String,
    val subjectName: String,
    val category: PostCategory,
    val reason: String,
    val hooks: List<PostHook>,
    val starters: List<PostStarterUiModel>,
    val nextStep: String?,
    val thanksCount: Int,
    val isThanked: Boolean,
    val isMine: Boolean
)

data class PostStarterUiModel(
    val order: Int,
    val kind: PostStarterKind,
    val title: String,
    val url: String
)

fun PostDetailBoard.toUiModel(): PostDetailUiModel = PostDetailUiModel(
    id = id,
    authorNickname = author.nickname,
    subjectName = subjectName,
    category = PostCategory.from(category),
    reason = reason,
    hooks = hooks.map { PostHook.from(it) },
    starters = starters.map { it.toUiModel() },
    nextStep = nextStep,
    thanksCount = thanksCount,
    isThanked = isThanked,
    isMine = isMine
)

fun PostStarterBoard.toUiModel(): PostStarterUiModel = PostStarterUiModel(
    order = order,
    kind = PostStarterKind.from(kind),
    title = title,
    url = url
)