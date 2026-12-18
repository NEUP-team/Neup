package com.neup.presentation.ui.feed

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.dropUnlessResumedWith
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen

fun NavGraphBuilder.feedGraph(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToFeed: () -> Unit
) {
    composable<AppRoute.Feed> {
        FeedScreen(
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            }
        )
    }

    composable<AppRoute.PostDetail> {
        PostDetailScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }
}