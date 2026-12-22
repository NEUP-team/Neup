package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.ui.model.PostGuideKind

data class PostWriteGuideUiModel(
    val kind: PostGuideKind,
    val isErrorVisible: Boolean = false
)