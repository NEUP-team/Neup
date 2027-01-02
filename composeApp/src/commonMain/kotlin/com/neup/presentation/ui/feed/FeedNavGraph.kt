package com.neup.presentation.ui.feed

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.runIfResumed
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen
import com.neup.presentation.ui.feed.relatedposts.RelatedPostsScreen
import com.neup.presentation.ui.postwrite.PostWriteScreen
import com.neup.presentation.ui.postwrite.model.PostWriteMode

fun NavGraphBuilder.feedGraph(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onNavigateBackToPostDetail: (Long) -> Unit
) {
    composable<AppRoute.Feed> { entry ->
        FeedScreen(
            onNavigateToPostDetail = { postId ->
                entry.runIfResumed { onNavigateToPostDetail(postId) }
            }
        )
    }

    composable<AppRoute.PostDetail> { entry ->
        PostDetailScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToPostEdit = { postId ->
                entry.runIfResumed { onNavigateToPostEdit(postId) }
            },
            onNavigateToPostDetail = { postId ->
                entry.runIfResumed { onNavigateToPostDetail(postId) }
            },
            onNavigateToRelatedPosts = { postId ->
                entry.runIfResumed { onNavigateToRelatedPosts(postId) }
            },
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }

    composable<AppRoute.PostEdit> {
        PostWriteScreen(
            mode = PostWriteMode.EDIT,
            onNavigateToPostDetail = onNavigateBackToPostDetail,
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }

    composable<AppRoute.RelatedPosts> { entry ->
        RelatedPostsScreen(
            onNavigateBackToPostDetail = { postId ->
                entry.runIfResumed { onNavigateBackToPostDetail(postId) }
            },
            onNavigateToPostDetail = { postId ->
                entry.runIfResumed { onNavigateToPostDetail(postId) }
            },
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }
}