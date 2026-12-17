package com.neup.presentation.ui.feed

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute

fun NavGraphBuilder.feedGraph() {
    composable<AppRoute.Feed> {
        FeedScreen()
    }
}