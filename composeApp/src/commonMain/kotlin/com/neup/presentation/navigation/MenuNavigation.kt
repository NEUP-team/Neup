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

fun NavController.navigateBackOrToMenu(item: MenuItem) {
    if (previousBackStackEntry != null) {
        popBackStack()
    } else {
        navigateToMenu(item)
    }
}

fun NavDestination.menuItem(): MenuItem? = when {
    hasRoute(AppRoute.PostDetail::class) -> MenuItem.FEED
    hasRoute(AppRoute.MyPagePostDetail::class) -> MenuItem.MY_PAGE
    hasRoute(AppRoute.ReactionPostDetail::class) -> MenuItem.REACTION
    else -> MenuItem.entries.firstOrNull { item -> hasRoute(item.route::class) }
}