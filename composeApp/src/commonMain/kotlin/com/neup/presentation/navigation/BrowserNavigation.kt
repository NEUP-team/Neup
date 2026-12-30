package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController

interface BrowserNavigation {
    val isBackStackFull: Boolean

    val canNavigateBack: Boolean?

    val isLoginFailed: Boolean

    val isSignupRequired: Boolean

    val isAccountRestored: Boolean

    suspend fun bind(
        navController: NavController,
        leaveConfirmation: LeaveConfirmation
    )

    fun navigateBack()

    fun replaceCurrentEntryOnNextNavigation()

    fun saveReturnRoute()

    fun navigateToReturnRoute(navController: NavController): Boolean
}

@Composable
expect fun rememberBrowserNavigation(): BrowserNavigation