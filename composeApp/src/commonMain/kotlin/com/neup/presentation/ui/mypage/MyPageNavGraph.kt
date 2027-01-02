package com.neup.presentation.ui.mypage

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.neup.presentation.model.LoginState
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.navigation.dropUnlessResumedWith
import com.neup.presentation.ui.component.NeupLoginRequired
import com.neup.presentation.ui.feed.postdetail.PostDetailScreen
import com.neup.presentation.ui.feed.relatedposts.RelatedPostsScreen
import com.neup.presentation.ui.login.nickname.NicknameScreen
import com.neup.presentation.ui.login.nickname.model.NicknameMode
import com.neup.presentation.ui.mypage.mybookmarks.MyBookmarksScreen
import com.neup.presentation.ui.mypage.mycomments.MyCommentsScreen
import com.neup.presentation.ui.mypage.myposts.MyPostsScreen
import com.neup.presentation.ui.mypage.mythanks.MyThanksScreen
import com.neup.presentation.ui.mypage.settings.SettingsScreen
import com.neup.presentation.ui.postwrite.PostWriteScreen
import com.neup.presentation.ui.postwrite.model.PostWriteMode
import com.neup.resources.Res
import com.neup.resources.menu_my_page
import com.neup.resources.my_page_bookmarks_title
import com.neup.resources.my_page_comments_title
import com.neup.resources.my_page_login_guide
import com.neup.resources.my_page_posts_title
import com.neup.resources.my_page_thanks_title
import com.neup.resources.nickname_edit_title
import com.neup.resources.settings_login_guide
import com.neup.resources.settings_title
import org.jetbrains.compose.resources.stringResource

fun NavGraphBuilder.myPageGraph(
    loginState: () -> LoginState,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToCommentPostDetail: (Long, Long) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNicknameEdit: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToMyThanks: () -> Unit,
    onNavigateToMyPosts: () -> Unit,
    onNavigateToMyBookmarks: () -> Unit,
    onNavigateToMyComments: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateBackToSettings: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onNavigateBackToPostDetail: (Long) -> Unit
) {
    composable<AppRoute.MyPage> {
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.menu_my_page),
            guideMessage = stringResource(Res.string.my_page_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() }
        ) {
            MyPageScreen(
                onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                    onNavigateToPostDetail(postId)
                },
                onNavigateToSettings = dropUnlessResumed { onNavigateToSettings() },
                onNavigateToMyThanks = dropUnlessResumed { onNavigateToMyThanks() },
                onNavigateToMyPosts = dropUnlessResumed { onNavigateToMyPosts() },
                onNavigateToMyBookmarks = dropUnlessResumed { onNavigateToMyBookmarks() },
                onNavigateToMyComments = dropUnlessResumed { onNavigateToMyComments() }
            )
        }
    }

    composable<AppRoute.MyThanks> {
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.my_page_thanks_title),
            guideMessage = stringResource(Res.string.my_page_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() },
            onBackClick = dropUnlessResumed { onNavigateBack() }
        ) {
            MyThanksScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                    onNavigateToPostDetail(postId)
                }
            )
        }
    }

    composable<AppRoute.MyPosts> {
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.my_page_posts_title),
            guideMessage = stringResource(Res.string.my_page_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() },
            onBackClick = dropUnlessResumed { onNavigateBack() }
        ) {
            MyPostsScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                    onNavigateToPostDetail(postId)
                }
            )
        }
    }

    composable<AppRoute.MyBookmarks> {
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.my_page_bookmarks_title),
            guideMessage = stringResource(Res.string.my_page_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() },
            onBackClick = dropUnlessResumed { onNavigateBack() }
        ) {
            MyBookmarksScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                    onNavigateToPostDetail(postId)
                }
            )
        }
    }

    composable<AppRoute.MyComments> {
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.my_page_comments_title),
            guideMessage = stringResource(Res.string.my_page_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() },
            onBackClick = dropUnlessResumed { onNavigateBack() }
        ) {
            MyCommentsScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                    onNavigateToPostDetail(postId)
                },
                onNavigateToCommentPostDetail = dropUnlessResumedWith { postId, commentId ->
                    onNavigateToCommentPostDetail(postId, commentId)
                }
            )
        }
    }

    composable<AppRoute.Settings> {
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.settings_title),
            guideMessage = stringResource(Res.string.settings_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() },
            onBackClick = dropUnlessResumed { onNavigateBack() }
        ) {
            SettingsScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                onNavigateToNicknameEdit = dropUnlessResumed { onNavigateToNicknameEdit() }
            )
        }
    }

    composable<AppRoute.NicknameEdit> {
        NeupLoginRequired(
            loginState = loginState(),
            title = stringResource(Res.string.nickname_edit_title),
            guideMessage = stringResource(Res.string.settings_login_guide),
            onLoginClick = dropUnlessResumed { onNavigateToLogin() },
            onBackClick = dropUnlessResumed { onNavigateBackToSettings() }
        ) {
            NicknameScreen(
                mode = NicknameMode.EDIT,
                onNavigateBack = onNavigateBackToSettings,
                onNavigateToLogin = onNavigateToLogin
            )
        }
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

    composable<AppRoute.MyPageCommentPostDetail> { entry ->
        PostDetailScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToPostEdit = dropUnlessResumedWith { postId -> onNavigateToPostEdit(postId) },
            onNavigateToPostDetail = dropUnlessResumedWith { postId ->
                onNavigateToPostDetail(postId)
            },
            onNavigateToRelatedPosts = dropUnlessResumedWith { postId ->
                onNavigateToRelatedPosts(postId)
            },
            onNavigateToFeed = dropUnlessResumed { onNavigateToFeed() },
            highlightedCommentId = entry.toRoute<AppRoute.MyPageCommentPostDetail>().commentId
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