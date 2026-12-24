package com.neup.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.neup.presentation.AppViewModel
import com.neup.presentation.ui.component.NeupMenuScaffold
import com.neup.presentation.ui.feed.feedGraph
import com.neup.presentation.ui.mypage.myPageGraph
import com.neup.presentation.ui.notfound.notFoundGraph
import com.neup.presentation.ui.postwrite.postWriteGraph
import com.neup.presentation.ui.reaction.reactionGraph
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavigation(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val browserNavigation = rememberBrowserNavigation()
    val leaveConfirmation = remember { LeaveConfirmation() }

    val selectedMenu = currentBackStackEntry?.destination?.menuItem()
    val navigateBackOrTo: (AppRoute) -> Unit = { route ->
        navController.navigateBackOrTo(route, browserNavigation)
    }

    LaunchedEffect(navController, browserNavigation, leaveConfirmation) {
        browserNavigation.bind(navController, leaveConfirmation)
    }

    CompositionLocalProvider(LocalLeaveConfirmation provides leaveConfirmation) {
        NeupMenuScaffold(
            selectedMenu = selectedMenu,
            hasNewReaction = uiState.hasNewReaction,
            onMenuClick = { item ->
                leaveConfirmation.requestLeave { navController.navigateToMenu(item) }
            },
            snackbarHostState = snackbarHostState,
            onLogoClick = {
                leaveConfirmation.requestLeave { navController.navigateToMenu(MenuItem.FEED) }
            },
            modifier = modifier
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.Start,
                modifier = Modifier.fillMaxSize()
            ) {
                composable<AppRoute.Start> { }
                feedGraph(
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(AppRoute.PostDetail(postId))
                    },
                    onNavigateBack = { navigateBackOrTo(MenuItem.FEED.route) },
                    onNavigateToPostEdit = { postId ->
                        navController.navigate(AppRoute.PostEdit(postId))
                    },
                    onNavigateToRelatedPosts = { postId ->
                        navController.navigate(AppRoute.RelatedPosts(postId))
                    },
                    onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) },
                    onNavigateBackToPostDetail = { postId ->
                        navigateBackOrTo(AppRoute.PostDetail(postId))
                    }
                )
                myPageGraph(
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(AppRoute.MyPagePostDetail(postId))
                    },
                    onNavigateToMyPosts = { navController.navigate(AppRoute.MyPosts) },
                    onNavigateToMyBookmarks = { navController.navigate(AppRoute.MyBookmarks) },
                    onNavigateBack = { navigateBackOrTo(MenuItem.MY_PAGE.route) },
                    onNavigateToPostEdit = { postId ->
                        navController.navigate(AppRoute.MyPagePostEdit(postId))
                    },
                    onNavigateToRelatedPosts = { postId ->
                        navController.navigate(AppRoute.MyPageRelatedPosts(postId))
                    },
                    onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) },
                    onNavigateBackToPostDetail = { postId ->
                        navigateBackOrTo(AppRoute.MyPagePostDetail(postId))
                    }
                )
                postWriteGraph(
                    onNavigateToPostDetail = { postId ->
                        browserNavigation.replaceCurrentEntryOnNextNavigation()
                        navController.navigate(AppRoute.PostDetail(postId)) {
                            popUpTo(AppRoute.PostWrite) {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) }
                )
                reactionGraph(
                    onNavigateToPostDetail = { postId ->
                        navController.navigate(AppRoute.ReactionPostDetail(postId))
                    },
                    onNavigateBack = { navigateBackOrTo(MenuItem.REACTION.route) },
                    onNavigateToPostEdit = { postId ->
                        navController.navigate(AppRoute.ReactionPostEdit(postId))
                    },
                    onNavigateToRelatedPosts = { postId ->
                        navController.navigate(AppRoute.ReactionRelatedPosts(postId))
                    },
                    onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) },
                    onNavigateBackToPostDetail = { postId ->
                        navigateBackOrTo(AppRoute.ReactionPostDetail(postId))
                    }
                )
                notFoundGraph(onFeedClick = { navController.navigateToMenu(MenuItem.FEED) })
            }
        }
    }
}