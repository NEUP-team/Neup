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
import com.neup.presentation.model.AppUiAction
import com.neup.presentation.model.AppUiEvent
import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupMenuScaffold
import com.neup.presentation.ui.component.dialog.NeupConfirmDialog
import com.neup.presentation.ui.component.dialog.NeupRestrictionDialog
import com.neup.presentation.ui.feed.feedGraph
import com.neup.presentation.ui.login.loginGraph
import com.neup.presentation.ui.mypage.myPageGraph
import com.neup.presentation.ui.notfound.notFoundGraph
import com.neup.presentation.ui.postwrite.postWriteGraph
import com.neup.presentation.ui.reaction.reactionGraph
import com.neup.presentation.ui.search.searchGraph
import com.neup.resources.Res
import com.neup.resources.appeal_contact_copied
import com.neup.resources.appeal_contact_copy_failed
import com.neup.resources.consent_decline_done
import com.neup.resources.login_guide_confirm
import com.neup.resources.login_guide_dismiss
import com.neup.resources.login_guide_message
import com.neup.resources.login_guide_title
import com.neup.resources.settings_logout_done
import com.neup.resources.settings_withdrawal_done
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavigation(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val browserNavigation = rememberBrowserNavigation()
    val leaveConfirmation = remember { LeaveConfirmation() }

    val selectedMenu = currentBackStackEntry?.destination?.menuItem()
    val isMenuVisible = currentBackStackEntry?.destination?.isLoginRoute() != true
    val isLoginVisible = uiState.loginState.isLoginRequired &&
        currentBackStackEntry?.destination?.isConsentRoute() != true
    val navigateTo: (AppRoute) -> Unit = { route ->
        navController.navigateWithinLimit(route, browserNavigation)
    }
    val navigateBackOrTo: (AppRoute) -> Unit = { route ->
        navController.navigateBackOrTo(route, browserNavigation)
    }
    val replaceCurrentWith: (AppRoute) -> Unit = { route ->
        navController.replaceCurrentWith(route, browserNavigation)
    }
    val navigateToLogin: () -> Unit = {
        if (uiState.loginState is LoginState.ConsentRequired) {
            navigateTo(AppRoute.Consent)
        } else {
            browserNavigation.saveReturnRoute()
            navigateTo(AppRoute.Login)
        }
    }
    val navigateToReturnRouteOrFeed: () -> Unit = {
        if (!browserNavigation.navigateToReturnRoute(navController)) {
            browserNavigation.replaceCurrentEntryOnNextNavigation()
            navController.navigateToMenu(MenuItem.FEED)
        }
    }

    LaunchedEffect(navController, browserNavigation, leaveConfirmation) {
        browserNavigation.bind(navController, leaveConfirmation)
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                AppUiEvent.NavigateToLogin -> navigateToLogin()

                AppUiEvent.NavigateToConsent -> {
                    val destination = navController.currentDestination
                    val isLoggingIn = destination?.isLoginRoute() == true
                    val isConsenting = destination?.isConsentRoute() == true
                    if (!isLoggingIn && !isConsenting) navigateTo(AppRoute.Consent)
                }

                AppUiEvent.NavigateToFeed -> navController.navigateToMenu(MenuItem.FEED)

                AppUiEvent.ShowLoggedOutSnackbar -> {
                    snackbar.show(getString(Res.string.settings_logout_done))
                }

                AppUiEvent.ShowConsentDeclinedSnackbar -> {
                    snackbar.show(getString(Res.string.consent_decline_done))
                }

                AppUiEvent.ShowWithdrawnSnackbar -> {
                    snackbar.show(getString(Res.string.settings_withdrawal_done))
                }

                AppUiEvent.ShowContactCopiedSnackbar -> {
                    snackbar.show(getString(Res.string.appeal_contact_copied))
                }

                AppUiEvent.ShowContactCopyFailedSnackbar -> {
                    snackbar.show(getString(Res.string.appeal_contact_copy_failed))
                }
            }
        }
    }

    CompositionLocalProvider(LocalLeaveConfirmation provides leaveConfirmation) {
        NeupMenuScaffold(
            isMenuVisible = isMenuVisible,
            selectedMenu = selectedMenu,
            hasNewReaction = uiState.hasNewReaction,
            isLoginVisible = isLoginVisible,
            nickname = (uiState.loginState as? LoginState.LoggedIn)?.nickname,
            onMenuClick = { item ->
                val isLoginRequired = uiState.loginState.isLoginRequired
                if (item == MenuItem.POST_WRITE && isLoginRequired) {
                    viewModel.onAction(AppUiAction.LoginGuideRequest)
                } else {
                    leaveConfirmation.requestLeave { navController.navigateToMenu(item) }
                }
            },
            onLoginClick = { leaveConfirmation.requestLeave { navigateToLogin() } },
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
                loginGraph(
                    isLoginFailed = { browserNavigation.isLoginFailed },
                    isSignupRequired = { browserNavigation.isSignupRequired },
                    isAccountRestored = { browserNavigation.isAccountRestored },
                    isAccountSuspended = { browserNavigation.isAccountSuspended },
                    violatedRule = { browserNavigation.violatedRule },
                    onNavigateToReturnRouteOrFeed = navigateToReturnRouteOrFeed,
                    onNavigateToConsent = { replaceCurrentWith(AppRoute.Consent) },
                    onNavigateToNickname = { replaceCurrentWith(AppRoute.Nickname) },
                    onNavigateToLogin = { replaceCurrentWith(AppRoute.Login) },
                    onNavigateBackFromConsent = {
                        if (navController.previousBackStackEntry == null) {
                            navigateToReturnRouteOrFeed()
                        } else {
                            navigateBackOrTo(MenuItem.FEED.route)
                        }
                    },
                    onNavigateToReturnRouteOrMyPage = {
                        if (!browserNavigation.navigateToReturnRoute(navController)) {
                            navigateBackOrTo(MenuItem.MY_PAGE.route)
                        }
                    }
                )
                feedGraph(
                    onNavigateToPostDetail = { postId ->
                        navigateTo(AppRoute.PostDetail(postId))
                    },
                    onNavigateBack = { navigateBackOrTo(MenuItem.FEED.route) },
                    onNavigateToPostEdit = { postId ->
                        navigateTo(AppRoute.PostEdit(postId))
                    },
                    onNavigateToRelatedPosts = { postId ->
                        navigateTo(AppRoute.RelatedPosts(postId))
                    },
                    onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) },
                    onNavigateBackToPostDetail = { postId ->
                        navigateBackOrTo(AppRoute.PostDetail(postId))
                    }
                )
                searchGraph(
                    onNavigateToPostDetail = { postId ->
                        navigateTo(AppRoute.SearchPostDetail(postId))
                    },
                    onNavigateBack = { navigateBackOrTo(MenuItem.SEARCH.route) },
                    onNavigateToPostEdit = { postId ->
                        navigateTo(AppRoute.SearchPostEdit(postId))
                    },
                    onNavigateToRelatedPosts = { postId ->
                        navigateTo(AppRoute.SearchRelatedPosts(postId))
                    },
                    onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) },
                    onNavigateBackToPostDetail = { postId ->
                        navigateBackOrTo(AppRoute.SearchPostDetail(postId))
                    }
                )
                myPageGraph(
                    loginState = { uiState.loginState },
                    onNavigateToPostDetail = { postId ->
                        navigateTo(AppRoute.MyPagePostDetail(postId))
                    },
                    onNavigateToCommentPostDetail = { postId, commentId ->
                        navigateTo(AppRoute.MyPageCommentPostDetail(postId, commentId))
                    },
                    onNavigateToSettings = { navigateTo(AppRoute.Settings) },
                    onNavigateToNicknameEdit = { navigateTo(AppRoute.NicknameEdit) },
                    onNavigateToMyReports = { navigateTo(AppRoute.MyReports) },
                    onNavigateToLogin = navigateToLogin,
                    onNavigateToMyThanks = { navigateTo(AppRoute.MyThanks) },
                    onNavigateToMyPosts = { navigateTo(AppRoute.MyPosts) },
                    onNavigateToMyBookmarks = { navigateTo(AppRoute.MyBookmarks) },
                    onNavigateToMyComments = { navigateTo(AppRoute.MyComments) },
                    onNavigateBack = { navigateBackOrTo(MenuItem.MY_PAGE.route) },
                    onNavigateBackToSettings = { navigateBackOrTo(AppRoute.Settings) },
                    onNavigateToPostEdit = { postId ->
                        navigateTo(AppRoute.MyPagePostEdit(postId))
                    },
                    onNavigateToRelatedPosts = { postId ->
                        navigateTo(AppRoute.MyPageRelatedPosts(postId))
                    },
                    onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) },
                    onNavigateBackToPostDetail = { postId ->
                        navigateBackOrTo(AppRoute.MyPagePostDetail(postId))
                    }
                )
                postWriteGraph(
                    onNavigateToPostDetail = { postId ->
                        replaceCurrentWith(AppRoute.PostDetail(postId))
                    },
                    onNavigateToFeed = { navController.navigateToMenu(MenuItem.FEED) }
                )
                reactionGraph(
                    loginState = { uiState.loginState },
                    onNavigateToLogin = navigateToLogin,
                    onNavigateToPostDetail = { postId ->
                        navigateTo(AppRoute.ReactionPostDetail(postId))
                    },
                    onNavigateToMyReports = { navigateTo(AppRoute.MyReports) },
                    onNavigateBack = { navigateBackOrTo(MenuItem.REACTION.route) },
                    onNavigateToPostEdit = { postId ->
                        navigateTo(AppRoute.ReactionPostEdit(postId))
                    },
                    onNavigateToRelatedPosts = { postId ->
                        navigateTo(AppRoute.ReactionRelatedPosts(postId))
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

    if (uiState.isLoginGuideDialogVisible) {
        NeupConfirmDialog(
            title = stringResource(Res.string.login_guide_title),
            message = stringResource(Res.string.login_guide_message),
            dismissText = stringResource(Res.string.login_guide_dismiss),
            confirmText = stringResource(Res.string.login_guide_confirm),
            onDismiss = { viewModel.onAction(AppUiAction.LoginGuideDismiss) },
            onConfirm = { viewModel.onAction(AppUiAction.LoginGuideConfirm) }
        )
    }

    uiState.restrictionNotice?.let { notice ->
        NeupRestrictionDialog(
            notice = notice,
            onContactCopyClick = { viewModel.onAction(AppUiAction.ContactCopyClick) },
            onDismiss = { viewModel.onAction(AppUiAction.RestrictionNoticeDismiss) }
        )
    }
}