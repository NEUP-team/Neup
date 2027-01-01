package com.neup.presentation.ui.mypage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.model.LoginState
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupIconButton
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.feed.component.PostSummaryCard
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.component.MyPageLinkItem
import com.neup.presentation.ui.mypage.component.MyPageListHeader
import com.neup.presentation.ui.mypage.component.MyPageSkeleton
import com.neup.presentation.ui.mypage.component.MyPageStatItem
import com.neup.presentation.ui.mypage.component.MyPageTitle
import com.neup.presentation.ui.mypage.component.MyPostCard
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
import com.neup.resources.ic_bookmark
import com.neup.resources.ic_comment
import com.neup.resources.ic_settings
import com.neup.resources.my_page_bookmark_count
import com.neup.resources.my_page_bookmark_count_label
import com.neup.resources.my_page_bookmarks_title
import com.neup.resources.my_page_comments_title
import com.neup.resources.my_page_load_failed
import com.neup.resources.my_page_post_count
import com.neup.resources.my_page_post_count_label
import com.neup.resources.my_page_posts_empty_phone
import com.neup.resources.my_page_posts_empty_web
import com.neup.resources.my_page_posts_title
import com.neup.resources.my_page_thanks_count
import com.neup.resources.my_page_thanks_count_label
import com.neup.resources.my_page_thanks_empty
import com.neup.resources.my_page_thanks_title
import com.neup.resources.settings_title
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
    val statSpacing = 12.dp
    val statPadding = 14.dp
    val webItemSpacing = 12.dp
    val phoneItemSpacing = 10.dp
    val webThanksColumnSpacing = 20.dp
    val phoneThanksColumnSpacing = 12.dp
    val thanksRowSpacing = 20.dp
}

private const val WEB_COLUMN_COUNT = 3
private const val PHONE_POST_COLUMN_COUNT = 1
private const val PHONE_THANKS_COLUMN_COUNT = 2
private const val WEB_THANKS_ROW_COUNT = 1
private const val PHONE_THANKS_ROW_COUNT = 2

@Composable
fun MyPageScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToMyThanks: () -> Unit,
    onNavigateToMyPosts: () -> Unit,
    onNavigateToMyBookmarks: () -> Unit,
    onNavigateToMyComments: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyPageViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyPageUiEvent.NavigateToSettings -> onNavigateToSettings()

                MyPageUiEvent.NavigateToMyThanks -> onNavigateToMyThanks()

                MyPageUiEvent.NavigateToMyPosts -> onNavigateToMyPosts()

                is MyPageUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                MyPageUiEvent.NavigateToMyBookmarks -> onNavigateToMyBookmarks()

                MyPageUiEvent.NavigateToMyComments -> onNavigateToMyComments()

                MyPageUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_load_failed))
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
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sectionSpacing = if (isPhone) {
        MyPageScreenDimens.phoneSectionSpacing
    } else {
        MyPageScreenDimens.webSectionSpacing
    }
    val contentPadding = if (isPhone) {
        PaddingValues(
            start = MyPageScreenDimens.phoneHorizontalPadding,
            top = MyPageScreenDimens.phoneTopPadding,
            end = MyPageScreenDimens.phoneHorizontalPadding,
            bottom = MyPageScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = MyPageScreenDimens.webHorizontalPadding,
            top = MyPageScreenDimens.webTopPadding,
            end = MyPageScreenDimens.webHorizontalPadding,
            bottom = MyPageScreenDimens.webBottomPadding
        )
    }
    val loggedInState = uiState.loginState as? LoginState.LoggedIn

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(sectionSpacing),
        userScrollEnabled = uiState.loadState !is LoadState.Loading
    ) {
        item {
            MyPageHeaderSection(
                nickname = loggedInState?.nickname,
                onSettingsClick = { onAction(MyPageUiAction.SettingsClick) }
            )
        }

        when (val loadState = uiState.loadState) {
            LoadState.Loading -> item { MyPageSkeleton() }

            is LoadState.Loaded -> {
                val stats = loadState.value.stats

                item { MyPageStatsSection(stats = stats) }

                item {
                    MyPageThanksSection(
                        posts = uiState.thankedPosts,
                        postCount = stats.thankedPostCount,
                        onPostClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                        onViewAllClick = { onAction(MyPageUiAction.ThanksViewAllClick) }
                    )
                }

                item { HorizontalDivider(color = NeupTheme.colors.borderDefault) }

                item {
                    MyPagePostsSection(
                        posts = uiState.posts,
                        postCount = stats.postCount,
                        onPostClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                        onViewAllClick = { onAction(MyPageUiAction.PostsViewAllClick) }
                    )
                }

                item {
                    Column {
                        HorizontalDivider(color = NeupTheme.colors.borderDefault)

                        MyPageLinkItem(
                            icon = Res.drawable.ic_bookmark,
                            title = stringResource(Res.string.my_page_bookmarks_title),
                            count = stats.bookmarkCount,
                            onClick = { onAction(MyPageUiAction.BookmarksViewAllClick) }
                        )

                        HorizontalDivider(color = NeupTheme.colors.borderDefault)

                        MyPageLinkItem(
                            icon = Res.drawable.ic_comment,
                            title = stringResource(Res.string.my_page_comments_title),
                            count = stats.commentCount,
                            onClick = { onAction(MyPageUiAction.CommentsViewAllClick) }
                        )

                        HorizontalDivider(color = NeupTheme.colors.borderDefault)
                    }
                }
            }

            LoadState.NotFound, LoadState.Failed -> item { NeupLoadFailedPlaceholder() }
        }
    }
}

@Composable
private fun MyPageHeaderSection(
    nickname: String?,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MyPageTitle(
            nickname = nickname,
            modifier = Modifier.weight(1f)
        )

        NeupIconButton(
            icon = Res.drawable.ic_settings,
            contentDescription = stringResource(Res.string.settings_title),
            onClick = onSettingsClick
        )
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
private fun MyPageThanksSection(
    posts: List<PostUiModel>,
    postCount: Int?,
    onPostClick: (Long) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val columnCount = if (isPhone) PHONE_THANKS_COLUMN_COUNT else WEB_COLUMN_COUNT
    val rowCount = if (isPhone) PHONE_THANKS_ROW_COUNT else WEB_THANKS_ROW_COUNT
    val headerSpacing = if (isPhone) {
        MyPageScreenDimens.phoneItemSpacing
    } else {
        MyPageScreenDimens.webItemSpacing
    }
    val columnSpacing = if (isPhone) {
        MyPageScreenDimens.phoneThanksColumnSpacing
    } else {
        MyPageScreenDimens.webThanksColumnSpacing
    }
    val postRows = posts.chunked(columnCount).take(rowCount)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(headerSpacing)
    ) {
        MyPageListHeader(
            title = stringResource(Res.string.my_page_thanks_title),
            count = postCount,
            onViewAllClick = onViewAllClick
        )

        if (posts.isEmpty()) {
            Text(
                text = stringResource(Res.string.my_page_thanks_empty),
                color = NeupTheme.colors.textMuted,
                style = myPageEmptyStyle()
            )
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(MyPageScreenDimens.thanksRowSpacing)
            ) {
                postRows.forEach { rowPosts ->
                    val emptyColumnCount = columnCount - rowPosts.size

                    Row(horizontalArrangement = Arrangement.spacedBy(columnSpacing)) {
                        rowPosts.forEach { post ->
                            key(post.id) {
                                PostSummaryCard(
                                    post = post,
                                    onClick = { onPostClick(post.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        repeat(emptyColumnCount) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyPagePostsSection(
    posts: List<MyPostUiModel>,
    postCount: Int,
    onPostClick: (Long) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val columnCount = if (isPhone) PHONE_POST_COLUMN_COUNT else WEB_COLUMN_COUNT
    val itemSpacing = if (isPhone) {
        MyPageScreenDimens.phoneItemSpacing
    } else {
        MyPageScreenDimens.webItemSpacing
    }
    val emptyMessageRes = if (isPhone) {
        Res.string.my_page_posts_empty_phone
    } else {
        Res.string.my_page_posts_empty_web
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        MyPageListHeader(
            title = stringResource(Res.string.my_page_posts_title),
            count = postCount,
            onViewAllClick = onViewAllClick
        )

        if (posts.isEmpty()) {
            Text(
                text = stringResource(emptyMessageRes),
                color = NeupTheme.colors.textMuted,
                style = myPageEmptyStyle()
            )
        }

        posts.chunked(columnCount).forEach { rowPosts ->
            val emptyColumnCount = columnCount - rowPosts.size

            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(itemSpacing)
            ) {
                rowPosts.forEach { post ->
                    MyPostCard(
                        post = post,
                        onClick = { onPostClick(post.id) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }

                repeat(emptyColumnCount) { Spacer(modifier = Modifier.weight(1f)) }
            }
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

@Preview(name = "목록이 비어 있음")
@Composable
private fun MyPageContentEmptyPreview() {
    val stats = MyPageStatsUiModel(
        postCount = 0,
        thanksCount = 0,
        thankedPostCount = 0,
        bookmarkCount = 0,
        commentCount = 0
    )
    val data = MyPageData(
        stats = stats,
        thankedPosts = CursorPageUiModel(items = emptyList(), nextCursor = null),
        posts = CursorPageUiModel(items = emptyList(), nextCursor = null)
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