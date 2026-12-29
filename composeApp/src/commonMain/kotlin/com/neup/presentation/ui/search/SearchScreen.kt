package com.neup.presentation.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupCardGridCells
import com.neup.presentation.ui.component.NeupEmptyPlaceholder
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageBar
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.component.dialog.NeupPageInputDialog
import com.neup.presentation.ui.feed.model.PostPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.search.component.SearchPostCard
import com.neup.presentation.ui.search.component.SearchPostCardSkeleton
import com.neup.presentation.ui.search.model.SearchUiAction
import com.neup.presentation.ui.search.model.SearchUiEvent
import com.neup.presentation.ui.search.model.SearchUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.feed_load_failed
import com.neup.resources.feed_post_count
import com.neup.resources.search_empty_message
import com.neup.resources.search_guide
import com.neup.resources.search_load_failed_message
import com.neup.resources.search_placeholder
import com.neup.resources.search_submit
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object SearchScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
    val webRowSpacing = 28.dp
    val webColumnSpacing = 20.dp
    val phoneRowSpacing = 20.dp
    val phoneColumnSpacing = 12.dp
    val keywordSpacing = 8.dp
    val searchButtonMinHeight = 50.dp
}

private const val PHONE_COLUMN_COUNT = 2
private const val FIRST_PAGE = 1
private const val LIST_START_INDEX = 1
private const val SKELETON_CARD_COUNT = 8

@Composable
fun SearchScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is SearchUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                SearchUiEvent.HideKeyboard -> focusManager.clearFocus()

                SearchUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.feed_load_failed))
                }

                SearchUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }
            }
        }
    }

    SearchContent(
        uiState = uiState,
        keywordFieldState = viewModel.keywordFieldState,
        pageInputFieldState = viewModel.pageInputFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun SearchContent(
    uiState: SearchUiState,
    keywordFieldState: TextFieldState,
    pageInputFieldState: TextFieldState,
    onAction: (SearchUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val columns = if (isPhone) GridCells.Fixed(PHONE_COLUMN_COUNT) else NeupCardGridCells
    val rowSpacing = if (isPhone) {
        SearchScreenDimens.phoneRowSpacing
    } else {
        SearchScreenDimens.webRowSpacing
    }
    val columnSpacing = if (isPhone) {
        SearchScreenDimens.phoneColumnSpacing
    } else {
        SearchScreenDimens.webColumnSpacing
    }
    val contentPadding = if (isPhone) {
        PaddingValues(
            start = SearchScreenDimens.phoneHorizontalPadding,
            top = SearchScreenDimens.phoneTopPadding,
            end = SearchScreenDimens.phoneHorizontalPadding,
            bottom = SearchScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = SearchScreenDimens.webHorizontalPadding,
            top = SearchScreenDimens.webTopPadding,
            end = SearchScreenDimens.webHorizontalPadding,
            bottom = SearchScreenDimens.webBottomPadding
        )
    }
    val searchedKeyword = uiState.searchedKeyword
    val page = uiState.loadState.loadedValue?.page ?: FIRST_PAGE
    val initialItemIndex = if (page > FIRST_PAGE) LIST_START_INDEX else 0

    val gridState = key(page) {
        rememberLazyGridState(initialFirstVisibleItemIndex = initialItemIndex)
    }

    LazyVerticalGrid(
        columns = columns,
        modifier = modifier.fillMaxSize(),
        state = gridState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(rowSpacing),
        horizontalArrangement = Arrangement.spacedBy(columnSpacing),
        userScrollEnabled = !uiState.isSearching
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SearchKeywordSection(
                keywordFieldState = keywordFieldState,
                isSearched = searchedKeyword != null,
                isSearchEnabled = uiState.isKeywordInputFilled,
                onSearchClick = { onAction(SearchUiAction.SearchClick) }
            )
        }

        if (searchedKeyword == null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                NeupEmptyPlaceholder(message = stringResource(Res.string.search_guide))
            }
        } else {
            when (val loadState = uiState.loadState) {
                LoadState.Loading -> {
                    items(count = SKELETON_CARD_COUNT) { SearchPostCardSkeleton() }
                }

                is LoadState.Loaded -> {
                    postItems(
                        searchedKeyword = searchedKeyword,
                        postPage = loadState.value,
                        pageInputFieldState = pageInputFieldState,
                        isListLoading = uiState.isListLoading,
                        onPostClick = { postId -> onAction(SearchUiAction.PostClick(postId)) },
                        onPageClick = { targetPage ->
                            onAction(SearchUiAction.PageClick(targetPage))
                        },
                        onPageInputClick = { onAction(SearchUiAction.PageInputClick) },
                        onPageInputSubmit = { onAction(SearchUiAction.PageInputSubmit) }
                    )
                }

                LoadState.NotFound, LoadState.Failed -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        NeupLoadFailedPlaceholder(
                            message = stringResource(Res.string.search_load_failed_message)
                        )
                    }
                }
            }
        }
    }

    if (uiState.isPageInputDialogVisible) {
        uiState.loadState.loadedValue?.let { postPage ->
            NeupPageInputDialog(
                totalPages = postPage.totalPages,
                inputFieldState = pageInputFieldState,
                onDismiss = { onAction(SearchUiAction.PageInputDismiss) },
                onSubmit = { onAction(SearchUiAction.PageInputSubmit) }
            )
        }
    }
}

@Composable
private fun SearchKeywordSection(
    keywordFieldState: TextFieldState,
    isSearched: Boolean,
    isSearchEnabled: Boolean,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        if (!isSearched) focusRequester.requestFocus()
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SearchScreenDimens.keywordSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NeupTextField(
            state = keywordFieldState,
            placeholder = stringResource(Res.string.search_placeholder),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            maxLength = SearchUiState.KEYWORD_MAX_LENGTH,
            imeAction = ImeAction.Search,
            onKeyboardAction = { onSearchClick() }
        )

        NeupButton(
            text = stringResource(Res.string.search_submit),
            onClick = onSearchClick,
            modifier = Modifier.heightIn(min = SearchScreenDimens.searchButtonMinHeight),
            enabled = isSearchEnabled
        )
    }
}

private fun LazyGridScope.postItems(
    searchedKeyword: String,
    postPage: PostPageUiModel,
    pageInputFieldState: TextFieldState,
    isListLoading: Boolean,
    onPostClick: (Long) -> Unit,
    onPageClick: (Int) -> Unit,
    onPageInputClick: () -> Unit,
    onPageInputSubmit: () -> Unit
) {
    if (postPage.totalCount == 0) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            NeupEmptyPlaceholder(
                message = stringResource(Res.string.search_empty_message, searchedKeyword)
            )
        }
    } else {
        item(span = { GridItemSpan(maxLineSpan) }) {
            val postCountText = formatCount(postPage.totalCount)

            Text(
                text = stringResource(Res.string.feed_post_count, postCountText),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodySmRegular
            )
        }

        items(items = postPage.items, key = { post -> post.id }) { post ->
            SearchPostCard(
                post = post,
                onClick = { onPostClick(post.id) }
            )
        }
    }

    if (postPage.totalPages > 1) {
        item(span = { GridItemSpan(maxLineSpan) }) {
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
private fun SearchContentWebPreview() {
    NeupTheme {
        SearchContent(
            uiState = SearchUiState(
                searchedKeyword = "뜨개질",
                loadState = LoadState.Loaded(DummyData.dummyPostPage)
            ),
            keywordFieldState = rememberTextFieldState("뜨개질"),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun SearchContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        SearchContent(
            uiState = SearchUiState(
                searchedKeyword = "뜨개질",
                loadState = LoadState.Loaded(DummyData.dummyPostPage)
            ),
            keywordFieldState = rememberTextFieldState("뜨개질"),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "검색 전")
@Composable
private fun SearchContentGuidePreview() {
    NeupTheme {
        SearchContent(
            uiState = SearchUiState(),
            keywordFieldState = rememberTextFieldState(),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun SearchContentLoadingPreview() {
    NeupTheme {
        SearchContent(
            uiState = SearchUiState(searchedKeyword = "뜨개질"),
            keywordFieldState = rememberTextFieldState("뜨개질"),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun SearchContentLoadFailedPreview() {
    NeupTheme {
        SearchContent(
            uiState = SearchUiState(
                searchedKeyword = "뜨개질",
                loadState = LoadState.Failed
            ),
            keywordFieldState = rememberTextFieldState("뜨개질"),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "맞는 글 없음")
@Composable
private fun SearchContentEmptyPreview() {
    val emptyPostPage = DummyData.dummyPostPage.copy(
        items = emptyList(),
        totalPages = 0,
        totalCount = 0
    )

    NeupTheme {
        SearchContent(
            uiState = SearchUiState(
                searchedKeyword = "뜨개질",
                loadState = LoadState.Loaded(emptyPostPage)
            ),
            keywordFieldState = rememberTextFieldState("뜨개질"),
            pageInputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}