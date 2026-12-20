package com.neup.presentation.ui.postwrite

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute

fun NavGraphBuilder.postWriteGraph(onNavigateToPostDetail: (Long) -> Unit) {
    composable<AppRoute.PostWrite> {
        PostWriteScreen(onNavigateToPostDetail = onNavigateToPostDetail)
    }
}