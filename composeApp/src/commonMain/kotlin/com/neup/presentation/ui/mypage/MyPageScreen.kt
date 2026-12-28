package com.neup.presentation.ui.mypage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.model.LoginState
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.dialog.NeupConfirmDialog
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.component.MyBookmarkCard
import com.neup.presentation.ui.mypage.component.MyPageAccountActions
import com.neup.presentation.ui.mypage.component.MyPageListHeader
import com.neup.presentation.ui.mypage.component.MyPageSkeleton
import com.neup.presentation.ui.mypage.component.MyPageStatItem
import com.neup.presentation.ui.mypage.component.MyPageTitle
import com.neup.presentation.ui.mypage.component.MyPostCard
import com.neup.presentation.ui.mypage.model.MyBookmarkUiModel
import com.neup.presentation.ui.mypage.model.MyPageData
import com.neup.presentation.ui.mypage.model.MyPageStatsUiModel
import com.neup.presentation.ui.mypage.model.MyPageUiAction
import com.neup.presentation.ui.mypage.model.MyPageUiEvent
import com.neup.presentation.ui.mypage.model.MyPageUiState
import com.neup.presentation.ui.mypage.model.MyPostUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.my_page_bookmark_count
import com.neup.resources.my_page_bookmark_count_label
import com.neup.resources.my_page_bookmarks_empty
import com.neup.resources.my_page_bookmarks_title
import com.neup.resources.my_page_load_failed
import com.neup.resources.my_page_logout_failed
import com.neup.resources.my_page_post_count
import com.neup.resources.my_page_post_count_label
import com.neup.resources.my_page_posts_empty_phone
import com.neup.resources.my_page_posts_empty_web
import com.neup.resources.my_page_posts_title
import com.neup.resources.my_page_thanks_count
import com.neup.resources.my_page_thanks_count_label
import com.neup.resources.my_page_withdrawal_confirm
import com.neup.resources.my_page_withdrawal_dismiss
import com.neup.resources.my_page_withdrawal_failed
import com.neup.resources.my_page_withdrawal_message
import com.neup.resources.my_page_withdrawal_title
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object MyPageScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
    val webSectionSpacing = 32.dp
    val phoneSectionSpacing = 24.dp
    val webColumnSpacing = 32.dp
    val statSpacing = 12.dp
    val statPadding = 14.dp
    val webItemSpacing = 12.dp
    val phoneItemSpacing = 10.dp
}

@Composable
fun MyPageScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToNickname: () -> Unit,
    onNavigateToMyPosts: () -> Unit,
    onNavigateToMyBookmarks: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyPageViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyPageUiEvent.NavigateToNickname -> onNavigateToNickname()

                MyPageUiEvent.NavigateToMyPosts -> onNavigateToMyPosts()

                is MyPageUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                MyPageUiEvent.NavigateToMyBookmarks -> onNavigateToMyBookmarks()

                MyPageUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_load_failed))
                }

                MyPageUiEvent.ShowLogoutFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_logout_failed))
                }

                MyPageUiEvent.ShowWithdrawalFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_withdrawal_failed))
                }

                MyPageUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }
            }
        }
    }

    MyPageContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyPageContent(
    uiState: MyPageUiState,
    onAction: (MyPageUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val loggedInState = uiState.loginState as? LoginState.LoggedIn

    if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        val sectionPadding =
            MyPageScreenDimens.phoneSectionSpacing - MyPageScreenDimens.phoneItemSpacing

        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = MyPageScreenDimens.phoneHorizontalPadding,
                top = MyPageScreenDimens.phoneTopPadding,
                end = MyPageScreenDimens.phoneHorizontalPadding,
                bottom = MyPageScreenDimens.phoneBottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(MyPageScreenDimens.phoneItemSpacing),
            userScrollEnabled = uiState.loadState !is LoadState.Loading
        ) {
            item {
                MyPageTitle(
                    nickname = loggedInState?.nickname,
                    modifier = Modifier.padding(bottom = sectionPadding)
                )
            }

            when (val loadState = uiState.loadState) {
                LoadState.Loading -> item { MyPageSkeleton() }

                is LoadState.Loaded -> {
                    item {
                        MyPageStatsSection(
                            stats = loadState.value.stats,
                            modifier = Modifier.padding(bottom = sectionPadding)
                        )
                    }

                    myPostItems(
                        posts = uiState.posts,
                        emptyMessage = Res.string.my_page_posts_empty_phone,
                        onPostClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                        onViewAllClick = { onAction(MyPageUiAction.PostsViewAllClick) }
                    )

                    bookmarkItems(
                        bookmarks = uiState.bookmarks,
                        onBookmarkClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                        onViewAllClick = { onAction(MyPageUiAction.BookmarksViewAllClick) },
                        headerModifier = Modifier.padding(top = sectionPadding)
                    )
                }

                LoadState.NotFound, LoadState.Failed -> item { NeupLoadFailedPlaceholder() }
            }

            loggedInState?.let {
                item {
                    HorizontalDivider(
                        modifier = Modifier.padding(top = sectionPadding),
                        color = NeupTheme.colors.borderDefault
                    )

                    MyPageAccountActions(
                        isNicknameConfirmed = it.isNicknameConfirmed,
                        isActionEnabled = !uiState.isRequesting,
                        onNicknameClick = { onAction(MyPageUiAction.NicknameClick) },
                        onLogoutClick = { onAction(MyPageUiAction.LogoutClick) },
                        onWithdrawalClick = { onAction(MyPageUiAction.WithdrawalClick) }
                    )
                }
            }
        }
    } else {
        val sectionPadding = PaddingValues(
            start = MyPageScreenDimens.webHorizontalPadding,
            top = MyPageScreenDimens.webSectionSpacing,
            end = MyPageScreenDimens.webHorizontalPadding
        )

        Column(modifier = modifier.fillMaxSize()) {
            MyPageWebHeaderSection(
                loggedInState = loggedInState,
                isActionEnabled = !uiState.isRequesting,
                onNicknameClick = { onAction(MyPageUiAction.NicknameClick) },
                onLogoutClick = { onAction(MyPageUiAction.LogoutClick) },
                onWithdrawalClick = { onAction(MyPageUiAction.WithdrawalClick) },
                modifier = Modifier.padding(
                    start = MyPageScreenDimens.webHorizontalPadding,
                    top = MyPageScreenDimens.webTopPadding,
                    end = MyPageScreenDimens.webHorizontalPadding
                )
            )

            when (val loadState = uiState.loadState) {
                LoadState.Loading -> MyPageSkeleton(modifier = Modifier.padding(sectionPadding))

                is LoadState.Loaded -> {
                    MyPageStatsSection(
                        stats = loadState.value.stats,
                        modifier = Modifier.padding(sectionPadding)
                    )

                    MyPageWebListSection(
                        posts = uiState.posts,
                        bookmarks = uiState.bookmarks,
                        onPostClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                        onPostsViewAllClick = { onAction(MyPageUiAction.PostsViewAllClick) },
                        onBookmarksViewAllClick = {
                            onAction(MyPageUiAction.BookmarksViewAllClick)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(sectionPadding)
                    )
                }

                LoadState.NotFound, LoadState.Failed -> {
                    NeupLoadFailedPlaceholder(
                        modifier = Modifier.padding(
                            horizontal = MyPageScreenDimens.webHorizontalPadding
                        )
                    )
                }
            }
        }
    }

    if (uiState.isWithdrawalDialogVisible) {
        NeupConfirmDialog(
            title = stringResource(Res.string.my_page_withdrawal_title),
            message = stringResource(Res.string.my_page_withdrawal_message),
            dismissText = stringResource(Res.string.my_page_withdrawal_dismiss),
            confirmText = stringResource(Res.string.my_page_withdrawal_confirm),
            onDismiss = { onAction(MyPageUiAction.WithdrawalDismiss) },
            onConfirm = { onAction(MyPageUiAction.WithdrawalConfirm) }
        )
    }
}

@Composable
private fun MyPageWebHeaderSection(
    loggedInState: LoginState.LoggedIn?,
    isActionEnabled: Boolean,
    onNicknameClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onWithdrawalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MyPageTitle(
            nickname = loggedInState?.nickname,
            modifier = Modifier.weight(1f)
        )

        loggedInState?.let {
            MyPageAccountActions(
                isNicknameConfirmed = it.isNicknameConfirmed,
                isActionEnabled = isActionEnabled,
                onNicknameClick = onNicknameClick,
                onLogoutClick = onLogoutClick,
                onWithdrawalClick = onWithdrawalClick
            )
        }
    }
}

@Composable
private fun MyPageStatsSection(
    stats: MyPageStatsUiModel,
    modifier: Modifier = Modifier
) {
    val postCountText = formatCount(stats.postCount)
    val thanksCountText = formatCount(stats.thanksCount)
    val bookmarkCountText = formatCount(stats.bookmarkCount)

    Column(modifier = modifier) {
        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        Row(
            modifier = Modifier.padding(vertical = MyPageScreenDimens.statPadding),
            horizontalArrangement = Arrangement.spacedBy(MyPageScreenDimens.statSpacing)
        ) {
            MyPageStatItem(
                label = stringResource(Res.string.my_page_post_count_label),
                value = stringResource(Res.string.my_page_post_count, postCountText),
                modifier = Modifier.weight(1f)
            )
            MyPageStatItem(
                label = stringResource(Res.string.my_page_thanks_count_label),
                value = stringResource(Res.string.my_page_thanks_count, thanksCountText),
                modifier = Modifier.weight(1f)
            )
            MyPageStatItem(
                label = stringResource(Res.string.my_page_bookmark_count_label),
                value = stringResource(Res.string.my_page_bookmark_count, bookmarkCountText),
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(color = NeupTheme.colors.borderDefault)
    }
}

@Composable
private fun MyPageWebListSection(
    posts: List<MyPostUiModel>,
    bookmarks: List<MyBookmarkUiModel>,
    onPostClick: (Long) -> Unit,
    onPostsViewAllClick: () -> Unit,
    onBookmarksViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentPadding = PaddingValues(bottom = MyPageScreenDimens.webBottomPadding)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MyPageScreenDimens.webColumnSpacing)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(MyPageScreenDimens.webItemSpacing)
        ) {
            myPostItems(
                posts = posts,
                emptyMessage = Res.string.my_page_posts_empty_web,
                onPostClick = onPostClick,
                onViewAllClick = onPostsViewAllClick
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(MyPageScreenDimens.webItemSpacing)
        ) {
            bookmarkItems(
                bookmarks = bookmarks,
                onBookmarkClick = onPostClick,
                onViewAllClick = onBookmarksViewAllClick
            )
        }
    }
}

private fun LazyListScope.myPostItems(
    posts: List<MyPostUiModel>,
    emptyMessage: StringResource,
    onPostClick: (Long) -> Unit,
    onViewAllClick: () -> Unit
) {
    item {
        MyPageListHeader(
            title = stringResource(Res.string.my_page_posts_title),
            onViewAllClick = onViewAllClick
        )
    }

    if (posts.isEmpty()) {
        item {
            Text(
                text = stringResource(emptyMessage),
                color = NeupTheme.colors.textMuted,
                style = myPageEmptyStyle()
            )
        }
    } else {
        items(items = posts, key = { post -> post.id }) { post ->
            MyPostCard(
                post = post,
                onClick = { onPostClick(post.id) }
            )
        }
    }
}

private fun LazyListScope.bookmarkItems(
    bookmarks: List<MyBookmarkUiModel>,
    onBookmarkClick: (Long) -> Unit,
    onViewAllClick: () -> Unit,
    headerModifier: Modifier = Modifier
) {
    item {
        MyPageListHeader(
            title = stringResource(Res.string.my_page_bookmarks_title),
            onViewAllClick = onViewAllClick,
            modifier = headerModifier
        )
    }

    if (bookmarks.isEmpty()) {
        item {
            Text(
                text = stringResource(Res.string.my_page_bookmarks_empty),
                color = NeupTheme.colors.textMuted,
                style = myPageEmptyStyle()
            )
        }
    } else {
        items(items = bookmarks, key = { bookmark -> "bookmark-${bookmark.id}" }) { bookmark ->
            MyBookmarkCard(
                bookmark = bookmark,
                onClick = { onBookmarkClick(bookmark.id) }
            )
        }
    }
}

@Composable
private fun myPageEmptyStyle(): TextStyle =
    if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        NeupTheme.typography.bodySmRegular
    } else {
        NeupTheme.typography.bodyMdRegular
    }

@Preview(name = "웹사이트")
@Composable
private fun MyPageContentWebPreview() {
    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(
                loginState = LoginState.LoggedIn(
                    userId = 1L,
                    nickname = "뜨개구리",
                    isNicknameConfirmed = true
                ),
                loadState = LoadState.Loaded(DummyData.dummyMyPage)
            ),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageContent(
            uiState = MyPageUiState(
                loginState = LoginState.LoggedIn(
                    userId = 1L,
                    nickname = "뜨개구리",
                    isNicknameConfirmed = true
                ),
                loadState = LoadState.Loaded(DummyData.dummyMyPage)
            ),
            onAction = {}
        )
    }
}

@Preview(name = "탈퇴 확인 창")
@Composable
private fun MyPageContentWithdrawalDialogPreview() {
    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(
                loginState = LoginState.LoggedIn(
                    userId = 1L,
                    nickname = "뜨개구리",
                    isNicknameConfirmed = true
                ),
                loadState = LoadState.Loaded(DummyData.dummyMyPage),
                isWithdrawalDialogVisible = true
            ),
            onAction = {}
        )
    }
}

@Preview(name = "소개한 글·담아 둔 글 없음")
@Composable
private fun MyPageContentEmptyPreview() {
    val stats = MyPageStatsUiModel(
        postCount = 0,
        thanksCount = 0,
        bookmarkCount = 0
    )
    val data = MyPageData(
        stats = stats,
        posts = CursorPageUiModel(items = emptyList(), nextCursor = null),
        bookmarks = CursorPageUiModel(items = emptyList(), nextCursor = null)
    )

    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(loadState = LoadState.Loaded(data)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun MyPageContentLoadingPreview() {
    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun MyPageContentLoadFailedPreview() {
    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}