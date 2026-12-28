package com.neup.presentation.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.login.component.LoginProviderButton
import com.neup.presentation.ui.login.model.LoginProvider
import com.neup.presentation.ui.login.model.LoginUiAction
import com.neup.presentation.ui.login.model.LoginUiEvent
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.login_guide_message
import com.neup.resources.login_headline
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object LoginScreenDimens {
    val webHorizontalPadding = 24.dp
    val webVerticalPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneVerticalPadding = 32.dp
    val headerButtonSpacing = 32.dp
    val buttonSpacing = 10.dp
    val contentMaxWidth = 360.dp
}

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = koinViewModel()
) {
    val loginProviderNavigation = rememberLoginProviderNavigation()

    LaunchedEffect(viewModel, loginProviderNavigation) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is LoginUiEvent.NavigateToProvider -> {
                    loginProviderNavigation.navigateToProvider(event.provider)
                }
            }
        }
    }

    LoginContent(
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun LoginContent(
    onAction: (LoginUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val contentPadding = if (isPhone) {
        PaddingValues(
            horizontal = LoginScreenDimens.phoneHorizontalPadding,
            vertical = LoginScreenDimens.phoneVerticalPadding
        )
    } else {
        PaddingValues(
            horizontal = LoginScreenDimens.webHorizontalPadding,
            vertical = LoginScreenDimens.webVerticalPadding
        )
    }
    val verticalArrangement = if (isPhone) Arrangement.SpaceBetween else Arrangement.Center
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
            title = stringResource(Res.string.login_headline),
            modifier = Modifier
                .widthIn(max = LoginScreenDimens.contentMaxWidth)
                .fillMaxWidth()
                .padding(bottom = LoginScreenDimens.headerButtonSpacing),
            subtitle = stringResource(Res.string.login_guide_message),
            horizontalAlignment = headerAlignment
        )

        Column(
            modifier = Modifier
                .widthIn(max = LoginScreenDimens.contentMaxWidth)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(LoginScreenDimens.buttonSpacing)
        ) {
            LoginProvider.entries.forEach { provider ->
                LoginProviderButton(
                    provider = provider,
                    onClick = { onAction(LoginUiAction.ProviderClick(provider)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun LoginContentWebPreview() {
    NeupTheme {
        LoginContent(onAction = {})
    }
}

@Preview(name = "휴대폰")
@Composable
private fun LoginContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        LoginContent(onAction = {})
    }
}