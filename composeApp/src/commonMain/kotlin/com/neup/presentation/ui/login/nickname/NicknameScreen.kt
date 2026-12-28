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
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.login.nickname.model.NicknameError
import com.neup.presentation.ui.login.nickname.model.NicknameUiAction
import com.neup.presentation.ui.login.nickname.model.NicknameUiEvent
import com.neup.presentation.ui.login.nickname.model.NicknameUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.nickname_duplicated_error
import com.neup.resources.nickname_format_error
import com.neup.resources.nickname_placeholder
import com.neup.resources.nickname_submit
import com.neup.resources.nickname_submit_failed
import com.neup.resources.nickname_subtitle
import com.neup.resources.nickname_title
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object NicknameScreenDimens {
    val webHorizontalPadding = 24.dp
    val webVerticalPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneVerticalPadding = 32.dp
    val headerFormSpacing = 32.dp
    val fieldButtonSpacing = 12.dp
    val contentMaxWidth = 360.dp
}

@Composable
fun NicknameScreen(
    onNavigateToReturnRoute: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NicknameViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                NicknameUiEvent.NavigateToReturnRoute -> onNavigateToReturnRoute()

                NicknameUiEvent.NavigateToLogin -> onNavigateToLogin()

                NicknameUiEvent.ShowSubmitFailedSnackbar -> {
                    snackbar.show(getString(Res.string.nickname_submit_failed))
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
    val contentPadding = if (isPhone) {
        PaddingValues(
            horizontal = NicknameScreenDimens.phoneHorizontalPadding,
            vertical = NicknameScreenDimens.phoneVerticalPadding
        )
    } else {
        PaddingValues(
            horizontal = NicknameScreenDimens.webHorizontalPadding,
            vertical = NicknameScreenDimens.webVerticalPadding
        )
    }
    val verticalArrangement = if (isPhone) Arrangement.Top else Arrangement.Center
    val headerAlignment = if (isPhone) Alignment.Start else Alignment.CenterHorizontally
    val errorRes = if (uiState.visibleError == NicknameError.DUPLICATED) {
        Res.string.nickname_duplicated_error
    } else {
        Res.string.nickname_format_error
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(contentPadding),
        verticalArrangement = verticalArrangement,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.nickname_title),
            modifier = Modifier
                .widthIn(max = NicknameScreenDimens.contentMaxWidth)
                .fillMaxWidth(),
            subtitle = stringResource(Res.string.nickname_subtitle),
            horizontalAlignment = headerAlignment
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
                maxLength = NicknameUiState.NICKNAME_MAX_LENGTH,
                onKeyboardAction = { onAction(NicknameUiAction.SubmitClick) }
            )

            NeupFieldError(
                message = stringResource(errorRes),
                isVisible = uiState.visibleError != null
            )

            Spacer(modifier = Modifier.height(NicknameScreenDimens.fieldButtonSpacing))
            NeupButton(
                text = stringResource(Res.string.nickname_submit),
                onClick = { onAction(NicknameUiAction.SubmitClick) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isRequesting
            )
        }
    }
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