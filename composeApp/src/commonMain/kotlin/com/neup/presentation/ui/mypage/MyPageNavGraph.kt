package com.neup.presentation.ui.mypage

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.dropUnlessResumedWith

fun NavGraphBuilder.myPageGraph(onNavigateToPostDetail: (Long) -> Unit) {
    composable<AppRoute.MyPage> {
        MyPageScreen(
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            }
        )
    }
}