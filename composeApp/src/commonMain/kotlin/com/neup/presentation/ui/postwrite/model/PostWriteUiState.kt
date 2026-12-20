package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.PostStarterKind

data class PostWriteUiState(
    val subjectName: String = "",
    val isSubjectNameErrorVisible: Boolean = false,
    val category: PostCategory? = null,
    val isCategoryErrorVisible: Boolean = false,
    val isReasonBlank: Boolean = true,
    val isReasonErrorVisible: Boolean = false,
    val starters: List<PostWriteStarterUiModel> = PostStarterKind.entries
        .filter { kind -> kind != PostStarterKind.UNKNOWN }
        .map { kind -> PostWriteStarterUiModel(kind = kind) },
    val nextStep: String = "",
    val hooks: List<PostHook> = emptyList(),
    val isRequesting: Boolean = false,
    val isLeaveDialogVisible: Boolean = false
) {
    private val isFormValid: Boolean
        get() = subjectName.isNotBlank() &&
            category != null &&
            !isReasonBlank &&
            starters.none { starter -> starter.isIncomplete }

    internal val isSubmittable: Boolean
        get() = isFormValid && !isRequesting

    val hasInput: Boolean
        get() = subjectName.isNotBlank() ||
            category != null ||
            !isReasonBlank ||
            starters.any { starter -> starter.title.isNotBlank() || starter.url.isNotBlank() } ||
            nextStep.isNotBlank() ||
            hooks.isNotEmpty()

    companion object {
        const val SUBJECT_NAME_MAX_LENGTH = 30
        const val REASON_MAX_LENGTH = 200
        const val STARTER_TITLE_MAX_LENGTH = 40
        const val NEXT_STEP_MAX_LENGTH = 60
        const val HOOK_MAX_COUNT = 3
    }
}