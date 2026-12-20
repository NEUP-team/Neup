package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.ui.model.PostStarterKind

data class PostWriteStarterUiModel(
    val kind: PostStarterKind,
    val title: String = "",
    val url: String = ""
)