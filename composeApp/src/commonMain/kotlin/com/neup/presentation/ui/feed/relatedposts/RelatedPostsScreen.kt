package com.neup.presentation.ui.feed.relatedposts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupEmptyPlaceholder
import com.neup.presentation.ui.component.NeupListFooter
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.feed.component.PostCard
import com.neup.presentation.ui.feed.component.PostCardSkeleton
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiAction
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiEvent
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiState
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.feed_load_failed
import com.neup.resources.not_found_feed_button
import com.neup.resources.post_detail_back
import com.neup.resources.post_detail_not_found_subtitle
import com.neup.resources.post_detail_not_found_title
import com.neup.resources.post_detail_related_posts_title
import com.neup.resources.related_posts_empty
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object RelatedPostsScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 24.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneBottomPadding = 24.dp
    val webHeaderSpacing = 24.dp
    val phoneHeaderSpacing = 16.dp
    val webPostMinWidth = 300.dp
    val webItemSpacing = 20.dp
    val phoneItemSpacing = 12.dp
    val notFoundSpacing = 24.dp
}

private const val PHONE_COLUMN_COUNT = 1
private const val SKELETON_CARD_COUNT = 6

@Composable
fun RelatedPostsScreen(
    onNavigateBackToPostDetail: (Long) -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RelatedPostsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is RelatedPostsUiEvent.NavigateBackToPostDetail -> {
                    onNavigateBackToPostDetail(event.postId)
                }

                is RelatedPostsUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                RelatedPostsUiEvent.NavigateToFeed -> onNavigateToFeed()

                RelatedPostsUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.feed_load_failed))
                }
            }
        }
    }

    RelatedPostsContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun RelatedPostsContent(
    uiState: RelatedPostsUiState,
    onAction: (RelatedPostsUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val itemSpacing = relatedPostsItemSpacing(isPhone)

    Column(modifier = modifier.fillMaxSize()) {
        if (!isPhone) {
            NeupButton(
                text = stringResource(Res.string.post_detail_back),
                onClick = { onAction(RelatedPostsUiAction.BackClick) },
                modifier = Modifier.padding(
                    start = RelatedPostsScreenDimens.webHorizontalPadding,
                    top = RelatedPostsScreenDimens.webTopPadding,
                    end = RelatedPostsScreenDimens.webHorizontalPadding
                ),
                color = NeupButtonColor.SECONDARY
            )
        }

        LazyVerticalGrid(
            columns = relatedPostsGridColumns(isPhone),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = relatedPostsContentPadding(isPhone),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            userScrollEnabled = uiState.loadState !is LoadState.Loading
        ) {
            if (isPhone) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val backBottomPadding = RelatedPostsScreenDimens.phoneHeaderSpacing -
                        RelatedPostsScreenDimens.phoneItemSpacing

                    Box(modifier = Modifier.padding(bottom = backBottomPadding)) {
                        NeupButton(
                            text = stringResource(Res.string.post_detail_back),
                            onClick = { onAction(RelatedPostsUiAction.BackClick) },
                            color = NeupButtonColor.SECONDARY
                        )
                    }
                }
            }

            when (val loadState = uiState.loadState) {
                LoadState.Loading -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        NeupPageHeader(
                            title = stringResource(Res.string.post_detail_related_posts_title)
                        )
                    }

                    items(count = SKELETON_CARD_COUNT) { PostCardSkeleton() }
                }

                is LoadState.Loaded -> {
                    relatedPostItems(
                        posts = loadState.value,
                        isListLoadFailed = uiState.isListLoadFailed,
                        onPostClick = { postId ->
                            onAction(RelatedPostsUiAction.PostClick(postId))
                        },
                        onFeedClick = { onAction(RelatedPostsUiAction.FeedClick) },
                        onEndReach = { onAction(RelatedPostsUiAction.EndReach) },
                        onLoadMoreClick = { onAction(RelatedPostsUiAction.LoadMoreClick) }
                    )
                }

                LoadState.NotFound -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        RelatedPostsNotFoundSection(
                            onFeedClick = { onAction(RelatedPostsUiAction.FeedClick) }
                        )
                    }
                }

                LoadState.Failed -> {
                    item(span = { GridItemSpan(maxLineSpan) }) { NeupLoadFailedPlaceholder() }
                }
            }
        }
    }
}

private fun LazyGridScope.relatedPostItems(
    posts: CursorPageUiModel<PostUiModel>,
    isListLoadFailed: Boolean,
    onPostClick: (Long) -> Unit,
    onFeedClick: () -> Unit,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit
) {
    item(span = { GridItemSpan(maxLineSpan) }) {
        NeupPageHeader(title = stringResource(Res.string.post_detail_related_posts_title))
    }

    if (posts.items.isEmpty() && !posts.hasNext) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            NeupEmptyPlaceholder(
                message = stringResource(Res.string.related_posts_empty),
                actionText = stringResource(Res.string.not_found_feed_button),
                onActionClick = onFeedClick
            )
        }
    } else {
        items(items = posts.items, key = { post -> post.id }) { post ->
            PostCard(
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

@Composable
private fun RelatedPostsNotFoundSection(
    onFeedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(RelatedPostsScreenDimens.notFoundSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.post_detail_not_found_title),
            subtitle = stringResource(Res.string.post_detail_not_found_subtitle),
            horizontalAlignment = Alignment.CenterHorizontally
        )

        NeupButton(
            text = stringResource(Res.string.not_found_feed_button),
            onClick = onFeedClick
        )
    }
}

private fun relatedPostsItemSpacing(isPhone: Boolean): Dp =
    if (isPhone) {
        RelatedPostsScreenDimens.phoneItemSpacing
    } else {
        RelatedPostsScreenDimens.webItemSpacing
    }

private fun relatedPostsGridColumns(isPhone: Boolean): GridCells =
    if (isPhone) {
        GridCells.Fixed(PHONE_COLUMN_COUNT)
    } else {
        GridCells.Adaptive(minSize = RelatedPostsScreenDimens.webPostMinWidth)
    }

private fun relatedPostsContentPadding(isPhone: Boolean): PaddingValues =
    if (isPhone) {
        PaddingValues(
            start = RelatedPostsScreenDimens.phoneHorizontalPadding,
            top = RelatedPostsScreenDimens.phoneHeaderSpacing,
            end = RelatedPostsScreenDimens.phoneHorizontalPadding,
            bottom = RelatedPostsScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = RelatedPostsScreenDimens.webHorizontalPadding,
            top = RelatedPostsScreenDimens.webHeaderSpacing,
            end = RelatedPostsScreenDimens.webHorizontalPadding,
            bottom = RelatedPostsScreenDimens.webBottomPadding
        )
    }

@Preview(name = "웹사이트")
@Composable
private fun RelatedPostsContentWebPreview() {
    val loadState = LoadState.Loaded(DummyData.dummyRelatedPosts)

    NeupTheme {
        RelatedPostsContent(
            uiState = RelatedPostsUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun RelatedPostsContentPhonePreview() {
    val loadState = LoadState.Loaded(DummyData.dummyRelatedPosts)

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        RelatedPostsContent(
            uiState = RelatedPostsUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "겹치는 글 없음")
@Composable
private fun RelatedPostsContentEmptyPreview() {
    val emptyPosts = CursorPageUiModel<PostUiModel>(items = emptyList(), nextCursor = null)

    NeupTheme {
        RelatedPostsContent(
            uiState = RelatedPostsUiState(loadState = LoadState.Loaded(emptyPosts)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun RelatedPostsContentLoadingPreview() {
    NeupTheme {
        RelatedPostsContent(
            uiState = RelatedPostsUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "없는 글")
@Composable
private fun RelatedPostsContentNotFoundPreview() {
    NeupTheme {
        RelatedPostsContent(
            uiState = RelatedPostsUiState(loadState = LoadState.NotFound),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun RelatedPostsContentLoadFailedPreview() {
    NeupTheme {
        RelatedPostsContent(
            uiState = RelatedPostsUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}