package com.neup.presentation.ui.notfound

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute

fun NavGraphBuilder.notFoundGraph(onFeedClick: () -> Unit) {
    composable<AppRoute.NotFound> {
        NotFoundScreen(onFeedClick = onFeedClick)
    }
}