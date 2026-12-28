package com.neup.presentation.ui.feed.relatedposts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupEmptyPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.NeupPagingGrid
import com.neup.presentation.ui.component.NeupPagingGridType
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
import com.neup.resources.post_detail_not_found_subtitle
import com.neup.resources.post_detail_not_found_title
import com.neup.resources.post_detail_related_posts_title
import com.neup.resources.related_posts_empty
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object RelatedPostsScreenDimens {
    val notFoundSpacing = 24.dp
}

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
    NeupPagingGrid(
        title = stringResource(Res.string.post_detail_related_posts_title),
        loadState = uiState.loadState,
        isListLoadFailed = uiState.isListLoadFailed,
        itemKey = { post -> post.id },
        onBackClick = { onAction(RelatedPostsUiAction.BackClick) },
        onEndReach = { onAction(RelatedPostsUiAction.EndReach) },
        onLoadMoreClick = { onAction(RelatedPostsUiAction.LoadMoreClick) },
        modifier = modifier,
        type = NeupPagingGridType.LIST,
        notFoundContent = {
            RelatedPostsNotFoundSection(
                onFeedClick = { onAction(RelatedPostsUiAction.FeedClick) }
            )
        },
        skeletonContent = { PostCardSkeleton() },
        emptyContent = {
            NeupEmptyPlaceholder(
                message = stringResource(Res.string.related_posts_empty),
                actionText = stringResource(Res.string.not_found_feed_button),
                onActionClick = { onAction(RelatedPostsUiAction.FeedClick) }
            )
        }
    ) { post ->
        PostCard(
            post = post,
            onClick = { onAction(RelatedPostsUiAction.PostClick(post.id)) }
        )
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