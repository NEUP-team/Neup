package com.neup.presentation.ui.postwrite.model

data class PostWriteFormSummary(
    val isSubjectNameBlank: Boolean = true,
    val isReasonBlank: Boolean = true,
    val starters: List<PostWriteStarterSummary> = emptyList(),
    val isNextStepBlank: Boolean = true
) {
    internal val isRequiredFilled: Boolean
        get() = !isSubjectNameBlank &&
            !isReasonBlank &&
            starters.none { starter -> starter.isIncomplete }

    internal val hasText: Boolean
        get() = !isSubjectNameBlank ||
            !isReasonBlank ||
            starters.any { starter -> !starter.isTitleBlank || !starter.isUrlBlank } ||
            !isNextStepBlank
}

data class PostWriteStarterSummary(
    val isTitleBlank: Boolean = true,
    val isUrlBlank: Boolean = true
) {
    internal val isComplete: Boolean
        get() = !isTitleBlank && !isUrlBlank

    internal val isIncomplete: Boolean
        get() = isTitleBlank != isUrlBlank
}