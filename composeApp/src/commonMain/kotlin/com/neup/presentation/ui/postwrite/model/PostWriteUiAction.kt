package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook

sealed interface PostWriteUiAction {

    sealed interface StateOnly : PostWriteUiAction

    sealed interface SideEffectOnly : PostWriteUiAction

    data class CategorySelect(val category: PostCategory) : StateOnly

    data class GuideFormatSelect(val index: Int, val format: PostGuideFormat) : StateOnly

    data class HookToggle(val hook: PostHook) : StateOnly

    data object SubmitClick : PostWriteUiAction

    data object FeedClick : SideEffectOnly

    data object LeaveRequest : StateOnly

    data object LeaveConfirm : PostWriteUiAction

    data object LeaveDismiss : PostWriteUiAction
}