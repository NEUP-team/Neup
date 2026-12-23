package com.neup.presentation.ui.mypage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupListFooter
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.component.MyBookmarkCard
import com.neup.presentation.ui.mypage.component.MyPageSkeleton
import com.neup.presentation.ui.mypage.component.MyPageStatCard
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
import com.neup.resources.menu_my_page
import com.neup.resources.my_page_bookmark_count
import com.neup.resources.my_page_bookmark_count_label
import com.neup.resources.my_page_bookmarks_empty
import com.neup.resources.my_page_bookmarks_title
import com.neup.resources.my_page_load_failed
import com.neup.resources.my_page_post_count
import com.neup.resources.my_page_post_count_label
import com.neup.resources.my_page_posts_empty_phone
import com.neup.resources.my_page_posts_empty_web
import com.neup.resources.my_page_posts_title
import com.neup.resources.my_page_thanks_count
import com.neup.resources.my_page_thanks_count_label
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
    val webItemSpacing = 12.dp
    val phoneItemSpacing = 10.dp
}

@Composable
fun MyPageScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyPageViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is MyPageUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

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
                NeupPageHeader(
                    title = stringResource(Res.string.menu_my_page),
                    modifier = Modifier.padding(bottom = sectionPadding)
                )
            }

            when (val loadState = uiState.loadState) {
                LoadState.Loading -> item { MyPageSkeleton() }

                is LoadState.Loaded -> {
                    item {
                        MyPageStatsSection(
                            postCount = loadState.value.stats.postCount,
                            thanksCount = loadState.value.stats.thanksCount,
                            bookmarkCount = uiState.bookmarkCount,
                            modifier = Modifier.padding(bottom = sectionPadding)
                        )
                    }

                    myPostItems(
                        posts = loadState.value.posts,
                        isListLoading = uiState.isPostListLoading,
                        emptyMessage = Res.string.my_page_posts_empty_phone,
                        onPostClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                        onLoadMoreClick = { onAction(MyPageUiAction.PostsLoadMoreClick) }
                    )

                    bookmarkItems(
                        bookmarks = uiState.bookmarks,
                        hasNext = loadState.value.bookmarks.hasNext,
                        isListLoading = uiState.isBookmarkListLoading,
                        onBookmarkClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                        onLoadMoreClick = { onAction(MyPageUiAction.BookmarksLoadMoreClick) },
                        titleModifier = Modifier.padding(top = sectionPadding)
                    )
                }

                LoadState.NotFound, LoadState.Failed -> item { NeupLoadFailedPlaceholder() }
            }
        }
    } else {
        val sectionPadding = PaddingValues(
            start = MyPageScreenDimens.webHorizontalPadding,
            top = MyPageScreenDimens.webSectionSpacing,
            end = MyPageScreenDimens.webHorizontalPadding
        )

        Column(modifier = modifier.fillMaxSize()) {
            NeupPageHeader(
                title = stringResource(Res.string.menu_my_page),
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
                        postCount = loadState.value.stats.postCount,
                        thanksCount = loadState.value.stats.thanksCount,
                        bookmarkCount = uiState.bookmarkCount,
                        modifier = Modifier.padding(sectionPadding)
                    )

                    MyPageWebListSection(
                        data = loadState.value,
                        bookmarks = uiState.bookmarks,
                        isPostListLoading = uiState.isPostListLoading,
                        isBookmarkListLoading = uiState.isBookmarkListLoading,
                        onPostClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                        onPostsLoadMoreClick = { onAction(MyPageUiAction.PostsLoadMoreClick) },
                        onBookmarksLoadMoreClick = {
                            onAction(MyPageUiAction.BookmarksLoadMoreClick)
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
}

@Composable
private fun MyPageStatsSection(
    postCount: Int,
    thanksCount: Int,
    bookmarkCount: Int,
    modifier: Modifier = Modifier
) {
    val postCountText = formatCount(postCount)
    val thanksCountText = formatCount(thanksCount)
    val bookmarkCountText = formatCount(bookmarkCount)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(MyPageScreenDimens.statSpacing)
    ) {
        MyPageStatCard(
            label = stringResource(Res.string.my_page_post_count_label),
            value = stringResource(Res.string.my_page_post_count, postCountText),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        MyPageStatCard(
            label = stringResource(Res.string.my_page_thanks_count_label),
            value = stringResource(Res.string.my_page_thanks_count, thanksCountText),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        MyPageStatCard(
            label = stringResource(Res.string.my_page_bookmark_count_label),
            value = stringResource(Res.string.my_page_bookmark_count, bookmarkCountText),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

@Composable
private fun MyPageWebListSection(
    data: MyPageData,
    bookmarks: List<MyBookmarkUiModel>,
    isPostListLoading: Boolean,
    isBookmarkListLoading: Boolean,
    onPostClick: (Long) -> Unit,
    onPostsLoadMoreClick: () -> Unit,
    onBookmarksLoadMoreClick: () -> Unit,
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
                posts = data.posts,
                isListLoading = isPostListLoading,
                emptyMessage = Res.string.my_page_posts_empty_web,
                onPostClick = onPostClick,
                onLoadMoreClick = onPostsLoadMoreClick
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(MyPageScreenDimens.webItemSpacing)
        ) {
            bookmarkItems(
                bookmarks = bookmarks,
                hasNext = data.bookmarks.hasNext,
                isListLoading = isBookmarkListLoading,
                onBookmarkClick = onPostClick,
                onLoadMoreClick = onBookmarksLoadMoreClick
            )
        }
    }
}

private fun LazyListScope.myPostItems(
    posts: CursorPageUiModel<MyPostUiModel>,
    isListLoading: Boolean,
    emptyMessage: StringResource,
    onPostClick: (Long) -> Unit,
    onLoadMoreClick: () -> Unit
) {
    item {
        Text(
            text = stringResource(Res.string.my_page_posts_title),
            color = NeupTheme.colors.textMuted,
            style = myPageTitleStyle()
        )
    }

    if (posts.items.isEmpty() && !posts.hasNext) {
        item {
            Text(
                text = stringResource(emptyMessage),
                color = NeupTheme.colors.textMuted,
                style = myPageEmptyStyle()
            )
        }
    } else {
        items(items = posts.items, key = { post -> post.id }) { post ->
            MyPostCard(
                post = post,
                onClick = { onPostClick(post.id) }
            )
        }
    }

    if (posts.hasNext) {
        item {
            NeupListFooter(
                isLoading = isListLoading,
                onLoadMoreClick = onLoadMoreClick
            )
        }
    }
}

private fun LazyListScope.bookmarkItems(
    bookmarks: List<MyBookmarkUiModel>,
    hasNext: Boolean,
    isListLoading: Boolean,
    onBookmarkClick: (Long) -> Unit,
    onLoadMoreClick: () -> Unit,
    titleModifier: Modifier = Modifier
) {
    item {
        Text(
            text = stringResource(Res.string.my_page_bookmarks_title),
            modifier = titleModifier,
            color = NeupTheme.colors.textMuted,
            style = myPageTitleStyle()
        )
    }

    if (bookmarks.isEmpty() && !hasNext) {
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

    if (hasNext) {
        item {
            NeupListFooter(
                isLoading = isListLoading,
                onLoadMoreClick = onLoadMoreClick
            )
        }
    }
}

@Composable
private fun myPageTitleStyle(): TextStyle =
    if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        NeupTheme.typography.captionLgExtraBold
    } else {
        NeupTheme.typography.bodySmExtraBold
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
            uiState = MyPageUiState(loadState = LoadState.Loaded(DummyData.dummyMyPage)),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageContent(
            uiState = MyPageUiState(loadState = LoadState.Loaded(DummyData.dummyMyPage)),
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