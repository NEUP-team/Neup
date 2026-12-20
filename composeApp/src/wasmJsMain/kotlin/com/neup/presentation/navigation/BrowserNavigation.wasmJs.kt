package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.bindToBrowserNavigation
import androidx.navigation.navOptions
import androidx.savedstate.read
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

        navController.bindToBrowserNavigation { entry -> entry.toAddressRoute(addressRoute) }
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    override fun replaceCurrentEntryOnNextNavigation() {
        window.history.replaceState(data = null, title = "", url = window.location.href)
    }
}

private fun NavController.navigateToAddressRoute(route: String) {
    val clearStackOptions = navOptions {
        popUpTo(graph.id) {
            inclusive = true
        }
    }

    try {
        navigate(route, clearStackOptions)
    } catch (_: IllegalArgumentException) {
        navigate(AppRoute.NotFound, clearStackOptions)
    }
}

private fun NavBackStackEntry.toAddressRoute(initialAddressRoute: String): String {
    if (!destination.hasRoute(AppRoute.NotFound::class)) {
        return routeWithArguments()
    }

    val currentAddressRoute = window.location.pathname.removePrefix(APP_BASE_PATH)
    return currentAddressRoute.ifEmpty { initialAddressRoute }
}

private fun NavBackStackEntry.routeWithArguments(): String {
    val route = destination.route ?: return ""
    val argumentValues = arguments?.read { toMap() }.orEmpty()

    return destination.arguments.keys.fold(route) { filledRoute, name ->
        filledRoute.replace("{$name}", argumentValues[name].toString())
    }
}