package com.neup.presentation.ui.login

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.login.logincallback.LoginCallbackScreen

fun NavGraphBuilder.loginGraph(
    isLoginFailed: () -> Boolean,
    onNavigateToReturnRouteOrFeed: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    composable<AppRoute.Login> { LoginScreen() }

    composable<AppRoute.LoginCallback> {
        LoginCallbackScreen(
            isLoginFailed = isLoginFailed(),
            onNavigateToReturnRoute = onNavigateToReturnRouteOrFeed,
            onNavigateToLogin = onNavigateToLogin
        )
    }
}