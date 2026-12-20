package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.ui.model.PostStarterKind

data class PostWriteStarterUiModel(
    val kind: PostStarterKind,
    val isErrorVisible: Boolean = false
)