package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.neup.presentation.ui.model.ViolatedRule

interface BrowserNavigation {
    val isBackStackFull: Boolean

    val canNavigateBack: Boolean?

    val isLoginFailed: Boolean

    val isSignupRequired: Boolean

    val isAccountRestored: Boolean

    val isAccountSuspended: Boolean

    val violatedRule: ViolatedRule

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