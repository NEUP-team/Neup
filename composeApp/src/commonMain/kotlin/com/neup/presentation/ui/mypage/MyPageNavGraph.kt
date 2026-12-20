package com.neup.presentation.ui.mypage

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.dropUnlessResumedWith
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen

fun NavGraphBuilder.myPageGraph(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToFeed: () -> Unit
) {
    composable<AppRoute.MyPage> {
        MyPageScreen(
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            }
        )
    }

    composable<AppRoute.MyPagePostDetail> {
        PostDetailScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }
}