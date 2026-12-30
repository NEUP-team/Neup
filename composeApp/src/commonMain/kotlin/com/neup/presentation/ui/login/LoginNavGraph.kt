package com.neup.presentation.ui.login

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.login.consent.ConsentScreen
import com.neup.presentation.ui.login.logincallback.LoginCallbackScreen
import com.neup.presentation.ui.login.nickname.NicknameScreen
import com.neup.presentation.ui.login.nickname.model.NicknameMode
import com.neup.presentation.ui.model.ViolatedRule

fun NavGraphBuilder.loginGraph(
    isLoginFailed: () -> Boolean,
    isSignupRequired: () -> Boolean,
    isAccountRestored: () -> Boolean,
    isAccountSuspended: () -> Boolean,
    violatedRule: () -> ViolatedRule,
    onNavigateToReturnRouteOrFeed: () -> Unit,
    onNavigateToConsent: () -> Unit,
    onNavigateToNickname: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateBackFromConsent: () -> Unit,
    onNavigateToReturnRouteOrMyPage: () -> Unit
) {
    composable<AppRoute.Login> { LoginScreen() }

    composable<AppRoute.LoginCallback> {
        LoginCallbackScreen(
            isLoginFailed = isLoginFailed(),
            isSignupRequired = isSignupRequired(),
            isAccountRestored = isAccountRestored(),
            isAccountSuspended = isAccountSuspended(),
            violatedRule = violatedRule(),
            onNavigateToReturnRoute = onNavigateToReturnRouteOrFeed,
            onNavigateToConsent = onNavigateToConsent,
            onNavigateToNickname = onNavigateToNickname,
            onNavigateToLogin = onNavigateToLogin
        )
    }

    composable<AppRoute.Consent> {
        ConsentScreen(
            onNavigateBack = onNavigateBackFromConsent,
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