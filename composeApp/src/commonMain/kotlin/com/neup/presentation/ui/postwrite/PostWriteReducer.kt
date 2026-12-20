package com.neup.presentation.ui.postwrite

import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.postwrite.model.PostWriteMutation
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiState

internal fun reduce(state: PostWriteUiState, action: PostWriteUiAction): PostWriteUiState =
    when (action) {
        is PostWriteUiAction.SubjectNameChange -> {
            val subjectName = action.subjectName.take(PostWriteUiState.SUBJECT_NAME_MAX_LENGTH)
            state.copy(subjectName = subjectName, isSubjectNameErrorVisible = false)
        }

        is PostWriteUiAction.CategorySelect -> {
            state.copy(category = action.category, isCategoryErrorVisible = false)
        }

        is PostWriteUiAction.StarterKindSelect -> {
            val starters = state.starters.mapIndexed { index, starter ->
                if (index == action.index) starter.copy(kind = action.kind) else starter
            }
            state.copy(starters = starters)
        }

        is PostWriteUiAction.StarterTitleChange -> {
            val title = action.title.take(PostWriteUiState.STARTER_TITLE_MAX_LENGTH)
            val starters = state.starters.mapIndexed { index, starter ->
                if (index == action.index) {
                    starter.copy(title = title, isErrorVisible = false)
                } else {
                    starter
                }
            }
            state.copy(starters = starters)
        }

        is PostWriteUiAction.StarterUrlChange -> {
            val starters = state.starters.mapIndexed { index, starter ->
                if (index == action.index) {
                    starter.copy(url = action.url, isErrorVisible = false)
                } else {
                    starter
                }
            }
            state.copy(starters = starters)
        }

        is PostWriteUiAction.NextStepChange -> {
            val nextStep = action.nextStep.take(PostWriteUiState.NEXT_STEP_MAX_LENGTH)
            state.copy(nextStep = nextStep)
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

                else -> {
                    state.copy(
                        isSubjectNameErrorVisible = state.subjectName.isBlank(),
                        isCategoryErrorVisible = state.category == null,
                        isReasonErrorVisible = state.isReasonBlank,
                        starters = state.starters.map { starter ->
                            starter.copy(isErrorVisible = starter.isIncomplete)
                        }
                    )
                }
            }
        }

        PostWriteUiAction.LeaveRequest -> state.copy(isLeaveDialogVisible = true)

        PostWriteUiAction.LeaveConfirm,
        PostWriteUiAction.LeaveDismiss -> state.copy(isLeaveDialogVisible = false)
    }

internal fun reduce(state: PostWriteUiState, mutation: PostWriteMutation): PostWriteUiState {
    val reduced = when (mutation) {
        PostWriteMutation.RequestFailed -> state

        is PostWriteMutation.ReasonEdited -> {
            state.copy(isReasonBlank = mutation.isBlank, isReasonErrorVisible = false)
        }
    }

    return if (mutation is PostWriteMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}