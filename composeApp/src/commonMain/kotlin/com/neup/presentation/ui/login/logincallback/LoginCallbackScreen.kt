package com.neup.presentation.ui.login.logincallback

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.login.logincallback.model.LoginCallbackUiEvent
import com.neup.presentation.ui.model.ViolatedRule
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.login_callback_failed
import com.neup.resources.login_callback_message
import com.neup.resources.login_callback_restored
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun LoginCallbackScreen(
    isLoginFailed: Boolean,
    isSignupRequired: Boolean,
    isAccountRestored: Boolean,
    isAccountSuspended: Boolean,
    violatedRule: ViolatedRule,
    onNavigateToReturnRoute: () -> Unit,
    onNavigateToConsent: () -> Unit,
    onNavigateToNickname: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginCallbackViewModel = koinViewModel(
        parameters = {
            parametersOf(
                isLoginFailed,
                isSignupRequired,
                isAccountRestored,
                isAccountSuspended,
                violatedRule
            )
        }
    )
) {
    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                LoginCallbackUiEvent.NavigateToReturnRoute -> onNavigateToReturnRoute()

                LoginCallbackUiEvent.NavigateToConsent -> onNavigateToConsent()

                LoginCallbackUiEvent.NavigateToNickname -> onNavigateToNickname()

                LoginCallbackUiEvent.NavigateToLogin -> onNavigateToLogin()

                LoginCallbackUiEvent.ShowLoginFailedSnackbar -> {
                    snackbar.show(getString(Res.string.login_callback_failed))
                }

                LoginCallbackUiEvent.ShowAccountRestoredSnackbar -> {
                    snackbar.show(getString(Res.string.login_callback_restored))
                }
            }
        }
    }

    LoginCallbackContent(modifier = modifier)
}

@Composable
private fun LoginCallbackContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(Res.string.login_callback_message),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodyLgRegular
        )
    }
}

@Preview
@Composable
private fun LoginCallbackContentPreview() {
    NeupTheme {
        LoginCallbackContent()
    }
}