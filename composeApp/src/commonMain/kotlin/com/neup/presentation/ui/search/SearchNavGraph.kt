package com.neup.presentation.ui.search

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute

fun NavGraphBuilder.searchGraph() {
    composable<AppRoute.Search> { SearchScreen() }
}