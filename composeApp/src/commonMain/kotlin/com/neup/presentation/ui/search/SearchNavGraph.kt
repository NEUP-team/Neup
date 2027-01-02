package com.neup.presentation.ui.search

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.runIfResumed
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen
import com.neup.presentation.ui.feed.relatedposts.RelatedPostsScreen
import com.neup.presentation.ui.postwrite.PostWriteScreen
import com.neup.presentation.ui.postwrite.model.PostWriteMode

fun NavGraphBuilder.searchGraph(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onNavigateBackToPostDetail: (Long) -> Unit
) {
    composable<AppRoute.Search> { entry ->
        SearchScreen(
            onNavigateToPostDetail = { postId ->
                entry.runIfResumed { onNavigateToPostDetail(postId) }
            }
        )
    }

    composable<AppRoute.SearchPostDetail> { entry ->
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

    composable<AppRoute.SearchPostEdit> {
        PostWriteScreen(
            mode = PostWriteMode.EDIT,
            onNavigateToPostDetail = onNavigateBackToPostDetail,
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }

    composable<AppRoute.SearchRelatedPosts> { entry ->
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