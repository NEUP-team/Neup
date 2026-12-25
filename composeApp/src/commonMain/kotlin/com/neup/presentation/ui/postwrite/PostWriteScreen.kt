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
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.navigation.LeaveConfirmEffect
import com.neup.presentation.navigation.LocalLeaveConfirmation
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupFieldError
import com.neup.presentation.ui.component.NeupFilterChip
import com.neup.presentation.ui.component.NeupFilterChipType
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.component.dialog.NeupConfirmDialog
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.postwrite.component.PostWriteFieldLabel
import com.neup.presentation.ui.postwrite.component.PostWriteGuideRow
import com.neup.presentation.ui.postwrite.component.PostWritePreviewCard
import com.neup.presentation.ui.postwrite.component.PostWriteSkeleton
import com.neup.presentation.ui.postwrite.model.PostWriteFormFieldState
import com.neup.presentation.ui.postwrite.model.PostWriteFormSummary
import com.neup.presentation.ui.postwrite.model.PostWriteGuideSummary
import com.neup.presentation.ui.postwrite.model.PostWriteGuideUiModel
import com.neup.presentation.ui.postwrite.model.PostWriteMode
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiEvent
import com.neup.presentation.ui.postwrite.model.PostWriteUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.not_found_feed_button
import com.neup.resources.post_detail_load_failed
import com.neup.resources.post_detail_not_found_subtitle
import com.neup.resources.post_detail_not_found_title
import com.neup.resources.post_edit_hidden
import com.neup.resources.post_edit_leave_dismiss
import com.neup.resources.post_edit_leave_message
import com.neup.resources.post_edit_leave_title
import com.neup.resources.post_edit_submit
import com.neup.resources.post_edit_submit_failed
import com.neup.resources.post_edit_title
import com.neup.resources.post_write_category_error
import com.neup.resources.post_write_category_label
import com.neup.resources.post_write_guide_title_placeholder_first
import com.neup.resources.post_write_guide_title_placeholder_last
import com.neup.resources.post_write_guide_title_placeholder_second
import com.neup.resources.post_write_guides_label
import com.neup.resources.post_write_hook_count
import com.neup.resources.post_write_hooks_label
import com.neup.resources.post_write_input_invalid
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
import com.neup.resources.post_write_subject_name_error
import com.neup.resources.post_write_subject_name_label
import com.neup.resources.post_write_subject_name_placeholder
import com.neup.resources.post_write_submit
import com.neup.resources.post_write_submit_failed
import com.neup.resources.post_write_subtitle
import com.neup.resources.post_write_title
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val REASON_MIN_LINES = 5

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
    val guideSpacing = 4.dp
    val nextStepBottomSpacing = 25.dp
    val previewWidth = 320.dp
    val previewSpacing = 10.dp
    val notFoundSpacing = 24.dp
}

@Composable
fun PostWriteScreen(
    mode: PostWriteMode,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onLoginGuideRequest: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PostWriteViewModel = koinViewModel(parameters = { parametersOf(mode) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current
    val leaveConfirmation = LocalLeaveConfirmation.current

    LeaveConfirmEffect(
        isRequired = uiState.isLeaveConfirmRequired,
        onLeaveRequest = { viewModel.onAction(PostWriteUiAction.LeaveRequest) }
    )

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is PostWriteUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                PostWriteUiEvent.NavigateToFeed -> onNavigateToFeed()

                PostWriteUiEvent.ShowLoginGuide -> onLoginGuideRequest()

                PostWriteUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_load_failed))
                }

                PostWriteUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }

                PostWriteUiEvent.ShowInputInvalidSnackbar -> {
                    snackbar.show(getString(Res.string.post_write_input_invalid))
                }

                PostWriteUiEvent.ShowPostHiddenSnackbar -> {
                    snackbar.show(getString(Res.string.post_edit_hidden))
                }

                PostWriteUiEvent.ShowSubmitFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_write_submit_failed))
                }

                PostWriteUiEvent.ShowUpdateFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_edit_submit_failed))
                }

                PostWriteUiEvent.ProceedLeave -> leaveConfirmation.proceed()

                PostWriteUiEvent.CancelLeave -> leaveConfirmation.cancel()
            }
        }
    }

    PostWriteContent(
        uiState = uiState,
        formFieldState = viewModel.formFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun PostWriteContent(
    uiState: PostWriteUiState,
    formFieldState: PostWriteFormFieldState,
    onAction: (PostWriteUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val isEditMode = uiState.mode == PostWriteMode.EDIT
    val titleRes = if (isEditMode) Res.string.post_edit_title else Res.string.post_write_title
    val submitRes = if (isEditMode) Res.string.post_edit_submit else Res.string.post_write_submit
    val leaveTitleRes = if (isEditMode) {
        Res.string.post_edit_leave_title
    } else {
        Res.string.post_write_leave_title
    }
    val leaveMessageRes = if (isEditMode) {
        Res.string.post_edit_leave_message
    } else {
        Res.string.post_write_leave_message
    }
    val leaveDismissRes = if (isEditMode) {
        Res.string.post_edit_leave_dismiss
    } else {
        Res.string.post_write_leave_dismiss
    }

    val titleText = stringResource(titleRes)
    val subtitleText = stringResource(Res.string.post_write_subtitle)
    val submitText = stringResource(submitRes)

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
    val subjectName = formFieldState.subjectName.text.toString()
    val reason = formFieldState.reason.text.toString()

    when (uiState.loadState) {
        LoadState.Loading -> PostWriteSkeleton(modifier = bodyModifier)

        is LoadState.Loaded -> {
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
                        category = uiState.category,
                        onCategorySelect = { onAction(PostWriteUiAction.CategorySelect(it)) },
                        hooks = uiState.hooks,
                        onHookToggle = { onAction(PostWriteUiAction.HookToggle(it)) },
                        guides = uiState.guides,
                        onGuideFormatSelect = { index, format ->
                            onAction(PostWriteUiAction.GuideFormatSelect(index, format))
                        },
                        formFieldState = formFieldState,
                        isSubjectNameErrorVisible = uiState.isSubjectNameErrorVisible,
                        isCategoryErrorVisible = uiState.isCategoryErrorVisible,
                        isReasonErrorVisible = uiState.isReasonErrorVisible
                    )

                    PostWritePreviewSection(
                        subjectName = subjectName,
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
                    horizontalArrangement = Arrangement.spacedBy(
                        PostWriteScreenDimens.webColumnSpacing
                    )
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
                            category = uiState.category,
                            onCategorySelect = { onAction(PostWriteUiAction.CategorySelect(it)) },
                            hooks = uiState.hooks,
                            onHookToggle = { onAction(PostWriteUiAction.HookToggle(it)) },
                            guides = uiState.guides,
                            onGuideFormatSelect = { index, format ->
                                onAction(PostWriteUiAction.GuideFormatSelect(index, format))
                            },
                            formFieldState = formFieldState,
                            isSubjectNameErrorVisible = uiState.isSubjectNameErrorVisible,
                            isCategoryErrorVisible = uiState.isCategoryErrorVisible,
                            isReasonErrorVisible = uiState.isReasonErrorVisible
                        )

                        NeupButton(
                            text = submitText,
                            onClick = { onAction(PostWriteUiAction.SubmitClick) },
                            enabled = !uiState.isRequesting
                        )
                    }

                    PostWritePreviewSection(
                        subjectName = subjectName,
                        category = uiState.category,
                        reason = reason,
                        hooks = uiState.hooks,
                        modifier = Modifier.width(PostWriteScreenDimens.previewWidth)
                    )
                }
            }
        }

        LoadState.NotFound -> {
            PostNotFoundSection(
                onFeedClick = { onAction(PostWriteUiAction.FeedClick) },
                modifier = bodyModifier
            )
        }

        LoadState.Failed -> NeupLoadFailedPlaceholder(modifier = bodyModifier)
    }

    if (uiState.isLeaveDialogVisible) {
        NeupConfirmDialog(
            title = stringResource(leaveTitleRes),
            message = stringResource(leaveMessageRes),
            dismissText = stringResource(leaveDismissRes),
            confirmText = stringResource(Res.string.post_write_leave_confirm),
            onDismiss = { onAction(PostWriteUiAction.LeaveDismiss) },
            onConfirm = { onAction(PostWriteUiAction.LeaveConfirm) }
        )
    }
}

@Composable
private fun PostWriteFormSection(
    category: PostCategory?,
    onCategorySelect: (PostCategory) -> Unit,
    hooks: List<PostHook>,
    onHookToggle: (PostHook) -> Unit,
    guides: List<PostWriteGuideUiModel>,
    onGuideFormatSelect: (Int, PostGuideFormat) -> Unit,
    formFieldState: PostWriteFormFieldState,
    isSubjectNameErrorVisible: Boolean,
    isCategoryErrorVisible: Boolean,
    isReasonErrorVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val reasonLength = formFieldState.reason.text.length
    val fieldArrangement = Arrangement.spacedBy(PostWriteScreenDimens.fieldSpacing)
    val chipArrangement = Arrangement.spacedBy(PostWriteScreenDimens.chipSpacing)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostWriteScreenDimens.fieldGroupSpacing)
    ) {
        Column(verticalArrangement = fieldArrangement) {
            PostWriteFieldLabel(label = stringResource(Res.string.post_write_subject_name_label))

            Column {
                NeupTextField(
                    state = formFieldState.subjectName,
                    placeholder = stringResource(Res.string.post_write_subject_name_placeholder),
                    maxLength = PostWriteUiState.SUBJECT_NAME_MAX_LENGTH
                )

                NeupFieldError(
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

                NeupFieldError(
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
                NeupTextField(
                    state = formFieldState.reason,
                    placeholder = stringResource(Res.string.post_write_reason_placeholder),
                    maxLength = PostWriteUiState.REASON_MAX_LENGTH,
                    lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = REASON_MIN_LINES)
                )

                NeupFieldError(
                    message = stringResource(Res.string.post_write_reason_error),
                    isVisible = isReasonErrorVisible
                )
            }
        }

        Column(verticalArrangement = fieldArrangement) {
            PostWriteFieldLabel(
                label = stringResource(Res.string.post_write_guides_label, guides.size)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(PostWriteScreenDimens.guideSpacing)
            ) {
                val guideRows = guides.zip(formFieldState.guides)

                guideRows.forEachIndexed { index, (guide, fieldState) ->
                    val order = index + 1

                    PostWriteGuideRow(
                        format = guide.format,
                        onFormatSelect = { format -> onGuideFormatSelect(index, format) },
                        fieldState = fieldState,
                        order = order,
                        titlePlaceholder = stringResource(guideTitlePlaceholderRes(index)),
                        isErrorVisible = guide.isErrorVisible
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(bottom = PostWriteScreenDimens.nextStepBottomSpacing),
            verticalArrangement = fieldArrangement
        ) {
            PostWriteFieldLabel(label = stringResource(Res.string.post_write_next_step_label))

            NeupTextField(
                state = formFieldState.nextStep,
                placeholder = stringResource(Res.string.post_write_next_step_placeholder),
                maxLength = PostWriteUiState.NEXT_STEP_MAX_LENGTH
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

@Composable
private fun PostNotFoundSection(
    onFeedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostWriteScreenDimens.notFoundSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.post_detail_not_found_title),
            subtitle = stringResource(Res.string.post_detail_not_found_subtitle),
            horizontalAlignment = Alignment.CenterHorizontally
        )

        NeupButton(
            text = stringResource(Res.string.not_found_feed_button),
            onClick = onFeedClick
        )
    }
}

private fun guideTitlePlaceholderRes(index: Int): StringResource = when (index) {
    0 -> Res.string.post_write_guide_title_placeholder_first
    1 -> Res.string.post_write_guide_title_placeholder_second
    else -> Res.string.post_write_guide_title_placeholder_last
}

@Preview(name = "웹사이트 빈 폼", heightDp = 1400)
@Composable
private fun PostWriteContentWebEmptyPreview() {
    val uiState = PostWriteUiState()
    val formFieldState = remember {
        PostWriteFormFieldState(guideCount = uiState.guideFormats.size)
    }

    NeupTheme {
        PostWriteContent(
            uiState = uiState,
            formFieldState = formFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "웹사이트 입력", heightDp = 1400)
@Composable
private fun PostWriteContentWebFilledPreview() {
    val post = DummyData.dummyPosts.first()
    val uiState = PostWriteUiState(
        form = PostWriteFormSummary(subjectName = post.subjectName, reason = post.reason),
        category = post.category,
        hooks = post.hooks
    )
    val formFieldState = remember {
        PostWriteFormFieldState(guideCount = uiState.guideFormats.size).apply {
            subjectName.setTextAndPlaceCursorAtEnd(post.subjectName)
            reason.setTextAndPlaceCursorAtEnd(post.reason)
        }
    }

    NeupTheme {
        PostWriteContent(
            uiState = uiState,
            formFieldState = formFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "웹사이트 오류", heightDp = 1400)
@Composable
private fun PostWriteContentWebErrorPreview() {
    val uiState = PostWriteUiState(
        form = PostWriteFormSummary(
            guides = listOf(
                PostWriteGuideSummary(title = "코 잡기 영상"),
                PostWriteGuideSummary(),
                PostWriteGuideSummary()
            )
        ),
        isSubmitAttempted = true
    )
    val formFieldState = remember {
        PostWriteFormFieldState(guideCount = uiState.guideFormats.size).apply {
            guides.first().title.setTextAndPlaceCursorAtEnd("코 잡기 영상")
        }
    }

    NeupTheme {
        PostWriteContent(
            uiState = uiState,
            formFieldState = formFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰", heightDp = 1800)
@Composable
private fun PostWriteContentPhonePreview() {
    val post = DummyData.dummyPosts.first()
    val uiState = PostWriteUiState(
        form = PostWriteFormSummary(subjectName = post.subjectName, reason = post.reason),
        category = post.category,
        hooks = post.hooks
    )
    val formFieldState = remember {
        PostWriteFormFieldState(guideCount = uiState.guideFormats.size).apply {
            subjectName.setTextAndPlaceCursorAtEnd(post.subjectName)
            reason.setTextAndPlaceCursorAtEnd(post.reason)
        }
    }

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostWriteContent(
            uiState = uiState,
            formFieldState = formFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "웹사이트 고치기", heightDp = 1400)
@Composable
private fun PostWriteContentWebEditPreview() {
    val post = DummyData.dummyPosts.first()
    val uiState = PostWriteUiState(
        mode = PostWriteMode.EDIT,
        form = PostWriteFormSummary(subjectName = post.subjectName, reason = post.reason),
        category = post.category,
        hooks = post.hooks
    )
    val formFieldState = remember {
        PostWriteFormFieldState(guideCount = uiState.guideFormats.size).apply {
            subjectName.setTextAndPlaceCursorAtEnd(post.subjectName)
            reason.setTextAndPlaceCursorAtEnd(post.reason)
        }
    }

    NeupTheme {
        PostWriteContent(
            uiState = uiState,
            formFieldState = formFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "웹사이트 고치기 불러오는 중")
@Composable
private fun PostWriteContentLoadingPreview() {
    val uiState = PostWriteUiState(mode = PostWriteMode.EDIT, loadState = LoadState.Loading)
    val formFieldState = remember {
        PostWriteFormFieldState(guideCount = uiState.guideFormats.size)
    }

    NeupTheme {
        PostWriteContent(
            uiState = uiState,
            formFieldState = formFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "웹사이트 고치기 없는 글")
@Composable
private fun PostWriteContentNotFoundPreview() {
    val uiState = PostWriteUiState(mode = PostWriteMode.EDIT, loadState = LoadState.NotFound)
    val formFieldState = remember {
        PostWriteFormFieldState(guideCount = uiState.guideFormats.size)
    }

    NeupTheme {
        PostWriteContent(
            uiState = uiState,
            formFieldState = formFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "웹사이트 고치기 불러오기 실패")
@Composable
private fun PostWriteContentFailedPreview() {
    val uiState = PostWriteUiState(mode = PostWriteMode.EDIT, loadState = LoadState.Failed)
    val formFieldState = remember {
        PostWriteFormFieldState(guideCount = uiState.guideFormats.size)
    }

    NeupTheme {
        PostWriteContent(
            uiState = uiState,
            formFieldState = formFieldState,
            onAction = {}
        )
    }
}