package com.neup.presentation.ui.postwrite.model

import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.model.PostGuideKind

data class PostWriteGuideDraftUiModel(
    val kind: PostGuideKind,
    val title: String,
    val url: String
)

fun PostGuideBoard.toPostWriteGuideDraftUiModel(): PostWriteGuideDraftUiModel =
    PostWriteGuideDraftUiModel(
        kind = PostGuideKind.from(kind),
        title = title,
        url = url
    )