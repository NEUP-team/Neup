package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController

interface BrowserNavigation {
    suspend fun bind(navController: NavController)

    fun replaceCurrentEntryOnNextNavigation()
}

@Composable
expect fun rememberBrowserNavigation(): BrowserNavigation