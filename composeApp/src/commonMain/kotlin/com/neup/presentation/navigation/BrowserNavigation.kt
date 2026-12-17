package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController

interface BrowserNavigation {
    suspend fun bind(navController: NavController)
}

@Composable
expect fun rememberBrowserNavigation(): BrowserNavigation