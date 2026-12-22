package com.neup.presentation.ui.postwrite.model

import com.neup.domain.feature.post.model.PostStarterBoard
import com.neup.presentation.ui.model.PostStarterKind

data class PostWriteStarterDraftUiModel(
    val kind: PostStarterKind,
    val title: String,
    val url: String
)

fun PostStarterBoard.toPostWriteStarterDraftUiModel(): PostWriteStarterDraftUiModel =
    PostWriteStarterDraftUiModel(
        kind = PostStarterKind.from(kind),
        title = title,
        url = url
    )