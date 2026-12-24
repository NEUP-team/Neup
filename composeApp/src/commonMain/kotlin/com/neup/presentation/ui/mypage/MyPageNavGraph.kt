package com.neup.presentation.ui.mypage

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.dropUnlessResumedWith
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen
import com.neup.presentation.ui.feed.relatedposts.RelatedPostsScreen
import com.neup.presentation.ui.mypage.mybookmarks.MyBookmarksScreen
import com.neup.presentation.ui.mypage.myposts.MyPostsScreen
import com.neup.presentation.ui.postwrite.PostWriteScreen
import com.neup.presentation.ui.postwrite.model.PostWriteMode

fun NavGraphBuilder.myPageGraph(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToNickname: () -> Unit,
    onNavigateToMyPosts: () -> Unit,
    onNavigateToMyBookmarks: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onNavigateBackToPostDetail: (Long) -> Unit
) {
    composable<AppRoute.MyPage> {
        MyPageScreen(
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            },
            onNavigateToNickname = dropUnlessResumed { onNavigateToNickname() },
            onNavigateToMyPosts = dropUnlessResumed { onNavigateToMyPosts() },
            onNavigateToMyBookmarks = dropUnlessResumed { onNavigateToMyBookmarks() }
        )
    }

    composable<AppRoute.MyPosts> {
        MyPostsScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            }
        )
    }

    composable<AppRoute.MyBookmarks> {
        MyBookmarksScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            }
        )
    }

    composable<AppRoute.MyPagePostDetail> {
        PostDetailScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToPostEdit = dropUnlessResumedWith { postId -> onNavigateToPostEdit(postId) },
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            },
            onNavigateToRelatedPosts = dropUnlessResumedWith { postId ->
                onNavigateToRelatedPosts(postId)
            },
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }

    composable<AppRoute.MyPagePostEdit> {
        PostWriteScreen(
            mode = PostWriteMode.EDIT,
            onNavigateToPostDetail = onNavigateBackToPostDetail,
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() }
        )
    }

    composable<AppRoute.MyPageRelatedPosts> {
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