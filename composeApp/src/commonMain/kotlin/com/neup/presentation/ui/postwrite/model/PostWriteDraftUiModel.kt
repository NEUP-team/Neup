package com.neup.presentation.ui.postwrite.model

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

data class PostWriteDraftUiModel(
    val subjectName: String = "",
    val category: PostCategory? = null,
    val reason: String = "",
    val starters: List<PostWriteStarterDraftUiModel> = emptyList(),
    val nextStep: String = "",
    val hooks: List<PostHook> = emptyList()
)

fun PostDetailBoard.toPostWriteDraftUiModel(): PostWriteDraftUiModel = PostWriteDraftUiModel(
    subjectName = subjectName,
    category = PostCategory.from(category),
    reason = reason,
    starters = starters.sortedBy { it.order }.map { it.toPostWriteStarterDraftUiModel() },
    nextStep = nextStep ?: "",
    hooks = hooks.map { PostHook.from(it) }
)