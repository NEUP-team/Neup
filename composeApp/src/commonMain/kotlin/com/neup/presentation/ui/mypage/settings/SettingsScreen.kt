package com.neup.presentation.ui.mypage.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupAnalyticsNotice
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.dialog.NeupConfirmDialog
import com.neup.presentation.ui.mypage.settings.component.SettingsItem
import com.neup.presentation.ui.mypage.settings.model.SettingsUiAction
import com.neup.presentation.ui.mypage.settings.model.SettingsUiEvent
import com.neup.presentation.ui.mypage.settings.model.SettingsUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.legal_privacy_policy
import com.neup.resources.legal_terms
import com.neup.resources.my_reports_title
import com.neup.resources.settings_analytics_confirm
import com.neup.resources.settings_analytics_description
import com.neup.resources.settings_analytics_dismiss
import com.neup.resources.settings_analytics_failed
import com.neup.resources.settings_analytics_label
import com.neup.resources.settings_analytics_title
import com.neup.resources.settings_logout_button
import com.neup.resources.settings_logout_dismiss
import com.neup.resources.settings_logout_failed
import com.neup.resources.settings_logout_title
import com.neup.resources.settings_nickname_label
import com.neup.resources.settings_title
import com.neup.resources.settings_withdrawal_button
import com.neup.resources.settings_withdrawal_confirm
import com.neup.resources.settings_withdrawal_dismiss
import com.neup.resources.settings_withdrawal_failed
import com.neup.resources.settings_withdrawal_message
import com.neup.resources.settings_withdrawal_title
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object SettingsScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 24.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 16.dp
    val phoneBottomPadding = 24.dp
    val headerBottomPadding = 12.dp
}

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToNicknameEdit: () -> Unit,
    onNavigateToMyReports: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                SettingsUiEvent.NavigateBack -> onNavigateBack()

                SettingsUiEvent.NavigateToNicknameEdit -> onNavigateToNicknameEdit()

                SettingsUiEvent.NavigateToMyReports -> onNavigateToMyReports()

                SettingsUiEvent.ShowAnalyticsFailedSnackbar -> {
                    snackbar.show(getString(Res.string.settings_analytics_failed))
                }

                SettingsUiEvent.ShowLogoutFailedSnackbar -> {
                    snackbar.show(getString(Res.string.settings_logout_failed))
                }

                SettingsUiEvent.ShowWithdrawalFailedSnackbar -> {
                    snackbar.show(getString(Res.string.settings_withdrawal_failed))
                }

                SettingsUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }
            }
        }
    }

    SettingsContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    onAction: (SettingsUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val horizontalPadding = if (isPhone) {
        SettingsScreenDimens.phoneHorizontalPadding
    } else {
        SettingsScreenDimens.webHorizontalPadding
    }
    val topPadding = if (isPhone) {
        SettingsScreenDimens.phoneTopPadding
    } else {
        SettingsScreenDimens.webTopPadding
    }
    val bottomPadding = if (isPhone) {
        SettingsScreenDimens.phoneBottomPadding
    } else {
        SettingsScreenDimens.webBottomPadding
    }
    val loggedInState = uiState.loginState as? LoginState.LoggedIn
    val analyticsAction = if (uiState.isAnalyticsAgreed) {
        SettingsUiAction.AnalyticsOffClick
    } else {
        SettingsUiAction.AnalyticsOnClick
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(top = topPadding, bottom = bottomPadding)
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.settings_title),
            modifier = Modifier.padding(
                start = horizontalPadding,
                end = horizontalPadding,
                bottom = SettingsScreenDimens.headerBottomPadding
            ),
            onBackClick = { onAction(SettingsUiAction.BackClick) }
        )

        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        SettingsItem(
            title = stringResource(Res.string.settings_nickname_label),
            onClick = { onAction(SettingsUiAction.NicknameClick) },
            value = loggedInState?.nickname,
            isArrowVisible = true
        )

        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        SettingsItem(
            title = stringResource(Res.string.settings_analytics_label),
            onClick = { onAction(analyticsAction) },
            value = stringResource(Res.string.settings_analytics_description),
            checked = uiState.isAnalyticsAgreed,
            enabled = !uiState.isRequesting
        )

        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        SettingsItem(
            title = stringResource(Res.string.my_reports_title),
            onClick = { onAction(SettingsUiAction.ReportsClick) },
            isArrowVisible = true
        )

        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        SettingsItem(
            title = stringResource(Res.string.legal_terms),
            onClick = { onAction(SettingsUiAction.TermsClick) },
            isArrowVisible = true
        )

        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        SettingsItem(
            title = stringResource(Res.string.legal_privacy_policy),
            onClick = { onAction(SettingsUiAction.PrivacyPolicyClick) },
            isArrowVisible = true
        )

        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        SettingsItem(
            title = stringResource(Res.string.settings_logout_button),
            onClick = { onAction(SettingsUiAction.LogoutClick) },
            enabled = !uiState.isRequesting
        )

        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        SettingsItem(
            title = stringResource(Res.string.settings_withdrawal_button),
            onClick = { onAction(SettingsUiAction.WithdrawalClick) },
            enabled = !uiState.isRequesting
        )

        HorizontalDivider(color = NeupTheme.colors.borderDefault)
    }

    if (uiState.isAnalyticsDialogVisible) {
        NeupConfirmDialog(
            title = stringResource(Res.string.settings_analytics_title),
            message = null,
            dismissText = stringResource(Res.string.settings_analytics_dismiss),
            confirmText = stringResource(Res.string.settings_analytics_confirm),
            onDismiss = { onAction(SettingsUiAction.AnalyticsDismiss) },
            onConfirm = { onAction(SettingsUiAction.AnalyticsConfirm) }
        ) {
            NeupAnalyticsNotice()
        }
    }

    if (uiState.isLogoutDialogVisible) {
        NeupConfirmDialog(
            title = stringResource(Res.string.settings_logout_title),
            message = null,
            dismissText = stringResource(Res.string.settings_logout_dismiss),
            confirmText = stringResource(Res.string.settings_logout_button),
            onDismiss = { onAction(SettingsUiAction.LogoutDismiss) },
            onConfirm = { onAction(SettingsUiAction.LogoutConfirm) }
        )
    }

    if (uiState.isWithdrawalDialogVisible) {
        NeupConfirmDialog(
            title = stringResource(Res.string.settings_withdrawal_title),
            message = stringResource(Res.string.settings_withdrawal_message),
            dismissText = stringResource(Res.string.settings_withdrawal_dismiss),
            confirmText = stringResource(Res.string.settings_withdrawal_confirm),
            onDismiss = { onAction(SettingsUiAction.WithdrawalDismiss) },
            onConfirm = { onAction(SettingsUiAction.WithdrawalConfirm) }
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun SettingsContentWebPreview() {
    val loginState = LoginState.LoggedIn(
        userId = 1L,
        nickname = "뜨개구리",
        isNicknameConfirmed = true
    )

    NeupTheme {
        SettingsContent(
            uiState = SettingsUiState(loginState = loginState),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun SettingsContentPhonePreview() {
    val loginState = LoginState.LoggedIn(
        userId = 1L,
        nickname = "뜨개구리",
        isNicknameConfirmed = true
    )

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        SettingsContent(
            uiState = SettingsUiState(loginState = loginState),
            onAction = {}
        )
    }
}

@Preview(name = "이용 기록 확인 창")
@Composable
private fun SettingsContentAnalyticsDialogPreview() {
    val loginState = LoginState.LoggedIn(
        userId = 1L,
        nickname = "뜨개구리",
        isNicknameConfirmed = true
    )

    NeupTheme {
        SettingsContent(
            uiState = SettingsUiState(loginState = loginState, isAnalyticsDialogVisible = true),
            onAction = {}
        )
    }
}

@Preview(name = "로그아웃 확인 창")
@Composable
private fun SettingsContentLogoutDialogPreview() {
    val loginState = LoginState.LoggedIn(
        userId = 1L,
        nickname = "뜨개구리",
        isNicknameConfirmed = true
    )

    NeupTheme {
        SettingsContent(
            uiState = SettingsUiState(loginState = loginState, isLogoutDialogVisible = true),
            onAction = {}
        )
    }
}

@Preview(name = "탈퇴 확인 창")
@Composable
private fun SettingsContentWithdrawalDialogPreview() {
    val loginState = LoginState.LoggedIn(
        userId = 1L,
        nickname = "뜨개구리",
        isNicknameConfirmed = true
    )

    NeupTheme {
        SettingsContent(
            uiState = SettingsUiState(loginState = loginState, isWithdrawalDialogVisible = true),
            onAction = {}
        )
    }
}