package com.neup.presentation.ui.postwrite

import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiState

internal fun reduce(state: PostWriteUiState, action: PostWriteUiAction): PostWriteUiState =
    when (action) {
        is PostWriteUiAction.SubjectNameChange -> {
            val subjectName = action.subjectName.take(PostWriteUiState.SUBJECT_NAME_MAX_LENGTH)
            state.copy(subjectName = subjectName)
        }

        is PostWriteUiAction.CategorySelect -> state.copy(category = action.category)

        is PostWriteUiAction.StarterKindSelect -> {
            val starters = state.starters.mapIndexed { index, starter ->
                if (index == action.index) starter.copy(kind = action.kind) else starter
            }
            state.copy(starters = starters)
        }

        is PostWriteUiAction.StarterTitleChange -> {
            val title = action.title.take(PostWriteUiState.STARTER_TITLE_MAX_LENGTH)
            val starters = state.starters.mapIndexed { index, starter ->
                if (index == action.index) starter.copy(title = title) else starter
            }
            state.copy(starters = starters)
        }

        is PostWriteUiAction.StarterUrlChange -> {
            val starters = state.starters.mapIndexed { index, starter ->
                if (index == action.index) starter.copy(url = action.url) else starter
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
    }