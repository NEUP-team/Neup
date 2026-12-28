package com.neup.presentation.ui.reaction

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.model.LoginState
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.dropUnlessResumedWith
import com.neup.presentation.ui.component.NeupLoginRequired
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen
import com.neup.presentation.ui.feed.relatedposts.RelatedPostsScreen
import com.neup.presentation.ui.postwrite.PostWriteScreen
import com.neup.presentation.ui.postwrite.model.PostWriteMode
import com.neup.resources.Res
import com.neup.resources.menu_reaction
import com.neup.resources.reaction_login_guide
import org.jetbrains.compose.resources.stringResource

fun NavGraphBuilder.reactionGraph(
    loginState: () -> LoginState,
    isLoginGuideVisible: () -> Boolean,
    onNavigateToLogin: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onLoginGuideRequest: () -> Unit,
    onNavigateBackToPostDetail: (Long) -> Unit
) {
    composable<AppRoute.Reaction> {
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.menu_reaction),
            guideMessage = stringResource(Res.string.reaction_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() }
        ) {
            ReactionScreen(
                onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                    onNavigateToPostDetail(postId)
                }
            )
        }
    }

    composable<AppRoute.ReactionPostDetail> {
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

    composable<AppRoute.ReactionPostEdit> {
        PostWriteScreen(
            mode = PostWriteMode.EDIT,
            onNavigateToPostDetail = onNavigateBackToPostDetail,
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() },
            onLoginGuideRequest = onLoginGuideRequest
        )
    }

    composable<AppRoute.ReactionRelatedPosts> {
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