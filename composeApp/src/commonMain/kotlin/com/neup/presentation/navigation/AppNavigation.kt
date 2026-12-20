package com.neup.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.neup.presentation.ui.component.NeupMenuScaffold
import com.neup.presentation.ui.feed.feedGraph
import com.neup.presentation.ui.mypage.myPageGraph
import com.neup.presentation.ui.notfound.notFoundGraph
import com.neup.presentation.ui.postwrite.postWriteGraph

@Composable
fun AppNavigation(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val browserNavigation = rememberBrowserNavigation()

    val selectedMenu = currentBackStackEntry?.destination?.menuItem()

    LaunchedEffect(navController, browserNavigation) {
        browserNavigation.bind(navController)
    }

    NeupMenuScaffold(
        selectedMenu = selectedMenu,
        onMenuClick = { item -> navController.navigateToMenu(item) },
        snackbarHostState = snackbarHostState,
        onLogoClick = { navController.navigateToMenu(MenuItem.FEED) },
        modifier = modifier
    ) {
        NavHost(
            navController = navController,
            startDestination = AppRoute.Feed,
            modifier = Modifier.fillMaxSize()
        ) {
            feedGraph(
                onNavigateToPostDetail = { postId ->
                    navController.navigate(AppRoute.PostDetail(postId))
                },
                onNavigateBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigateToMenu(MenuItem.FEED)
                    }
                },
                onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) }
            )
            myPageGraph()
            postWriteGraph(
                onNavigateToPostDetail = { postId ->
                    browserNavigation.replaceCurrentEntryOnNextNavigation()
                    navController.navigate(AppRoute.PostDetail(postId)) {
                        popUpTo(AppRoute.PostWrite) {
                            inclusive = true
                        }
                    }
                }
            )
            notFoundGraph(onFeedClick = { navController.navigateToMenu(MenuItem.FEED) })
        }
    }
}