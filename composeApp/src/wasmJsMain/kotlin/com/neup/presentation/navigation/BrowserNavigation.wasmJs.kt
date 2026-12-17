package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.NavController
import androidx.navigation.bindToBrowserNavigation
import kotlinx.browser.window
import kotlin.js.ExperimentalWasmJsInterop

private const val APP_BASE_PATH = "/"

@Composable
actual fun rememberBrowserNavigation(): BrowserNavigation = remember { WebBrowserNavigation() }

private class WebBrowserNavigation : BrowserNavigation {
    @OptIn(ExperimentalBrowserHistoryApi::class, ExperimentalWasmJsInterop::class)
    override suspend fun bind(navController: NavController) {
        val addressRoute = window.location.pathname.removePrefix(APP_BASE_PATH)
        window.history.replaceState(null, "", APP_BASE_PATH)
        if (addressRoute.isNotEmpty()) {
            navController.navigateToAddressRoute(addressRoute)
        }

        navController.bindToBrowserNavigation { entry -> entry.destination.route ?: "" }
    }
}

private fun NavController.navigateToAddressRoute(route: String) {
    try {
        navigate(route) {
            popUpTo(graph.id) {
                inclusive = true
            }
        }
    } catch (_: IllegalArgumentException) {
        return
    }
}