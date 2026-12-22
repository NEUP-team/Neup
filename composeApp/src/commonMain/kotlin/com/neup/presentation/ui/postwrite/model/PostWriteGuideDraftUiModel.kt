package com.neup.presentation.ui.postwrite.model

import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.model.PostGuideFormat

data class PostWriteGuideDraftUiModel(
    val format: PostGuideFormat,
    val title: String,
    val url: String
)

fun PostGuideBoard.toPostWriteGuideDraftUiModel(): PostWriteGuideDraftUiModel =
    PostWriteGuideDraftUiModel(
        format = PostGuideFormat.from(kind),
        title = title,
        url = url
    )