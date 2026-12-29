package com.neup.presentation.ui.login

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.login.logincallback.LoginCallbackScreen
import com.neup.presentation.ui.login.nickname.NicknameScreen
import com.neup.presentation.ui.login.nickname.model.NicknameMode

fun NavGraphBuilder.loginGraph(
    isLoginFailed: () -> Boolean,
    isAccountRestored: () -> Boolean,
    onNavigateToReturnRouteOrFeed: () -> Unit,
    onNavigateToNickname: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToReturnRouteOrMyPage: () -> Unit
) {
    composable<AppRoute.Login> { LoginScreen() }

    composable<AppRoute.LoginCallback> {
        LoginCallbackScreen(
            isLoginFailed = isLoginFailed(),
            isAccountRestored = isAccountRestored(),
            onNavigateToReturnRoute = onNavigateToReturnRouteOrFeed,
            onNavigateToNickname = onNavigateToNickname,
            onNavigateToLogin = onNavigateToLogin
        )
    }

    composable<AppRoute.Nickname> {
        NicknameScreen(
            mode = NicknameMode.SET,
            onNavigateBack = onNavigateToReturnRouteOrMyPage,
            onNavigateToLogin = onNavigateToLogin
        )
    }
}