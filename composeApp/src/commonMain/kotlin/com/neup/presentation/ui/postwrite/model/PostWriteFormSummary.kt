package com.neup.presentation.ui.postwrite.model

data class PostWriteFormSummary(
    val subjectName: String = "",
    val reason: String = "",
    val starters: List<PostWriteStarterSummary> = emptyList(),
    val nextStep: String = ""
) {
    internal val isSubjectNameBlank: Boolean
        get() = subjectName.isEmpty()

    internal val isReasonBlank: Boolean
        get() = reason.isEmpty()

    internal val isRequiredFilled: Boolean
        get() = !isSubjectNameBlank &&
            !isReasonBlank &&
            starters.none { starter -> starter.isIncomplete }
}

data class PostWriteStarterSummary(
    val title: String = "",
    val url: String = ""
) {
    internal val isTitleBlank: Boolean
        get() = title.isEmpty()

    internal val isUrlBlank: Boolean
        get() = url.isEmpty()

    internal val isComplete: Boolean
        get() = !isTitleBlank && !isUrlBlank

    internal val isIncomplete: Boolean
        get() = isTitleBlank != isUrlBlank
}