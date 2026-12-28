package com.neup.presentation.ui.feed

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.dropUnlessResumedWith
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen
import com.neup.presentation.ui.feed.relatedposts.RelatedPostsScreen
import com.neup.presentation.ui.postwrite.PostWriteScreen
import com.neup.presentation.ui.postwrite.model.PostWriteMode

fun NavGraphBuilder.feedGraph(
    isLoginGuideVisible: () -> Boolean,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onLoginGuideRequest: () -> Unit,
    onNavigateBackToPostDetail: (Long) -> Unit
) {
    composable<AppRoute.Feed> {
        FeedScreen(
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            },
            onLoginGuideRequest = onLoginGuideRequest
        )
    }

    composable<AppRoute.PostDetail> {
        PostDetailScreen(
            isLoginGuideVisible = isLoginGuideVisible(),
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToPostEdit = dropUnlessResumedWith { postId -> onNavigateToPostEdit(postId) },
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            },
            onNavigateToRelatedPosts = dropUnlessResumedWith { postId ->
                onNavigateToRelatedPosts(postId)
            },
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() },
            onLoginGuideRequest = onLoginGuideRequest
        )
    }

    composable<AppRoute.PostEdit> {
        PostWriteScreen(
            mode = PostWriteMode.EDIT,
            onNavigateToPostDetail = onNavigateBackToPostDetail,
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() },
            onLoginGuideRequest = onLoginGuideRequest
        )
    }

    composable<AppRoute.RelatedPosts> {
        RelatedPostsScreen(
            onNavigateBackToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateBackToPostDetail(postId)
            },
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            },
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }
}