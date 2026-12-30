package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.login_title
import org.jetbrains.compose.resources.stringResource

private object NeupLoginRequiredDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBackTopPadding = 24.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBackTopPadding = 16.dp
}

@Composable
fun NeupLoginRequired(
    loginState: LoginState,
    title: String,
    guideMessage: String,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    when (loginState) {
        LoginState.Checking -> {
            NeupLoginRequiredPage(
                title = title,
                onBackClick = onBackClick,
                modifier = modifier
            )
        }

        LoginState.LoggedOut, is LoginState.ConsentRequired -> {
            NeupLoginRequiredPage(
                title = title,
                onBackClick = onBackClick,
                modifier = modifier
            ) {
                NeupEmptyPlaceholder(
                    message = guideMessage,
                    actionText = stringResource(Res.string.login_title),
                    onActionClick = onLoginClick
                )
            }
        }

        is LoginState.LoggedIn -> content()
    }
}

@Composable
private fun NeupLoginRequiredPage(
    title: String,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val horizontalPadding = if (isPhone) {
        NeupLoginRequiredDimens.phoneHorizontalPadding
    } else {
        NeupLoginRequiredDimens.webHorizontalPadding
    }
    val topPadding = topPadding(isPhone = isPhone, hasBackButton = onBackClick != null)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = horizontalPadding, top = topPadding, end = horizontalPadding)
    ) {
        NeupPageHeader(
            title = title,
            onBackClick = onBackClick
        )

        content()
    }
}

private fun topPadding(isPhone: Boolean, hasBackButton: Boolean): Dp =
    when {
        isPhone && hasBackButton -> NeupLoginRequiredDimens.phoneBackTopPadding
        isPhone -> NeupLoginRequiredDimens.phoneTopPadding
        hasBackButton -> NeupLoginRequiredDimens.webBackTopPadding
        else -> NeupLoginRequiredDimens.webTopPadding
    }

@Preview(name = "로그인하지 않음")
@Composable
private fun NeupLoginRequiredLoggedOutPreview() {
    NeupTheme {
        NeupLoginRequired(
            loginState = LoginState.LoggedOut,
            title = "나의 최애들",
            guideMessage = "로그인하면 내가 소개한 최애와 담아 둔 최애를 볼 수 있어요.",
            onLoginClick = {}
        ) {
            Text(text = "본문")
        }
    }
}

@Preview(name = "로그인하지 않음, 휴대폰, 뒤로 버튼")
@Composable
private fun NeupLoginRequiredPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NeupLoginRequired(
            loginState = LoginState.LoggedOut,
            title = "내가 소개한 것",
            guideMessage = "로그인하면 내가 소개한 최애와 담아 둔 최애를 볼 수 있어요.",
            onLoginClick = {},
            onBackClick = {}
        ) {
            Text(text = "본문")
        }
    }
}

@Preview(name = "로그인함")
@Composable
private fun NeupLoginRequiredLoggedInPreview() {
    NeupTheme {
        NeupLoginRequired(
            loginState = LoginState.LoggedIn(
                userId = 1L,
                nickname = "뜨개구리",
                isNicknameConfirmed = true
            ),
            title = "나의 최애들",
            guideMessage = "로그인하면 내가 소개한 최애와 담아 둔 최애를 볼 수 있어요.",
            onLoginClick = {}
        ) {
            Text(text = "본문")
        }
    }
}