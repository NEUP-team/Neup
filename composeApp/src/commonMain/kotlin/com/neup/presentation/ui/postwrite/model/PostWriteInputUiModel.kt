package com.neup.presentation.ui.postwrite.model

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

data class PostWriteInputUiModel(
    val subjectName: String = "",
    val category: PostCategory? = null,
    val reason: String = "",
    val guides: List<PostWriteGuideInputUiModel> = emptyList(),
    val nextStep: String = "",
    val hooks: List<PostHook> = emptyList()
)

fun PostDetailBoard.toPostWriteInputUiModel(): PostWriteInputUiModel = PostWriteInputUiModel(
    subjectName = subjectName,
    category = PostCategory.from(category),
    reason = reason,
    guides = guides.sortedBy { it.order }.map { it.toPostWriteGuideInputUiModel() },
    nextStep = nextStep ?: "",
    hooks = hooks.map { PostHook.from(it) }
)