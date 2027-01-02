package com.neup.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute

fun NavController.navigateToMenu(item: MenuItem) {
    navigate(item.route) {
        popUpTo(graph.id) {
            inclusive = true
        }
    }
}

fun NavController.navigateWithinLimit(
    route: AppRoute,
    browserNavigation: BrowserNavigation
) {
    val isBackStackFull = browserNavigation.isBackStackFull

    navigate(route) {
        if (isBackStackFull) {
            popUpTo(graph.id) {
                inclusive = true
            }
        }
    }
}

fun NavController.navigateBackOrTo(
    route: AppRoute,
    browserNavigation: BrowserNavigation
) {
    val canNavigateBack = browserNavigation.canNavigateBack ?: (previousBackStackEntry != null)

    if (canNavigateBack) {
        browserNavigation.navigateBack()
    } else {
        browserNavigation.replaceCurrentEntryOnNextNavigation()
        navigate(route) {
            popUpTo(graph.id) {
                inclusive = true
            }
        }
    }
}

fun NavController.replaceCurrentWith(
    route: AppRoute,
    browserNavigation: BrowserNavigation
) {
    browserNavigation.replaceCurrentEntryOnNextNavigation()
    navigate(route) {
        currentDestination?.let { destination ->
            popUpTo(destination.id) {
                inclusive = true
            }
        }
    }
}

fun NavDestination.menuItem(): MenuItem? = when {
    hasRoute(AppRoute.MyThanks::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.MyPosts::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.MyBookmarks::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.MyComments::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.Settings::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.NicknameEdit::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.MyReports::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.PostDetail::class) -> MenuItem.FEED
    hasRoute(AppRoute.SearchPostDetail::class) -> MenuItem.SEARCH
    hasRoute(AppRoute.MyPagePostDetail::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.MyPageCommentPostDetail::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.ReactionPostDetail::class) -> MenuItem.REACTION
    hasRoute(AppRoute.PostEdit::class) -> MenuItem.FEED
    hasRoute(AppRoute.SearchPostEdit::class) -> MenuItem.SEARCH
    hasRoute(AppRoute.MyPagePostEdit::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.ReactionPostEdit::class) -> MenuItem.REACTION
    hasRoute(AppRoute.RelatedPosts::class) -> MenuItem.FEED
    hasRoute(AppRoute.SearchRelatedPosts::class) -> MenuItem.SEARCH
    hasRoute(AppRoute.MyPageRelatedPosts::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.ReactionRelatedPosts::class) -> MenuItem.REACTION
    else -> MenuItem.entries.firstOrNull { item -> hasRoute(item.route::class) }
}

fun NavDestination.isLoginRoute(): Boolean =
    hasRoute(AppRoute.Login::class) || hasRoute(AppRoute.LoginCallback::class)

fun NavDestination.isConsentRoute(): Boolean = hasRoute(AppRoute.Consent::class)