package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.PostStarterKind
import com.neup.presentation.ui.model.loadedValue

data class PostWriteUiState(
    val mode: PostWriteMode = PostWriteMode.WRITE,
    val loadState: LoadState<PostWriteDraftUiModel> = LoadState.Loaded(PostWriteDraftUiModel()),
    val form: PostWriteFormSummary = PostWriteFormSummary(),
    val category: PostCategory? = null,
    val starterKinds: List<PostStarterKind> = PostStarterKind.entries
        .filter { kind -> kind != PostStarterKind.UNKNOWN },
    val hooks: List<PostHook> = emptyList(),
    val isSubmitAttempted: Boolean = false,
    val isRequesting: Boolean = false,
    val isLeaveDialogVisible: Boolean = false
) {
    val isSubjectNameErrorVisible: Boolean
        get() = isSubmitAttempted && form.isSubjectNameBlank

    val isCategoryErrorVisible: Boolean
        get() = isSubmitAttempted && category == null

    val isReasonErrorVisible: Boolean
        get() = isSubmitAttempted && form.isReasonBlank

    val starters: List<PostWriteStarterUiModel>
        get() = starterKinds.mapIndexed { index, kind ->
            val isIncomplete = form.starters.getOrNull(index)?.isIncomplete ?: false
            PostWriteStarterUiModel(kind = kind, isErrorVisible = isSubmitAttempted && isIncomplete)
        }

    internal val isSubmittable: Boolean
        get() = form.isRequiredFilled && category != null && !isRequesting

    val isLeaveConfirmRequired: Boolean
        get() = hasChanges && !isRequesting

    private val hasChanges: Boolean
        get() {
            val savedDraft = loadState.loadedValue ?: return false
            return draft != savedDraft
        }

    private val draft: PostWriteDraftUiModel
        get() = PostWriteDraftUiModel(
            subjectName = form.subjectName,
            category = category,
            reason = form.reason,
            starters = form.starters
                .zip(starterKinds)
                .filterNot { (starter, _) -> starter.isTitleBlank && starter.isUrlBlank }
                .map { (starter, kind) ->
                    PostWriteStarterDraftUiModel(
                        kind = kind,
                        title = starter.title,
                        url = starter.url
                    )
                },
            nextStep = form.nextStep,
            hooks = hooks
        )

    companion object {
        const val SUBJECT_NAME_MAX_LENGTH = 30
        const val REASON_MAX_LENGTH = 200
        const val STARTER_TITLE_MAX_LENGTH = 40
        const val NEXT_STEP_MAX_LENGTH = 60
        const val HOOK_MAX_COUNT = 3
    }
}