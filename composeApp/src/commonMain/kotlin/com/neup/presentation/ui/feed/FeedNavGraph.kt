package com.neup.presentation.ui.feed

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen

fun NavGraphBuilder.feedGraph(
    onNavigateBack: () -> Unit,
    onNavigateToFeed: () -> Unit
) {
    composable<AppRoute.Feed> {
        FeedScreen()
    }

    composable<AppRoute.PostDetail> {
        PostDetailScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToFeed = onNavigateToFeed
        )
    }
}