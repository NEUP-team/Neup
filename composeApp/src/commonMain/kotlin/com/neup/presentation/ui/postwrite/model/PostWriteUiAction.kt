package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.PostStarterKind

sealed interface PostWriteUiAction {

    sealed interface StateOnly : PostWriteUiAction

    data class SubjectNameChange(val subjectName: String) : StateOnly

    data class CategorySelect(val category: PostCategory) : StateOnly

    data class StarterKindSelect(val index: Int, val kind: PostStarterKind) : StateOnly

    data class StarterTitleChange(val index: Int, val title: String) : StateOnly

    data class StarterUrlChange(val index: Int, val url: String) : StateOnly

    data class NextStepChange(val nextStep: String) : StateOnly

    data class HookToggle(val hook: PostHook) : StateOnly

    data object SubmitClick : PostWriteUiAction

    data object LeaveRequest : StateOnly

    data object LeaveConfirm : PostWriteUiAction

    data object LeaveDismiss : PostWriteUiAction
}