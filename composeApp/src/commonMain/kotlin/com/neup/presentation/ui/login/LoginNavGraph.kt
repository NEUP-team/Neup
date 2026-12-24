package com.neup.presentation.ui.login

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.login.logincallback.LoginCallbackScreen
import com.neup.presentation.ui.login.nickname.NicknameScreen

fun NavGraphBuilder.loginGraph(
    isLoginFailed: () -> Boolean,
    onNavigateToReturnRouteOrFeed: () -> Unit,
    onNavigateToNickname: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToReturnRouteOrMyPage: () -> Unit
) {
    composable<AppRoute.Login> { LoginScreen() }

    composable<AppRoute.LoginCallback> {
        LoginCallbackScreen(
            isLoginFailed = isLoginFailed(),
            onNavigateToReturnRoute = onNavigateToReturnRouteOrFeed,
            onNavigateToNickname = onNavigateToNickname,
            onNavigateToLogin = onNavigateToLogin
        )
    }

    composable<AppRoute.Nickname> {
        NicknameScreen(
            onNavigateToReturnRoute = onNavigateToReturnRouteOrMyPage,
            onNavigateToLogin = onNavigateToLogin
        )
    }
}