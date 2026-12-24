package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController

interface BrowserNavigation {
    val isBackStackFull: Boolean

    val canNavigateBack: Boolean?

    suspend fun bind(
        navController: NavController,
        leaveConfirmation: LeaveConfirmation
    )

    fun navigateBack()

    fun replaceCurrentEntryOnNextNavigation()
}

@Composable
expect fun rememberBrowserNavigation(): BrowserNavigation