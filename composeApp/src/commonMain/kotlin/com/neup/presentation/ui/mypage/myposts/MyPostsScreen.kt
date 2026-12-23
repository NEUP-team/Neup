package com.neup.presentation.ui.mypage.myposts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupEmptyPlaceholder
import com.neup.presentation.ui.component.NeupListFooter
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.feed.component.PostGridCells
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.component.MyPageCardSkeleton
import com.neup.presentation.ui.mypage.component.MyPostCard
import com.neup.presentation.ui.mypage.model.MyPostUiModel
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiAction
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiEvent
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_page_load_failed
import com.neup.resources.my_page_posts_empty_phone
import com.neup.resources.my_page_posts_empty_web
import com.neup.resources.my_page_posts_title
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object MyPostsScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 24.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneBottomPadding = 24.dp
    val webHeaderSpacing = 24.dp
    val phoneTopPadding = 16.dp
    val webItemSpacing = 20.dp
    val phoneItemSpacing = 12.dp
}

private const val PHONE_COLUMN_COUNT = 1
private const val SKELETON_CARD_COUNT = 6

@Composable
fun MyPostsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyPostsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyPostsUiEvent.NavigateBack -> onNavigateBack()

                is MyPostsUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                MyPostsUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_load_failed))
                }
            }
        }
    }

    MyPostsContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyPostsContent(
    uiState: MyPostsUiState,
    onAction: (MyPostsUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val itemSpacing = myPostsItemSpacing(isPhone)

    Column(modifier = modifier.fillMaxSize()) {
        if (!isPhone) {
            NeupPageHeader(
                title = stringResource(Res.string.my_page_posts_title),
                modifier = Modifier.padding(
                    start = MyPostsScreenDimens.webHorizontalPadding,
                    top = MyPostsScreenDimens.webTopPadding,
                    end = MyPostsScreenDimens.webHorizontalPadding
                ),
                onBackClick = { onAction(MyPostsUiAction.BackClick) }
            )
        }

        LazyVerticalGrid(
            columns = myPostsGridColumns(isPhone),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = myPostsContentPadding(isPhone),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            userScrollEnabled = uiState.loadState !is LoadState.Loading
        ) {
            if (isPhone) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    NeupPageHeader(
                        title = stringResource(Res.string.my_page_posts_title),
                        onBackClick = { onAction(MyPostsUiAction.BackClick) }
                    )
                }
            }

            when (val loadState = uiState.loadState) {
                LoadState.Loading -> items(count = SKELETON_CARD_COUNT) { MyPageCardSkeleton() }

                is LoadState.Loaded -> {
                    myPostItems(
                        posts = loadState.value,
                        isListLoadFailed = uiState.isListLoadFailed,
                        onPostClick = { postId -> onAction(MyPostsUiAction.PostClick(postId)) },
                        onEndReach = { onAction(MyPostsUiAction.EndReach) },
                        onLoadMoreClick = { onAction(MyPostsUiAction.LoadMoreClick) }
                    )
                }

                LoadState.NotFound, LoadState.Failed -> {
                    item(span = { GridItemSpan(maxLineSpan) }) { NeupLoadFailedPlaceholder() }
                }
            }
        }
    }
}

private fun LazyGridScope.myPostItems(
    posts: CursorPageUiModel<MyPostUiModel>,
    isListLoadFailed: Boolean,
    onPostClick: (Long) -> Unit,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit
) {
    if (posts.items.isEmpty() && !posts.hasNext) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            val emptyRes = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
                Res.string.my_page_posts_empty_phone
            } else {
                Res.string.my_page_posts_empty_web
            }

            NeupEmptyPlaceholder(message = stringResource(emptyRes))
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
        item(span = { GridItemSpan(maxLineSpan) }) {
            LaunchedEffect(posts.nextCursor) { onEndReach() }

            NeupListFooter(
                isLoading = !isListLoadFailed,
                onLoadMoreClick = onLoadMoreClick
            )
        }
    }
}

private fun myPostsItemSpacing(isPhone: Boolean): Dp =
    if (isPhone) {
        MyPostsScreenDimens.phoneItemSpacing
    } else {
        MyPostsScreenDimens.webItemSpacing
    }

private fun myPostsGridColumns(isPhone: Boolean): GridCells =
    if (isPhone) {
        GridCells.Fixed(PHONE_COLUMN_COUNT)
    } else {
        PostGridCells
    }

private fun myPostsContentPadding(isPhone: Boolean): PaddingValues =
    if (isPhone) {
        PaddingValues(
            start = MyPostsScreenDimens.phoneHorizontalPadding,
            top = MyPostsScreenDimens.phoneTopPadding,
            end = MyPostsScreenDimens.phoneHorizontalPadding,
            bottom = MyPostsScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = MyPostsScreenDimens.webHorizontalPadding,
            top = MyPostsScreenDimens.webHeaderSpacing,
            end = MyPostsScreenDimens.webHorizontalPadding,
            bottom = MyPostsScreenDimens.webBottomPadding
        )
    }

@Preview(name = "웹사이트")
@Composable
private fun MyPostsContentWebPreview() {
    val loadState = LoadState.Loaded(DummyData.dummyMyPage.posts)

    NeupTheme {
        MyPostsContent(
            uiState = MyPostsUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPostsContentPhonePreview() {
    val loadState = LoadState.Loaded(DummyData.dummyMyPage.posts)

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPostsContent(
            uiState = MyPostsUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "소개한 글 없음")
@Composable
private fun MyPostsContentEmptyPreview() {
    val emptyPosts = CursorPageUiModel<MyPostUiModel>(items = emptyList(), nextCursor = null)

    NeupTheme {
        MyPostsContent(
            uiState = MyPostsUiState(loadState = LoadState.Loaded(emptyPosts)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun MyPostsContentLoadingPreview() {
    NeupTheme {
        MyPostsContent(
            uiState = MyPostsUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun MyPostsContentLoadFailedPreview() {
    NeupTheme {
        MyPostsContent(
            uiState = MyPostsUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}