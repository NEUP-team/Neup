package com.neup.presentation.ui.postwrite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.navigation.LeaveConfirmEffect
import com.neup.presentation.navigation.LocalLeaveConfirmation
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupFilterChip
import com.neup.presentation.ui.component.NeupFilterChipType
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.dialog.NeupConfirmDialog
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.PostStarterKind
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.postwrite.component.PostWriteFieldError
import com.neup.presentation.ui.postwrite.component.PostWriteFieldLabel
import com.neup.presentation.ui.postwrite.component.PostWritePreviewCard
import com.neup.presentation.ui.postwrite.component.PostWriteStarterRow
import com.neup.presentation.ui.postwrite.component.PostWriteTextField
import com.neup.presentation.ui.postwrite.model.PostWriteStarterUiModel
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiEvent
import com.neup.presentation.ui.postwrite.model.PostWriteUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_write_category_error
import com.neup.resources.post_write_category_label
import com.neup.resources.post_write_hook_count
import com.neup.resources.post_write_hooks_label
import com.neup.resources.post_write_leave_confirm
import com.neup.resources.post_write_leave_dismiss
import com.neup.resources.post_write_leave_message
import com.neup.resources.post_write_leave_title
import com.neup.resources.post_write_next_step_label
import com.neup.resources.post_write_next_step_placeholder
import com.neup.resources.post_write_preview_note
import com.neup.resources.post_write_preview_title
import com.neup.resources.post_write_reason_count
import com.neup.resources.post_write_reason_error
import com.neup.resources.post_write_reason_label
import com.neup.resources.post_write_reason_placeholder
import com.neup.resources.post_write_starter_title_placeholder_first
import com.neup.resources.post_write_starter_title_placeholder_last
import com.neup.resources.post_write_starter_title_placeholder_second
import com.neup.resources.post_write_starters_label
import com.neup.resources.post_write_subject_name_error
import com.neup.resources.post_write_subject_name_label
import com.neup.resources.post_write_subject_name_placeholder
import com.neup.resources.post_write_submit
import com.neup.resources.post_write_submit_failed
import com.neup.resources.post_write_subtitle
import com.neup.resources.post_write_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object PostWriteScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
    val webColumnSpacing = 40.dp
    val sectionSpacing = 24.dp
    val fieldGroupSpacing = 8.dp
    val fieldSpacing = 8.dp
    val chipSpacing = 8.dp
    val starterSpacing = 4.dp
    val nextStepBottomSpacing = 25.dp
    val previewWidth = 320.dp
    val previewSpacing = 10.dp
}

@Composable
fun PostWriteScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PostWriteViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current
    val leaveConfirmation = LocalLeaveConfirmation.current

    LeaveConfirmEffect(
        isRequired = uiState.hasInput,
        onLeaveRequest = { viewModel.onAction(PostWriteUiAction.LeaveRequest) }
    )

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is PostWriteUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                PostWriteUiEvent.ShowSubmitFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_write_submit_failed))
                }

                PostWriteUiEvent.ProceedLeave -> leaveConfirmation.proceed()

                PostWriteUiEvent.CancelLeave -> leaveConfirmation.cancel()
            }
        }
    }

    PostWriteContent(
        uiState = uiState,
        reasonFieldState = viewModel.reasonFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun PostWriteContent(
    uiState: PostWriteUiState,
    reasonFieldState: TextFieldState,
    onAction: (PostWriteUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE

    val titleText = stringResource(Res.string.post_write_title)
    val subtitleText = stringResource(Res.string.post_write_subtitle)
    val submitText = stringResource(Res.string.post_write_submit)

    val scrollState = rememberScrollState()

    val contentPadding = if (isPhone) {
        PaddingValues(
            start = PostWriteScreenDimens.phoneHorizontalPadding,
            top = PostWriteScreenDimens.phoneTopPadding,
            end = PostWriteScreenDimens.phoneHorizontalPadding,
            bottom = PostWriteScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = PostWriteScreenDimens.webHorizontalPadding,
            top = PostWriteScreenDimens.webTopPadding,
            end = PostWriteScreenDimens.webHorizontalPadding,
            bottom = PostWriteScreenDimens.webBottomPadding
        )
    }
    val bodyModifier = modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(contentPadding)
    val sectionArrangement = Arrangement.spacedBy(PostWriteScreenDimens.sectionSpacing)
    val reason = reasonFieldState.text.toString()

    if (isPhone) {
        Column(
            modifier = bodyModifier,
            verticalArrangement = sectionArrangement
        ) {
            NeupPageHeader(
                title = titleText,
                subtitle = subtitleText
            )

            PostWriteFormSection(
                subjectName = uiState.subjectName,
                onSubjectNameChange = { onAction(PostWriteUiAction.SubjectNameChange(it)) },
                category = uiState.category,
                onCategorySelect = { onAction(PostWriteUiAction.CategorySelect(it)) },
                nextStep = uiState.nextStep,
                onNextStepChange = { onAction(PostWriteUiAction.NextStepChange(it)) },
                hooks = uiState.hooks,
                onHookToggle = { onAction(PostWriteUiAction.HookToggle(it)) },
                reasonFieldState = reasonFieldState,
                isSubjectNameErrorVisible = uiState.isSubjectNameErrorVisible,
                isCategoryErrorVisible = uiState.isCategoryErrorVisible,
                isReasonErrorVisible = uiState.isReasonErrorVisible,
                starters = uiState.starters,
                onStarterKindSelect = { index, kind ->
                    onAction(PostWriteUiAction.StarterKindSelect(index, kind))
                },
                onStarterTitleChange = { index, title ->
                    onAction(PostWriteUiAction.StarterTitleChange(index, title))
                },
                onStarterUrlChange = { index, url ->
                    onAction(PostWriteUiAction.StarterUrlChange(index, url))
                }
            )

            PostWritePreviewSection(
                subjectName = uiState.subjectName,
                category = uiState.category,
                reason = reason,
                hooks = uiState.hooks
            )

            NeupButton(
                text = submitText,
                onClick = { onAction(PostWriteUiAction.SubmitClick) },
                enabled = !uiState.isRequesting
            )
        }
    } else {
        Row(
            modifier = bodyModifier,
            horizontalArrangement = Arrangement.spacedBy(PostWriteScreenDimens.webColumnSpacing)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = sectionArrangement
            ) {
                NeupPageHeader(
                    title = titleText,
                    subtitle = subtitleText
                )

                PostWriteFormSection(
                    subjectName = uiState.subjectName,
                    onSubjectNameChange = { onAction(PostWriteUiAction.SubjectNameChange(it)) },
                    category = uiState.category,
                    onCategorySelect = { onAction(PostWriteUiAction.CategorySelect(it)) },
                    nextStep = uiState.nextStep,
                    onNextStepChange = { onAction(PostWriteUiAction.NextStepChange(it)) },
                    hooks = uiState.hooks,
                    onHookToggle = { onAction(PostWriteUiAction.HookToggle(it)) },
                    reasonFieldState = reasonFieldState,
                    isSubjectNameErrorVisible = uiState.isSubjectNameErrorVisible,
                    isCategoryErrorVisible = uiState.isCategoryErrorVisible,
                    isReasonErrorVisible = uiState.isReasonErrorVisible,
                    starters = uiState.starters,
                    onStarterKindSelect = { index, kind ->
                        onAction(PostWriteUiAction.StarterKindSelect(index, kind))
                    },
                    onStarterTitleChange = { index, title ->
                        onAction(PostWriteUiAction.StarterTitleChange(index, title))
                    },
                    onStarterUrlChange = { index, url ->
                        onAction(PostWriteUiAction.StarterUrlChange(index, url))
                    }
                )

                NeupButton(
                    text = submitText,
                    onClick = { onAction(PostWriteUiAction.SubmitClick) },
                    enabled = !uiState.isRequesting
                )
            }

            PostWritePreviewSection(
                subjectName = uiState.subjectName,
                category = uiState.category,
                reason = reason,
                hooks = uiState.hooks,
                modifier = Modifier.width(PostWriteScreenDimens.previewWidth)
            )
        }
    }

    if (uiState.isLeaveDialogVisible) {
        NeupConfirmDialog(
            title = stringResource(Res.string.post_write_leave_title),
            message = stringResource(Res.string.post_write_leave_message),
            dismissText = stringResource(Res.string.post_write_leave_dismiss),
            confirmText = stringResource(Res.string.post_write_leave_confirm),
            onDismiss = { onAction(PostWriteUiAction.LeaveDismiss) },
            onConfirm = { onAction(PostWriteUiAction.LeaveConfirm) }
        )
    }
}

@Composable
private fun PostWriteFormSection(
    subjectName: String,
    onSubjectNameChange: (String) -> Unit,
    category: PostCategory?,
    onCategorySelect: (PostCategory) -> Unit,
    nextStep: String,
    onNextStepChange: (String) -> Unit,
    hooks: List<PostHook>,
    onHookToggle: (PostHook) -> Unit,
    reasonFieldState: TextFieldState,
    isSubjectNameErrorVisible: Boolean,
    isCategoryErrorVisible: Boolean,
    isReasonErrorVisible: Boolean,
    starters: List<PostWriteStarterUiModel>,
    onStarterKindSelect: (Int, PostStarterKind) -> Unit,
    onStarterTitleChange: (Int, String) -> Unit,
    onStarterUrlChange: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val reasonLength = reasonFieldState.text.length
    val fieldArrangement = Arrangement.spacedBy(PostWriteScreenDimens.fieldSpacing)
    val chipArrangement = Arrangement.spacedBy(PostWriteScreenDimens.chipSpacing)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostWriteScreenDimens.fieldGroupSpacing)
    ) {
        Column(verticalArrangement = fieldArrangement) {
            PostWriteFieldLabel(label = stringResource(Res.string.post_write_subject_name_label))

            Column {
                PostWriteTextField(
                    value = subjectName,
                    onValueChange = onSubjectNameChange,
                    placeholder = stringResource(Res.string.post_write_subject_name_placeholder)
                )

                PostWriteFieldError(
                    message = stringResource(Res.string.post_write_subject_name_error),
                    isVisible = isSubjectNameErrorVisible
                )
            }
        }

        Column(verticalArrangement = fieldArrangement) {
            PostWriteFieldLabel(label = stringResource(Res.string.post_write_category_label))

            Column {
                FlowRow(
                    horizontalArrangement = chipArrangement,
                    verticalArrangement = chipArrangement
                ) {
                    PostCategory.entries.forEach { formCategory ->
                        formCategory.labelRes()?.let { labelRes ->
                            NeupFilterChip(
                                label = stringResource(labelRes),
                                selected = formCategory == category,
                                onClick = { onCategorySelect(formCategory) }
                            )
                        }
                    }
                }

                PostWriteFieldError(
                    message = stringResource(Res.string.post_write_category_error),
                    isVisible = isCategoryErrorVisible
                )
            }
        }

        Column(verticalArrangement = fieldArrangement) {
            PostWriteFieldLabel(
                label = stringResource(Res.string.post_write_reason_label),
                countText = stringResource(
                    Res.string.post_write_reason_count,
                    reasonLength,
                    PostWriteUiState.REASON_MAX_LENGTH
                )
            )

            Column {
                PostWriteTextField(
                    state = reasonFieldState,
                    placeholder = stringResource(Res.string.post_write_reason_placeholder),
                    maxLength = PostWriteUiState.REASON_MAX_LENGTH
                )

                PostWriteFieldError(
                    message = stringResource(Res.string.post_write_reason_error),
                    isVisible = isReasonErrorVisible
                )
            }
        }

        Column(verticalArrangement = fieldArrangement) {
            PostWriteFieldLabel(
                label = stringResource(Res.string.post_write_starters_label, starters.size)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(PostWriteScreenDimens.starterSpacing)
            ) {
                starters.forEachIndexed { index, starter ->
                    val order = index + 1

                    PostWriteStarterRow(
                        kind = starter.kind,
                        onKindSelect = { kind -> onStarterKindSelect(index, kind) },
                        title = starter.title,
                        onTitleChange = { title -> onStarterTitleChange(index, title) },
                        url = starter.url,
                        onUrlChange = { url -> onStarterUrlChange(index, url) },
                        order = order,
                        titlePlaceholder = stringResource(starterTitlePlaceholderRes(index)),
                        isErrorVisible = starter.isErrorVisible
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(bottom = PostWriteScreenDimens.nextStepBottomSpacing),
            verticalArrangement = fieldArrangement
        ) {
            PostWriteFieldLabel(label = stringResource(Res.string.post_write_next_step_label))

            PostWriteTextField(
                value = nextStep,
                onValueChange = onNextStepChange,
                placeholder = stringResource(Res.string.post_write_next_step_placeholder)
            )
        }

        Column(verticalArrangement = fieldArrangement) {
            PostWriteFieldLabel(
                label = stringResource(Res.string.post_write_hooks_label),
                countText = stringResource(
                    Res.string.post_write_hook_count,
                    hooks.size,
                    PostWriteUiState.HOOK_MAX_COUNT
                )
            )

            FlowRow(
                horizontalArrangement = chipArrangement,
                verticalArrangement = chipArrangement
            ) {
                PostHook.entries.forEach { formHook ->
                    formHook.labelRes()?.let { labelRes ->
                        NeupFilterChip(
                            label = stringResource(labelRes),
                            selected = formHook in hooks,
                            onClick = { onHookToggle(formHook) },
                            type = NeupFilterChipType.HOOK
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PostWritePreviewSection(
    subjectName: String,
    category: PostCategory?,
    reason: String,
    hooks: List<PostHook>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostWriteScreenDimens.previewSpacing)
    ) {
        Text(
            text = stringResource(Res.string.post_write_preview_title),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmExtraBold
        )

        PostWritePreviewCard(
            subjectName = subjectName,
            category = category,
            reason = reason,
            hooks = hooks
        )

        Text(
            text = stringResource(Res.string.post_write_preview_note),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.captionLgRegular
        )
    }
}

private fun starterTitlePlaceholderRes(index: Int): StringResource = when (index) {
    0 -> Res.string.post_write_starter_title_placeholder_first
    1 -> Res.string.post_write_starter_title_placeholder_second
    else -> Res.string.post_write_starter_title_placeholder_last
}

@Preview(name = "웹사이트 빈 폼", heightDp = 1400)
@Composable
private fun PostWriteContentWebEmptyPreview() {
    NeupTheme {
        PostWriteContent(
            uiState = PostWriteUiState(),
            reasonFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "웹사이트 입력", heightDp = 1400)
@Composable
private fun PostWriteContentWebFilledPreview() {
    val post = DummyData.dummyPosts.first()

    NeupTheme {
        PostWriteContent(
            uiState = PostWriteUiState(
                subjectName = post.subjectName,
                category = post.category,
                hooks = post.hooks
            ),
            reasonFieldState = rememberTextFieldState(post.reason),
            onAction = {}
        )
    }
}

@Preview(name = "웹사이트 오류", heightDp = 1400)
@Composable
private fun PostWriteContentWebErrorPreview() {
    val defaultStarters = PostWriteUiState().starters
    val starters = defaultStarters.mapIndexed { index, starter ->
        if (index == 0) {
            starter.copy(title = "코 잡기 영상", isErrorVisible = true)
        } else {
            starter
        }
    }

    NeupTheme {
        PostWriteContent(
            uiState = PostWriteUiState(
                isSubjectNameErrorVisible = true,
                isCategoryErrorVisible = true,
                isReasonErrorVisible = true,
                starters = starters
            ),
            reasonFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰", heightDp = 1800)
@Composable
private fun PostWriteContentPhonePreview() {
    val post = DummyData.dummyPosts.first()

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostWriteContent(
            uiState = PostWriteUiState(
                subjectName = post.subjectName,
                category = post.category,
                hooks = post.hooks
            ),
            reasonFieldState = rememberTextFieldState(post.reason),
            onAction = {}
        )
    }
}