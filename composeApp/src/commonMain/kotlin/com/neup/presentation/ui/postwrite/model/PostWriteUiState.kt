package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.loadedValue

data class PostWriteUiState(
    val mode: PostWriteMode = PostWriteMode.WRITE,
    val loadState: LoadState<PostWriteInputUiModel> = LoadState.Loaded(PostWriteInputUiModel()),
    val loginState: LoginState = LoginState.Checking,
    val form: PostWriteFormSummary = PostWriteFormSummary(),
    val category: PostCategory? = null,
    val guideFormats: List<PostGuideFormat> = PostGuideFormat.entries
        .filter { format -> format != PostGuideFormat.UNKNOWN },
    val hooks: List<PostHook> = emptyList(),
    val isSubmitAttempted: Boolean = false,
    val isRequesting: Boolean = false,
    val isLeaveDialogVisible: Boolean = false
) {
    val authorNickname: String?
        get() = (loginState as? LoginState.LoggedIn)?.nickname

    val isSubjectNameErrorVisible: Boolean
        get() = isSubmitAttempted && form.isSubjectNameBlank

    val isCategoryErrorVisible: Boolean
        get() = isSubmitAttempted && category == null

    val isReasonErrorVisible: Boolean
        get() = isSubmitAttempted && form.isReasonBlank

    val guides: List<PostWriteGuideUiModel>
        get() = guideFormats.mapIndexed { index, format ->
            val isIncomplete = form.guides.getOrNull(index)?.isIncomplete ?: false
            PostWriteGuideUiModel(format = format, isErrorVisible = isSubmitAttempted && isIncomplete)
        }

    internal val isSubmittable: Boolean
        get() = form.isRequiredFilled && category != null && !isRequesting

    val isLeaveConfirmRequired: Boolean
        get() = hasChanges && !isRequesting

    private val hasChanges: Boolean
        get() {
            val savedInput = loadState.loadedValue ?: return false
            return input != savedInput
        }

    private val input: PostWriteInputUiModel
        get() = PostWriteInputUiModel(
            subjectName = form.subjectName,
            category = category,
            reason = form.reason,
            guides = form.guides
                .zip(guideFormats)
                .filterNot { (guide, _) -> guide.isTitleBlank && guide.isUrlBlank }
                .map { (guide, format) ->
                    PostWriteGuideInputUiModel(
                        format = format,
                        title = guide.title,
                        url = guide.url
                    )
                },
            nextStep = form.nextStep,
            hooks = hooks
        )

    companion object {
        const val SUBJECT_NAME_MAX_LENGTH = 30
        const val REASON_MAX_LENGTH = 200
        const val GUIDE_TITLE_MAX_LENGTH = 40
        const val NEXT_STEP_MAX_LENGTH = 60
        const val HOOK_MAX_COUNT = 3
    }
}