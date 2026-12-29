package com.neup.presentation.ui.login.nickname

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupFieldError
import com.neup.presentation.ui.component.NeupIconButton
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.component.NeupTextFieldType
import com.neup.presentation.ui.login.nickname.model.NicknameError
import com.neup.presentation.ui.login.nickname.model.NicknameMode
import com.neup.presentation.ui.login.nickname.model.NicknameUiAction
import com.neup.presentation.ui.login.nickname.model.NicknameUiEvent
import com.neup.presentation.ui.login.nickname.model.NicknameUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatRemainingTime
import com.neup.resources.Res
import com.neup.resources.ic_arrow_back
import com.neup.resources.nickname_change_limited
import com.neup.resources.nickname_changeable_time
import com.neup.resources.nickname_daily_limit_exceeded
import com.neup.resources.nickname_duplicated_error
import com.neup.resources.nickname_edit_done
import com.neup.resources.nickname_edit_submit
import com.neup.resources.nickname_edit_subtitle
import com.neup.resources.nickname_edit_title
import com.neup.resources.nickname_format_error
import com.neup.resources.nickname_not_allowed_error
import com.neup.resources.nickname_placeholder
import com.neup.resources.nickname_submit
import com.neup.resources.nickname_submit_failed
import com.neup.resources.nickname_subtitle
import com.neup.resources.nickname_title
import com.neup.resources.nickname_write_suspended
import com.neup.resources.post_detail_back
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

private object NicknameScreenDimens {
    val webHorizontalPadding = 24.dp
    val webVerticalPadding = 64.dp
    val webBackTopPadding = 24.dp
    val phoneHorizontalPadding = 16.dp
    val phoneVerticalPadding = 32.dp
    val phoneBackVerticalPadding = 16.dp
    val headerFormSpacing = 32.dp
    val noticeTopPadding = 4.dp
    val fieldButtonSpacing = 12.dp
    val contentMaxWidth = 360.dp
}

@Composable
fun NicknameScreen(
    mode: NicknameMode,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NicknameViewModel = koinViewModel(parameters = { parametersOf(mode) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                NicknameUiEvent.NavigateBack -> onNavigateBack()

                NicknameUiEvent.NavigateToLogin -> onNavigateToLogin()

                NicknameUiEvent.ShowChangedSnackbar -> {
                    snackbar.show(getString(Res.string.nickname_edit_done))
                }

                NicknameUiEvent.ShowSubmitFailedSnackbar -> {
                    snackbar.show(getString(Res.string.nickname_submit_failed))
                }

                NicknameUiEvent.ShowChangeLimitedSnackbar -> {
                    snackbar.show(getString(Res.string.nickname_change_limited))
                }

                NicknameUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }

                NicknameUiEvent.ShowDailyLimitExceededSnackbar -> {
                    snackbar.show(getString(Res.string.nickname_daily_limit_exceeded))
                }

                NicknameUiEvent.ShowWriteSuspendedSnackbar -> {
                    snackbar.show(getString(Res.string.nickname_write_suspended))
                }
            }
        }
    }

    NicknameContent(
        uiState = uiState,
        inputFieldState = viewModel.inputFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun NicknameContent(
    uiState: NicknameUiState,
    inputFieldState: TextFieldState,
    onAction: (NicknameUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val isEditMode = uiState.mode == NicknameMode.EDIT
    val isPhoneEdit = isPhone && isEditMode
    val contentPadding = contentPadding(isPhone = isPhone, isEditMode = isEditMode)
    val verticalArrangement = if (isPhone) Arrangement.Top else Arrangement.Center
    val horizontalAlignment = if (isPhoneEdit) Alignment.Start else Alignment.CenterHorizontally
    val headerAlignment = if (isPhone) Alignment.Start else Alignment.CenterHorizontally
    val titleRes = if (isEditMode) Res.string.nickname_edit_title else Res.string.nickname_title
    val subtitleRes = if (isEditMode) {
        Res.string.nickname_edit_subtitle
    } else {
        Res.string.nickname_subtitle
    }
    val submitRes = if (isEditMode) Res.string.nickname_edit_submit else Res.string.nickname_submit
    val fieldType = if (uiState.isChangeLimited) {
        NeupTextFieldType.LOCKED
    } else {
        NeupTextFieldType.BOX
    }
    val changeableAt = uiState.changeableAt.takeIf { uiState.isChangeLimited }
    val onBackClick = { onAction(NicknameUiAction.BackClick) }

    Column(modifier = modifier.fillMaxSize()) {
        if (isEditMode && !isPhone) {
            NeupIconButton(
                icon = Res.drawable.ic_arrow_back,
                contentDescription = stringResource(Res.string.post_detail_back),
                onClick = onBackClick,
                modifier = Modifier.padding(
                    start = NicknameScreenDimens.webHorizontalPadding,
                    top = NicknameScreenDimens.webBackTopPadding
                )
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(contentPadding),
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment
        ) {
            NeupPageHeader(
                title = stringResource(titleRes),
                modifier = Modifier
                    .widthIn(max = NicknameScreenDimens.contentMaxWidth)
                    .fillMaxWidth(),
                subtitle = stringResource(subtitleRes),
                horizontalAlignment = headerAlignment,
                onBackClick = onBackClick.takeIf { isPhoneEdit }
            )

            Spacer(modifier = Modifier.height(NicknameScreenDimens.headerFormSpacing))
            Column(
                modifier = Modifier
                    .widthIn(max = NicknameScreenDimens.contentMaxWidth)
                    .fillMaxWidth()
            ) {
                NeupTextField(
                    state = inputFieldState,
                    placeholder = stringResource(Res.string.nickname_placeholder),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isChangeLimited,
                    type = fieldType,
                    maxLength = NicknameUiState.NICKNAME_MAX_LENGTH,
                    onKeyboardAction = { onAction(NicknameUiAction.SubmitClick) }
                )

                if (changeableAt == null) {
                    NeupFieldError(
                        message = stringResource(uiState.visibleError.messageRes()),
                        isVisible = uiState.visibleError != null
                    )
                } else {
                    val remainingTimeText = formatRemainingTime(changeableAt)

                    Text(
                        text = stringResource(
                            Res.string.nickname_changeable_time,
                            remainingTimeText
                        ),
                        modifier = Modifier.padding(top = NicknameScreenDimens.noticeTopPadding),
                        color = NeupTheme.colors.textMuted,
                        style = NeupTheme.typography.bodySmRegular
                    )
                }

                Spacer(modifier = Modifier.height(NicknameScreenDimens.fieldButtonSpacing))
                NeupButton(
                    text = stringResource(submitRes),
                    onClick = { onAction(NicknameUiAction.SubmitClick) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.isSubmitEnabled
                )
            }
        }
    }
}

private fun contentPadding(isPhone: Boolean, isEditMode: Boolean): PaddingValues = when {
    isPhone && isEditMode -> {
        PaddingValues(
            horizontal = NicknameScreenDimens.phoneHorizontalPadding,
            vertical = NicknameScreenDimens.phoneBackVerticalPadding
        )
    }

    isPhone -> {
        PaddingValues(
            horizontal = NicknameScreenDimens.phoneHorizontalPadding,
            vertical = NicknameScreenDimens.phoneVerticalPadding
        )
    }

    else -> {
        PaddingValues(
            horizontal = NicknameScreenDimens.webHorizontalPadding,
            vertical = NicknameScreenDimens.webVerticalPadding
        )
    }
}

private fun NicknameError?.messageRes(): StringResource = when (this) {
    NicknameError.DUPLICATED -> Res.string.nickname_duplicated_error
    NicknameError.NOT_ALLOWED -> Res.string.nickname_not_allowed_error
    NicknameError.FORMAT, null -> Res.string.nickname_format_error
}

@Preview(name = "입력 전")
@Composable
private fun NicknameContentPreview() {
    NeupTheme {
        NicknameContent(
            uiState = NicknameUiState(),
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "이미 쓰는 닉네임")
@Composable
private fun NicknameContentDuplicatedPreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NicknameContent(
            uiState = NicknameUiState(
                isInputValid = true,
                rejectedError = NicknameError.DUPLICATED,
                isSubmitAttempted = true
            ),
            inputFieldState = rememberTextFieldState("뜨개구리"),
            onAction = {}
        )
    }
}

@Preview(name = "바꾸기, 웹사이트")
@Composable
private fun NicknameContentEditWebPreview() {
    NeupTheme {
        NicknameContent(
            uiState = NicknameUiState(mode = NicknameMode.EDIT, isInputValid = true),
            inputFieldState = rememberTextFieldState("뜨개구리"),
            onAction = {}
        )
    }
}

@Preview(name = "바꾸기, 휴대폰")
@Composable
private fun NicknameContentEditPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NicknameContent(
            uiState = NicknameUiState(
                mode = NicknameMode.EDIT,
                isInputValid = true,
                isInputChanged = true
            ),
            inputFieldState = rememberTextFieldState("뜨개하는개구리"),
            onAction = {}
        )
    }
}

@Preview(name = "아직 바꿀 수 없음")
@Composable
private fun NicknameContentChangeLimitedPreview() {
    val changeableAt = Clock.System.now() + 28.days

    NeupTheme {
        NicknameContent(
            uiState = NicknameUiState(
                mode = NicknameMode.EDIT,
                changeableAt = changeableAt,
                isInputValid = true
            ),
            inputFieldState = rememberTextFieldState("뜨개구리"),
            onAction = {}
        )
    }
}