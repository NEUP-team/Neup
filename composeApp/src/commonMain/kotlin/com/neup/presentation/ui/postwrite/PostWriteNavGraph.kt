package com.neup.presentation.ui.postwrite

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.postwrite.model.PostWriteMode

fun NavGraphBuilder.postWriteGraph(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onLoginGuideRequest: () -> Unit
) {
    composable<AppRoute.PostWrite> {
        PostWriteScreen(
            mode = PostWriteMode.WRITE,
            onNavigateToPostDetail = onNavigateToPostDetail,
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() },
            onLoginGuideRequest = onLoginGuideRequest
        )
    }
}