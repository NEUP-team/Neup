package com.neup.presentation.ui.feed

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupEmptyPlaceholder
import com.neup.presentation.ui.component.NeupFilterChip
import com.neup.presentation.ui.component.NeupFilterChipType
import com.neup.presentation.ui.component.NeupLegalLinks
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageBar
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.dialog.NeupPageInputDialog
import com.neup.presentation.ui.feed.component.FeedCategoryTab
import com.neup.presentation.ui.feed.component.FeedWelcomeBar
import com.neup.presentation.ui.feed.component.PostActionBar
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
import com.neup.resources.feed_load_failed
import com.neup.resources.feed_post_count
import com.neup.resources.feed_subtitle
import com.neup.resources.feed_title
import com.neup.resources.post_detail_action_failed
import com.neup.resources.post_detail_bookmark_failed
import com.neup.resources.post_share_failed
import com.neup.resources.post_share_link_copied
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object FeedScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 16.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 8.dp
    val phoneBottomPadding = 24.dp
    val webHeaderTopPadding = 24.dp
    val phoneHeaderTopPadding = 12.dp
    val webItemSpacing = 36.dp
    val phoneItemSpacing = 26.dp
    val filterRowSpacing = 8.dp
    val categorySpacing = 20.dp
    val hookSpacing = 8.dp
}

private const val FIRST_PAGE = 1
private const val LIST_START_INDEX = 2
private const val SKELETON_CARD_COUNT = 3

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

                FeedUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }

                FeedUiEvent.ShowActionFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_action_failed))
                }

                FeedUiEvent.ShowBookmarkFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_bookmark_failed))
                }

                FeedUiEvent.ShowLinkCopiedSnackbar -> {
                    snackbar.show(getString(Res.string.post_share_link_copied))
                }

                FeedUiEvent.ShowShareFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_share_failed))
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
    val itemSpacing = if (isPhone) {
        FeedScreenDimens.phoneItemSpacing
    } else {
        FeedScreenDimens.webItemSpacing
    }
    val headerTopPadding = if (isPhone) {
        FeedScreenDimens.phoneHeaderTopPadding
    } else {
        FeedScreenDimens.webHeaderTopPadding
    }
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
    val page = uiState.loadState.loadedValue?.page ?: FIRST_PAGE
    val initialItemIndex = if (page > FIRST_PAGE) LIST_START_INDEX else 0
    val listState = key(uiState.pageMoveCount) {
        rememberLazyListState(initialFirstVisibleItemIndex = initialItemIndex)
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            userScrollEnabled = uiState.loadState !is LoadState.Loading
        ) {
            item {
                NeupPageHeader(
                    title = stringResource(Res.string.feed_title),
                    modifier = Modifier.padding(top = headerTopPadding),
                    subtitle = stringResource(Res.string.feed_subtitle)
                )
            }

            item {
                FeedFilterSection(
                    selectedCategory = uiState.selectedCategory,
                    onCategoryClick = { category ->
                        onAction(FeedUiAction.CategoryClick(category))
                    },
                    selectedHook = uiState.selectedHook,
                    onHookClick = { hook -> onAction(FeedUiAction.HookClick(hook)) }
                )
            }

            when (val loadState = uiState.loadState) {
                LoadState.Loading -> items(count = SKELETON_CARD_COUNT) { PostCardSkeleton() }

                is LoadState.Loaded -> {
                    postItems(
                        postPage = loadState.value,
                        loggedInUserId = uiState.loggedInUserId,
                        pageInputFieldState = pageInputFieldState,
                        isListLoading = uiState.isListLoading,
                        onClearFiltersClick = { onAction(FeedUiAction.ClearFiltersClick) },
                        onPostClick = { postId -> onAction(FeedUiAction.PostClick(postId)) },
                        onThanksClick = { postId -> onAction(FeedUiAction.ThanksClick(postId)) },
                        onThanksCancelClick = { postId ->
                            onAction(FeedUiAction.ThanksCancelClick(postId))
                        },
                        onShareClick = { postId -> onAction(FeedUiAction.ShareClick(postId)) },
                        onBookmarkClick = { postId ->
                            onAction(FeedUiAction.BookmarkClick(postId))
                        },
                        onBookmarkCancelClick = { postId ->
                            onAction(FeedUiAction.BookmarkCancelClick(postId))
                        },
                        onPageClick = { targetPage ->
                            onAction(FeedUiAction.PageClick(targetPage))
                        },
                        onPageInputClick = { onAction(FeedUiAction.PageInputClick) },
                        onPageInputSubmit = { onAction(FeedUiAction.PageInputSubmit) }
                    )
                }

                LoadState.NotFound, LoadState.Failed -> {
                    item { NeupLoadFailedPlaceholder() }
                }
            }

            item {
                NeupLegalLinks(
                    onTermsClick = { onAction(FeedUiAction.TermsClick) },
                    onPrivacyPolicyClick = { onAction(FeedUiAction.PrivacyPolicyClick) }
                )
            }
        }

        if (uiState.isWelcomeBarVisible) {
            FeedWelcomeBar(
                onHideTodayClick = { onAction(FeedUiAction.WelcomeHideTodayClick) },
                onCloseClick = { onAction(FeedUiAction.WelcomeCloseClick) }
            )
        }
    }

    if (uiState.isPageInputDialogVisible) {
        uiState.loadState.loadedValue?.let { postPage ->
            NeupPageInputDialog(
                totalPages = postPage.totalPages,
                inputFieldState = pageInputFieldState,
                onDismiss = { onAction(FeedUiAction.PageInputDismiss) },
                onSubmit = { onAction(FeedUiAction.PageInputSubmit) }
            )
        }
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
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FeedScreenDimens.filterRowSpacing)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(FeedScreenDimens.categorySpacing)
        ) {
            FeedCategoryTab(
                selected = selectedCategory == null,
                onClick = { onCategoryClick(null) },
                label = stringResource(Res.string.feed_filter_all)
            )

            PostCategory.entries.forEach { category ->
                category.labelRes()?.let { labelRes ->
                    FeedCategoryTab(
                        selected = category == selectedCategory,
                        onClick = { onCategoryClick(category) },
                        label = stringResource(labelRes)
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(FeedScreenDimens.hookSpacing),
            verticalArrangement = Arrangement.spacedBy(FeedScreenDimens.hookSpacing)
        ) {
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

private fun LazyListScope.postItems(
    postPage: PostPageUiModel,
    loggedInUserId: Long?,
    pageInputFieldState: TextFieldState,
    isListLoading: Boolean,
    onClearFiltersClick: () -> Unit,
    onPostClick: (Long) -> Unit,
    onThanksClick: (Long) -> Unit,
    onThanksCancelClick: (Long) -> Unit,
    onShareClick: (Long) -> Unit,
    onBookmarkClick: (Long) -> Unit,
    onBookmarkCancelClick: (Long) -> Unit,
    onPageClick: (Int) -> Unit,
    onPageInputClick: () -> Unit,
    onPageInputSubmit: () -> Unit
) {
    item {
        val postCountText = formatCount(postPage.totalCount)

        Text(
            text = stringResource(Res.string.feed_post_count, postCountText),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )
    }

    if (postPage.totalCount == 0) {
        item {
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
            ) {
                PostActionBar(
                    post = post,
                    isMine = post.authorId == loggedInUserId,
                    onThanksClick = { onThanksClick(post.id) },
                    onThanksCancelClick = { onThanksCancelClick(post.id) },
                    onCommentClick = { onPostClick(post.id) },
                    onShareClick = { onShareClick(post.id) },
                    onBookmarkClick = { onBookmarkClick(post.id) },
                    onBookmarkCancelClick = { onBookmarkCancelClick(post.id) }
                )
            }
        }
    }

    if (postPage.totalPages > 1) {
        item {
            NeupPageBar(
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