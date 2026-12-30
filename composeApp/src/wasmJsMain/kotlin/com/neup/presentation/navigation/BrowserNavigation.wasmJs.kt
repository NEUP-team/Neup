package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.bindToBrowserNavigation
import androidx.navigation.navOptions
import androidx.savedstate.read
import com.neup.presentation.ui.model.ViolatedRule
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import org.w3c.dom.PopStateEvent
import org.w3c.dom.PopStateEventInit
import org.w3c.dom.events.Event
import org.w3c.dom.url.URLSearchParams
import kotlin.js.ExperimentalWasmJsInterop

private const val APP_BASE_PATH = "/"
private const val LOGIN_ERROR_PARAMETER = "error"
private const val SIGNUP_REQUIRED_PARAMETER = "signupRequired"
private const val ACCOUNT_RESTORED_PARAMETER = "restored"
private const val VIOLATED_RULE_PARAMETER = "violatedRule"
private const val ACCOUNT_SUSPENDED_ERROR = "ACCOUNT_SUSPENDED"
private const val RETURN_ROUTE_KEY = "neup.returnRoute"
private const val MAX_BACK_STACK_SIZE = 50
private const val POP_STATE_EVENT = "popstate"
private const val BEFORE_UNLOAD_EVENT = "beforeunload"
private const val VISIBILITY_CHANGE_EVENT = "visibilitychange"
private const val FOCUS_EVENT = "focus"

@Composable
actual fun rememberBrowserNavigation(): BrowserNavigation = remember { WebBrowserNavigation() }

private class WebBrowserNavigation : BrowserNavigation {
    private var leaveEntry: BrowserHistoryEntry? = null
    private var isRedispatchingPopState = false
    private var isNavigatingBack = false

    override val isBackStackFull: Boolean
        get() = savedRoutes().size >= MAX_BACK_STACK_SIZE

    override val canNavigateBack: Boolean?
        get() = canGoBackInBrowser()?.toBoolean()

    override var isLoginFailed = false
        private set

    override var isSignupRequired = false
        private set

    override var isAccountRestored = false
        private set

    override var isAccountSuspended = false
        private set

    override var violatedRule = ViolatedRule.UNKNOWN
        private set

    @OptIn(ExperimentalBrowserHistoryApi::class, ExperimentalWasmJsInterop::class)
    override suspend fun bind(
        navController: NavController,
        leaveConfirmation: LeaveConfirmation
    ) {
        val addressRoute = window.location.pathname.removePrefix(APP_BASE_PATH)
        val savedRoutes = savedRoutes()
        val addressParameters = URLSearchParams(window.location.search.toJsString())
        isLoginFailed = addressParameters.has(LOGIN_ERROR_PARAMETER)
        isSignupRequired = addressParameters.has(SIGNUP_REQUIRED_PARAMETER)
        isAccountRestored = addressParameters.has(ACCOUNT_RESTORED_PARAMETER)
        isAccountSuspended = addressParameters.get(LOGIN_ERROR_PARAMETER) == ACCOUNT_SUSPENDED_ERROR
        violatedRule = ViolatedRule.from(addressParameters.get(VIOLATED_RULE_PARAMETER))
        window.history.replaceState(data = null, title = "", url = APP_BASE_PATH)
        if (addressRoute.isEmpty()) {
            navController.navigateToMenu(MenuItem.FEED)
        } else {
            val isSavedStack = savedRoutes.lastOrNull() == addressRoute
            val routes = if (isSavedStack) savedRoutes else listOf(addressRoute)
            navController.navigateToRoutes(routes)
        }

        val popStateListener: (Event) -> Unit = { event ->
            if (isNavigatingBack) {
                isNavigatingBack = false
            } else {
                confirmPopState(event as PopStateEvent, leaveConfirmation)
            }
        }
        val beforeUnloadListener: (Event) -> Unit = { event ->
            if (leaveConfirmation.isRequired) {
                event.preventDefault()
            }
        }
        val visibilityChangeListener: (Event) -> Unit = { _ ->
            if (document.hasFocus()) {
                window.dispatchEvent(Event(FOCUS_EVENT))
            }
        }
        window.addEventListener(POP_STATE_EVENT, popStateListener, true)
        window.addEventListener(BEFORE_UNLOAD_EVENT, beforeUnloadListener)
        window.addEventListener(VISIBILITY_CHANGE_EVENT, visibilityChangeListener)

        try {
            coroutineScope {
                launch { recordLeaveEntry(leaveConfirmation) }

                navController.bindToBrowserNavigation { entry ->
                    entry.toAddressRoute(addressRoute)
                }
            }
        } finally {
            window.removeEventListener(POP_STATE_EVENT, popStateListener, true)
            window.removeEventListener(BEFORE_UNLOAD_EVENT, beforeUnloadListener)
            window.removeEventListener(VISIBILITY_CHANGE_EVENT, visibilityChangeListener)
        }
    }

    override fun navigateBack() {
        if (isNavigatingBack) return

        isNavigatingBack = true
        window.history.back()
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    override fun replaceCurrentEntryOnNextNavigation() {
        window.history.replaceState(data = null, title = "", url = window.location.href)
    }

    override fun saveReturnRoute() {
        val addressRoute = window.location.pathname.removePrefix(APP_BASE_PATH)
        window.sessionStorage.setItem(RETURN_ROUTE_KEY, addressRoute)
    }

    override fun navigateToReturnRoute(navController: NavController): Boolean {
        val returnRoute = window.sessionStorage.getItem(RETURN_ROUTE_KEY) ?: return false

        window.sessionStorage.removeItem(RETURN_ROUTE_KEY)
        replaceCurrentEntryOnNextNavigation()
        navController.navigateToRoutes(listOf(returnRoute))
        return true
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    private suspend fun recordLeaveEntry(leaveConfirmation: LeaveConfirmation) {
        snapshotFlow { leaveConfirmation.isRequired }
            .filter { isRequired -> isRequired }
            .collect {
                leaveEntry = BrowserHistoryEntry(
                    state = window.history.state,
                    url = window.location.href
                )
            }
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    private fun confirmPopState(
        event: PopStateEvent,
        leaveConfirmation: LeaveConfirmation
    ) {
        if (isRedispatchingPopState || !leaveConfirmation.isRequired) return
        val entry = leaveEntry ?: return

        event.stopImmediatePropagation()
        val poppedState = event.state
        leaveConfirmation.requestLeave(
            onCancel = {
                window.history.pushState(data = entry.state, title = "", url = entry.url)
            },
            leave = { redispatchPopState(poppedState) }
        )
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    private fun redispatchPopState(state: JsAny?) {
        val popStateEvent = PopStateEvent(POP_STATE_EVENT, PopStateEventInit(state = state))

        isRedispatchingPopState = true
        window.dispatchEvent(popStateEvent)
        isRedispatchingPopState = false
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private class BrowserHistoryEntry(
    val state: JsAny?,
    val url: String
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun canGoBackInBrowser(): JsBoolean? =
    js("window.navigation ? window.navigation.canGoBack : null")

@OptIn(ExperimentalWasmJsInterop::class)
private fun savedRoutes(): List<String> = window.history.state?.toString()?.lines().orEmpty()

private fun NavController.navigateToRoutes(routes: List<String>) {
    val clearStackOptions = navOptions {
        popUpTo(graph.id) {
            inclusive = true
        }
    }

    try {
        navigate(routes.first(), clearStackOptions)
        routes.drop(1).forEach { route -> navigate(route) }
    } catch (_: IllegalArgumentException) {
        navigate(AppRoute.NotFound, clearStackOptions)
    }

    if (currentDestination?.hasRoute(AppRoute.Start::class) == true) {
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
    val argumentValues = arguments?.read { toMap() } ?: emptyMap()

    return destination.arguments.keys.fold(route) { filledRoute, name ->
        filledRoute.replace("{$name}", argumentValues[name].toString())
    }
}