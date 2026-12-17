package com.neup.presentation.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.NeupPageHeaderSize
import com.neup.presentation.ui.feed.component.PostCard
import com.neup.presentation.ui.feed.component.PostCardSkeleton
import com.neup.presentation.ui.feed.model.FeedUiEvent
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.feed_load_failed
import com.neup.resources.feed_post_count
import com.neup.resources.feed_subtitle
import com.neup.resources.feed_title
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object FeedScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
    val webPostMinWidth = 300.dp
    val webItemSpacing = 20.dp
    val phoneItemSpacing = 12.dp
}

private const val PHONE_COLUMN_COUNT = 1
private const val SKELETON_CARD_COUNT = 6

@Composable
fun FeedScreen(
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                FeedUiEvent.ShowLoadFailedSnackbar -> snackbar.show(getString(Res.string.feed_load_failed))
            }
        }
    }

    FeedContent(
        uiState = uiState,
        modifier = modifier
    )
}

@Composable
private fun FeedContent(
    uiState: FeedUiState,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val contentPadding = if (isPhone) {
        PaddingValues(
            start = FeedScreenDimens.phoneHorizontalPadding,
            top = FeedScreenDimens.phoneTopPadding,
            end = FeedScreenDimens.phoneHorizontalPadding,
            bottom = FeedScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = FeedScreenDimens.webHorizontalPadding,
            top = FeedScreenDimens.webTopPadding,
            end = FeedScreenDimens.webHorizontalPadding,
            bottom = FeedScreenDimens.webBottomPadding
        )
    }
    val columns = if (isPhone) {
        GridCells.Fixed(PHONE_COLUMN_COUNT)
    } else {
        GridCells.Adaptive(minSize = FeedScreenDimens.webPostMinWidth)
    }
    val itemSpacing = if (isPhone) {
        FeedScreenDimens.phoneItemSpacing
    } else {
        FeedScreenDimens.webItemSpacing
    }

    LazyVerticalGrid(
        columns = columns,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(itemSpacing),
        horizontalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            NeupPageHeader(
                title = stringResource(Res.string.feed_title),
                subtitle = stringResource(Res.string.feed_subtitle),
                size = NeupPageHeaderSize.LARGE
            )
        }

        when {
            uiState.isLoading -> items(count = SKELETON_CARD_COUNT) { PostCardSkeleton() }

            uiState.posts != null -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val postCountText = formatCount(uiState.posts.size)

                    Text(
                        text = stringResource(Res.string.feed_post_count, postCountText),
                        color = NeupTheme.colors.textMuted,
                        style = NeupTheme.typography.bodySmRegular
                    )
                }

                items(items = uiState.posts, key = { post -> post.id }) { post ->
                    PostCard(
                        post = post,
                        onClick = {}
                    )
                }
            }

            else -> item(span = { GridItemSpan(maxLineSpan) }) { NeupLoadFailedPlaceholder() }
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun FeedContentWebPreview() {
    NeupTheme {
        FeedContent(
            uiState = FeedUiState(
                isLoading = false,
                posts = DummyData.dummyPosts
            )
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun FeedContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        FeedContent(
            uiState = FeedUiState(
                isLoading = false,
                posts = DummyData.dummyPosts
            )
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun FeedContentLoadingPreview() {
    NeupTheme {
        FeedContent(uiState = FeedUiState())
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun FeedContentLoadFailedPreview() {
    NeupTheme {
        FeedContent(
            uiState = FeedUiState(
                isLoading = false,
                posts = null
            )
        )
    }
}