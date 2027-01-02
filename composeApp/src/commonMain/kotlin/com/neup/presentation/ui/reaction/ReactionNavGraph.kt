package com.neup.presentation.ui.reaction

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.model.LoginState
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.runIfResumed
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
    onNavigateToLogin: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToMyReports: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onNavigateBackToPostDetail: (Long) -> Unit
) {
    composable<AppRoute.Reaction> { entry ->
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.menu_reaction),
            guideMessage = stringResource(Res.string.reaction_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() }
        ) {
            ReactionScreen(
                onNavigateToPostDetail = { postId ->
                    entry.runIfResumed { onNavigateToPostDetail(postId) }
                },
                onNavigateToMyReports = dropUnlessResumed { onNavigateToMyReports() }
            )
        }
    }

    composable<AppRoute.ReactionPostDetail> { entry ->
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

    composable<AppRoute.ReactionPostEdit> {
        PostWriteScreen(
            mode = PostWriteMode.EDIT,
            onNavigateToPostDetail = onNavigateBackToPostDetail,
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }

    composable<AppRoute.ReactionRelatedPosts> { entry ->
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