package com.neup.presentation.ui.postwrite

import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.postwrite.model.PostWriteMutation
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiState

internal fun reduce(state: PostWriteUiState, action: PostWriteUiAction): PostWriteUiState =
    when (action) {
        is PostWriteUiAction.CategorySelect -> state.copy(category = action.category)

        is PostWriteUiAction.StarterKindSelect -> {
            val starterKinds = state.starterKinds.mapIndexed { index, kind ->
                if (index == action.index) action.kind else kind
            }
            state.copy(starterKinds = starterKinds)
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

        is PostWriteMutation.FormEdited -> state.copy(form = mutation.form)
    }

    return if (mutation is PostWriteMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}