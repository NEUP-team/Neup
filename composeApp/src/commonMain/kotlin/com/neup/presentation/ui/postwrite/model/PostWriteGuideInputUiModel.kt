package com.neup.presentation.ui.postwrite.model

import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.model.PostGuideFormat

data class PostWriteGuideInputUiModel(
    val format: PostGuideFormat,
    val title: String,
    val url: String
)

fun PostGuideBoard.toPostWriteGuideInputUiModel(): PostWriteGuideInputUiModel =
    PostWriteGuideInputUiModel(
        format = PostGuideFormat.from(kind),
        title = title,
        url = url
    )