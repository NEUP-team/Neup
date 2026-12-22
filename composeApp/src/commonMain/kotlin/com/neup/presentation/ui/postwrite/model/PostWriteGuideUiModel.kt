package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.ui.model.PostGuideFormat

data class PostWriteGuideUiModel(
    val format: PostGuideFormat,
    val isErrorVisible: Boolean = false
)