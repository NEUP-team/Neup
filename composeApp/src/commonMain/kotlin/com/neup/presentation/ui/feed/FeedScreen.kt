package com.neup.presentation.ui.feed

import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupEmptyPlaceholder
import com.neup.presentation.ui.component.NeupFilterChip
import com.neup.presentation.ui.component.NeupFilterChipType
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.NeupPageHeaderSize
import com.neup.presentation.ui.feed.component.FeedFilterRow
import com.neup.presentation.ui.feed.component.FeedPageBar
import com.neup.presentation.ui.feed.component.FeedPageInputDialog
import com.neup.presentation.ui.feed.component.PostCard
import com.neup.presentation.ui.feed.component.PostCardSkeleton
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiEvent
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.feed.model.PostPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.feed_clear_filters
import com.neup.resources.feed_empty_message
import com.neup.resources.feed_filter_all
import com.neup.resources.feed_filter_category
import com.neup.resources.feed_filter_hook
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
    val filterRadius = 16.dp
    val filterBorderWidth = 1.dp
    val webFilterPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
    val phoneFilterPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val webFilterRowSpacing = 14.dp
    val phoneFilterRowSpacing = 12.dp
}

private const val PHONE_COLUMN_COUNT = 1
private const val FIRST_PAGE = 1
private const val PHONE_LIST_START_INDEX = 1
private const val SKELETON_CARD_COUNT = 6

@Composable
fun FeedScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is FeedUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                FeedUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.feed_load_failed))
                }
            }
        }
    }

    FeedContent(
        uiState = uiState,
        pageInputFieldState = viewModel.pageInputFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun FeedContent(
    uiState: FeedUiState,
    pageInputFieldState: TextFieldState,
    onAction: (FeedUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val itemSpacing = feedItemSpacing(isPhone)
    val page = uiState.loadState.loadedValue?.page ?: FIRST_PAGE
    val initialItemIndex = if (isPhone && page > FIRST_PAGE) PHONE_LIST_START_INDEX else 0
    val webFilter = if (isPhone) null else uiState.selectedCategory to uiState.selectedHook
    val gridState = key(uiState.pageMoveCount, webFilter) {
        rememberLazyGridState(initialFirstVisibleItemIndex = initialItemIndex)
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (!isPhone) {
            FeedHeaderSection(
                selectedCategory = uiState.selectedCategory,
                onCategoryClick = { category -> onAction(FeedUiAction.CategoryClick(category)) },
                selectedHook = uiState.selectedHook,
                onHookClick = { hook -> onAction(FeedUiAction.HookClick(hook)) },
                modifier = Modifier.padding(
                    start = FeedScreenDimens.webHorizontalPadding,
                    top = FeedScreenDimens.webTopPadding,
                    end = FeedScreenDimens.webHorizontalPadding
                )
            )
        }

        LazyVerticalGrid(
            columns = feedGridColumns(isPhone),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            state = gridState,
            contentPadding = feedListPadding(isPhone),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            userScrollEnabled = uiState.loadState !is LoadState.Loading
        ) {
            if (isPhone) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val headerTopPadding =
                        FeedScreenDimens.phoneTopPadding - FeedScreenDimens.phoneItemSpacing

                    FeedHeaderSection(
                        selectedCategory = uiState.selectedCategory,
                        onCategoryClick = { category ->
                            onAction(FeedUiAction.CategoryClick(category))
                        },
                        selectedHook = uiState.selectedHook,
                        onHookClick = { hook -> onAction(FeedUiAction.HookClick(hook)) },
                        modifier = Modifier.padding(top = headerTopPadding)
                    )
                }
            }

            when (val loadState = uiState.loadState) {
                LoadState.Loading -> items(count = SKELETON_CARD_COUNT) { PostCardSkeleton() }

                is LoadState.Loaded -> {
                    postItems(
                        postPage = loadState.value,
                        pageInputFieldState = pageInputFieldState,
                        isListLoading = uiState.isListLoading,
                        onClearFiltersClick = { onAction(FeedUiAction.ClearFiltersClick) },
                        onPostClick = { postId -> onAction(FeedUiAction.PostClick(postId)) },
                        onPageClick = { targetPage ->
                            onAction(FeedUiAction.PageClick(targetPage))
                        },
                        onPageInputClick = { onAction(FeedUiAction.PageInputClick) },
                        onPageInputSubmit = { onAction(FeedUiAction.PageInputSubmit) }
                    )
                }

                LoadState.NotFound, LoadState.Failed -> {
                    item(span = { GridItemSpan(maxLineSpan) }) { NeupLoadFailedPlaceholder() }
                }
            }
        }
    }

    if (uiState.isPageInputDialogVisible) {
        uiState.loadState.loadedValue?.let { postPage ->
            FeedPageInputDialog(
                totalPages = postPage.totalPages,
                inputFieldState = pageInputFieldState,
                onDismiss = { onAction(FeedUiAction.PageInputDismiss) },
                onSubmit = { onAction(FeedUiAction.PageInputSubmit) }
            )
        }
    }
}

@Composable
private fun FeedHeaderSection(
    selectedCategory: PostCategory?,
    onCategoryClick: (PostCategory?) -> Unit,
    selectedHook: PostHook?,
    onHookClick: (PostHook) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val itemSpacing = feedItemSpacing(isPhone)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.feed_title),
            subtitle = stringResource(Res.string.feed_subtitle),
            size = NeupPageHeaderSize.LARGE
        )

        FeedFilterSection(
            selectedCategory = selectedCategory,
            onCategoryClick = onCategoryClick,
            selectedHook = selectedHook,
            onHookClick = onHookClick
        )
    }
}

@Composable
private fun FeedFilterSection(
    selectedCategory: PostCategory?,
    onCategoryClick: (PostCategory?) -> Unit,
    selectedHook: PostHook?,
    onHookClick: (PostHook) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val shape = RoundedCornerShape(FeedScreenDimens.filterRadius)
    val padding = if (isPhone) {
        FeedScreenDimens.phoneFilterPadding
    } else {
        FeedScreenDimens.webFilterPadding
    }
    val rowSpacing = if (isPhone) {
        FeedScreenDimens.phoneFilterRowSpacing
    } else {
        FeedScreenDimens.webFilterRowSpacing
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = FeedScreenDimens.filterBorderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(rowSpacing)
    ) {
        FeedFilterRow(label = stringResource(Res.string.feed_filter_category)) {
            NeupFilterChip(
                label = stringResource(Res.string.feed_filter_all),
                selected = selectedCategory == null,
                onClick = { onCategoryClick(null) }
            )

            PostCategory.entries.forEach { category ->
                category.labelRes()?.let { labelRes ->
                    NeupFilterChip(
                        label = stringResource(labelRes),
                        selected = category == selectedCategory,
                        onClick = { onCategoryClick(category) }
                    )
                }
            }
        }

        FeedFilterRow(label = stringResource(Res.string.feed_filter_hook)) {
            PostHook.entries.forEach { hook ->
                hook.labelRes()?.let { labelRes ->
                    NeupFilterChip(
                        label = stringResource(labelRes),
                        selected = hook == selectedHook,
                        onClick = { onHookClick(hook) },
                        type = NeupFilterChipType.HOOK
                    )
                }
            }
        }
    }
}

private fun LazyGridScope.postItems(
    postPage: PostPageUiModel,
    pageInputFieldState: TextFieldState,
    isListLoading: Boolean,
    onClearFiltersClick: () -> Unit,
    onPostClick: (Long) -> Unit,
    onPageClick: (Int) -> Unit,
    onPageInputClick: () -> Unit,
    onPageInputSubmit: () -> Unit
) {
    item(span = { GridItemSpan(maxLineSpan) }) {
        val postCountText = formatCount(postPage.totalCount)

        Text(
            text = stringResource(Res.string.feed_post_count, postCountText),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )
    }

    if (postPage.totalCount == 0) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            NeupEmptyPlaceholder(
                message = stringResource(Res.string.feed_empty_message),
                actionText = stringResource(Res.string.feed_clear_filters),
                onActionClick = onClearFiltersClick
            )
        }
    } else {
        items(items = postPage.items, key = { post -> post.id }) { post ->
            PostCard(
                post = post,
                onClick = { onPostClick(post.id) }
            )
        }
    }

    if (postPage.totalPages > 1) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            FeedPageBar(
                page = postPage.page,
                totalPages = postPage.totalPages,
                inputFieldState = pageInputFieldState,
                enabled = !isListLoading,
                onPageClick = onPageClick,
                onInputClick = onPageInputClick,
                onInputSubmit = onPageInputSubmit
            )
        }
    }
}

private fun feedItemSpacing(isPhone: Boolean): Dp =
    if (isPhone) FeedScreenDimens.phoneItemSpacing else FeedScreenDimens.webItemSpacing

private fun feedGridColumns(isPhone: Boolean): GridCells =
    if (isPhone) {
        GridCells.Fixed(PHONE_COLUMN_COUNT)
    } else {
        GridCells.Adaptive(minSize = FeedScreenDimens.webPostMinWidth)
    }

private fun feedListPadding(isPhone: Boolean): PaddingValues =
    if (isPhone) {
        PaddingValues(
            start = FeedScreenDimens.phoneHorizontalPadding,
            top = FeedScreenDimens.phoneItemSpacing,
            end = FeedScreenDimens.phoneHorizontalPadding,
            bottom = FeedScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = FeedScreenDimens.webHorizontalPadding,
            top = FeedScreenDimens.webItemSpacing,
            end = FeedScreenDimens.webHorizontalPadding,
            bottom = FeedScreenDimens.webBottomPadding
        )
    }

@Preview(name = "웹사이트")
@Composable
private fun FeedContentWebPreview() {
    NeupTheme {
        FeedContent(
            uiState = FeedUiState(loadState = LoadState.Loaded(DummyData.dummyPostPage)),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun FeedContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        FeedContent(
            uiState = FeedUiState(loadState = LoadState.Loaded(DummyData.dummyPostPage)),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun FeedContentLoadingPreview() {
    NeupTheme {
        FeedContent(
            uiState = FeedUiState(),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun FeedContentLoadFailedPreview() {
    NeupTheme {
        FeedContent(
            uiState = FeedUiState(loadState = LoadState.Failed),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "조건에 맞는 글 없음")
@Composable
private fun FeedContentEmptyPreview() {
    val emptyPostPage = DummyData.dummyPostPage.copy(
        items = emptyList(),
        totalPages = 0,
        totalCount = 0
    )

    NeupTheme {
        FeedContent(
            uiState = FeedUiState(
                loadState = LoadState.Loaded(emptyPostPage),
                selectedHook = PostHook.WORLDVIEW
            ),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}