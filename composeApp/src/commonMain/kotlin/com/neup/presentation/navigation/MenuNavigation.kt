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

fun NavDestination.menuItem(): MenuItem? =
    MenuItem.entries.firstOrNull { item -> hasRoute(item.route::class) }