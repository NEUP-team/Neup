package com.neup.presentation.ui.login.consent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.VerticalDivider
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
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.login.component.LoginTextLink
import com.neup.presentation.ui.login.consent.component.ConsentAnalyticsItem
import com.neup.presentation.ui.login.consent.component.ConsentCheckItem
import com.neup.presentation.ui.login.consent.model.ConsentUiAction
import com.neup.presentation.ui.login.consent.model.ConsentUiEvent
import com.neup.presentation.ui.login.consent.model.ConsentUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.consent_decline
import com.neup.resources.consent_decline_failed
import com.neup.resources.consent_over_14
import com.neup.resources.consent_signup_expired
import com.neup.resources.consent_submit
import com.neup.resources.consent_submit_failed
import com.neup.resources.consent_subtitle
import com.neup.resources.consent_terms
import com.neup.resources.consent_terms_changed
import com.neup.resources.consent_terms_open
import com.neup.resources.consent_title
import com.neup.resources.legal_privacy_policy
import com.neup.resources.login_callback_failed
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object ConsentScreenDimens {
    val webHorizontalPadding = 24.dp
    val webVerticalPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneVerticalPadding = 32.dp
    val headerItemSpacing = 24.dp
    val itemButtonSpacing = 20.dp
    val footerSpacing = 12.dp
    val footerDividerHeight = 12.dp
    val contentMaxWidth = 360.dp
}

@Composable
fun ConsentScreen(
    onNavigateBack: () -> Unit,
    onNavigateToNickname: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ConsentViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ConsentUiEvent.NavigateBack -> onNavigateBack()

                ConsentUiEvent.NavigateToNickname -> onNavigateToNickname()

                ConsentUiEvent.NavigateToLogin -> onNavigateToLogin()

                ConsentUiEvent.ShowLoginFailedSnackbar -> {
                    snackbar.show(getString(Res.string.login_callback_failed))
                }

                ConsentUiEvent.ShowSignupExpiredSnackbar -> {
                    snackbar.show(getString(Res.string.consent_signup_expired))
                }

                ConsentUiEvent.ShowTermsChangedSnackbar -> {
                    snackbar.show(getString(Res.string.consent_terms_changed))
                }

                ConsentUiEvent.ShowSubmitFailedSnackbar -> {
                    snackbar.show(getString(Res.string.consent_submit_failed))
                }

                ConsentUiEvent.ShowDeclineFailedSnackbar -> {
                    snackbar.show(getString(Res.string.consent_decline_failed))
                }

                ConsentUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }
            }
        }
    }

    ConsentContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ConsentContent(
    uiState: ConsentUiState,
    onAction: (ConsentUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val contentPadding = if (isPhone) {
        PaddingValues(
            horizontal = ConsentScreenDimens.phoneHorizontalPadding,
            vertical = ConsentScreenDimens.phoneVerticalPadding
        )
    } else {
        PaddingValues(
            horizontal = ConsentScreenDimens.webHorizontalPadding,
            vertical = ConsentScreenDimens.webVerticalPadding
        )
    }
    val verticalArrangement = if (isPhone) Arrangement.Top else Arrangement.Center
    val headerAlignment = if (isPhone) Alignment.Start else Alignment.CenterHorizontally

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(contentPadding),
        verticalArrangement = verticalArrangement,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.consent_title),
            modifier = Modifier
                .widthIn(max = ConsentScreenDimens.contentMaxWidth)
                .fillMaxWidth(),
            subtitle = stringResource(Res.string.consent_subtitle),
            horizontalAlignment = headerAlignment
        )

        Spacer(modifier = Modifier.height(ConsentScreenDimens.headerItemSpacing))
        Column(
            modifier = Modifier
                .widthIn(max = ConsentScreenDimens.contentMaxWidth)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ConsentCheckItem(
                checked = uiState.isOver14Checked,
                onCheckedChange = { onAction(ConsentUiAction.Over14Toggle(it)) },
                text = stringResource(Res.string.consent_over_14),
                isRequired = true
            )
            ConsentCheckItem(
                checked = uiState.isTermsChecked,
                onCheckedChange = { onAction(ConsentUiAction.TermsToggle(it)) },
                text = stringResource(Res.string.consent_terms),
                isRequired = true,
                linkText = stringResource(Res.string.consent_terms_open),
                onLinkClick = { onAction(ConsentUiAction.TermsClick) }
            )

            ConsentAnalyticsItem(
                checked = uiState.isAnalyticsChecked,
                onCheckedChange = { onAction(ConsentUiAction.AnalyticsToggle(it)) }
            )

            Spacer(modifier = Modifier.height(ConsentScreenDimens.itemButtonSpacing))
            NeupButton(
                text = stringResource(Res.string.consent_submit),
                onClick = { onAction(ConsentUiAction.SubmitClick) },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.isSubmitEnabled
            )

            ConsentFooterSection(
                isDeclineEnabled = !uiState.isRequesting,
                onPrivacyPolicyClick = { onAction(ConsentUiAction.PrivacyPolicyClick) },
                onDeclineClick = { onAction(ConsentUiAction.DeclineClick) }
            )
        }
    }
}

@Composable
private fun ConsentFooterSection(
    isDeclineEnabled: Boolean,
    onPrivacyPolicyClick: () -> Unit,
    onDeclineClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ConsentScreenDimens.footerSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LoginTextLink(
            text = stringResource(Res.string.legal_privacy_policy),
            onClick = onPrivacyPolicyClick
        )

        VerticalDivider(
            modifier = Modifier.height(ConsentScreenDimens.footerDividerHeight),
            color = NeupTheme.colors.borderDefault
        )

        LoginTextLink(
            text = stringResource(Res.string.consent_decline),
            onClick = onDeclineClick,
            enabled = isDeclineEnabled
        )
    }
}

@Preview(name = "웹사이트, 필수만 체크")
@Composable
private fun ConsentContentWebPreview() {
    NeupTheme {
        ConsentContent(
            uiState = ConsentUiState(
                termsVersion = 1,
                isOver14Checked = true,
                isTermsChecked = true
            ),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰, 체크하기 전")
@Composable
private fun ConsentContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        ConsentContent(
            uiState = ConsentUiState(termsVersion = 1),
            onAction = {}
        )
    }
}