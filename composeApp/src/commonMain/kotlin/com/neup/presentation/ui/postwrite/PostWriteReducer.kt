package com.neup.presentation.ui.postwrite

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.postwrite.model.PostWriteMutation
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiState

internal fun reduce(state: PostWriteUiState, action: PostWriteUiAction): PostWriteUiState =
    when (action) {
        is PostWriteUiAction.SideEffectOnly -> state

        is PostWriteUiAction.CategorySelect -> state.copy(category = action.category)

        is PostWriteUiAction.GuideFormatSelect -> {
            val guideFormats = state.guideFormats.mapIndexed { index, format ->
                if (index == action.index) action.format else format
            }
            state.copy(guideFormats = guideFormats)
        }

        is PostWriteUiAction.HookToggle -> {
            val hooks = when {
                action.hook in state.hooks -> state.hooks - action.hook

                state.hooks.size < PostWriteUiState.HOOK_MAX_COUNT -> {
                    PostHook.entries.filter { hook -> hook in state.hooks || hook == action.hook }
                }

                else -> state.hooks
            }
            state.copy(hooks = hooks)
        }

        PostWriteUiAction.SubmitClick -> {
            when {
                state.isSubmittable -> state.copy(isRequesting = true)

                state.isRequesting -> state

                else -> state.copy(isSubmitAttempted = true)
            }
        }

        PostWriteUiAction.LeaveRequest -> state.copy(isLeaveDialogVisible = true)

        PostWriteUiAction.LeaveConfirm,
        PostWriteUiAction.LeaveDismiss -> state.copy(isLeaveDialogVisible = false)
    }

internal fun reduce(state: PostWriteUiState, mutation: PostWriteMutation): PostWriteUiState {
    val reduced = when (mutation) {
        PostWriteMutation.RequestFailed -> state

        is PostWriteMutation.PostLoaded -> {
            val input = mutation.input
            val guideFormats = state.guideFormats.mapIndexed { index, format ->
                input.guides.getOrNull(index)?.format ?: format
            }
            state.copy(
                loadState = LoadState.Loaded(input),
                form = mutation.form,
                category = input.category,
                guideFormats = guideFormats,
                hooks = input.hooks
            )
        }

        PostWriteMutation.PostNotFound -> state.copy(loadState = LoadState.NotFound)

        PostWriteMutation.PostLoadFailed -> state.copy(loadState = LoadState.Failed)

        is PostWriteMutation.FormEdited -> state.copy(form = mutation.form)

        is PostWriteMutation.LoginStateChanged -> state.copy(loginState = mutation.loginState)
    }

    return if (mutation is PostWriteMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}