package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object NeupPagingListDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBackTopPadding = 24.dp
    val webBottomPadding = 64.dp
    val webHeaderBottomPadding = 20.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBackTopPadding = 16.dp
    val phoneBottomPadding = 24.dp
    val phoneHeaderBottomPadding = 12.dp
    val footerTopPadding = 12.dp
}

@Composable
fun <T> NeupPagingList(
    title: String,
    loadState: LoadState<CursorPageUiModel<T>>,
    isListLoadFailed: Boolean,
    emptyMessage: String,
    itemKey: (T) -> Long,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasTopDivider: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    skeletonContent: @Composable () -> Unit,
    itemContent: @Composable (T) -> Unit
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val topPadding = pagingTopPadding(isPhone = isPhone, hasBackButton = onBackClick != null)
    val headerPadding = if (isPhone) {
        PaddingValues(
            start = NeupPagingListDimens.phoneHorizontalPadding,
            top = topPadding,
            end = NeupPagingListDimens.phoneHorizontalPadding,
            bottom = NeupPagingListDimens.phoneHeaderBottomPadding
        )
    } else {
        PaddingValues(
            start = NeupPagingListDimens.webHorizontalPadding,
            top = topPadding,
            end = NeupPagingListDimens.webHorizontalPadding,
            bottom = NeupPagingListDimens.webHeaderBottomPadding
        )
    }
    val bottomPadding = if (isPhone) {
        NeupPagingListDimens.phoneBottomPadding
    } else {
        NeupPagingListDimens.webBottomPadding
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (!isPhone) {
            NeupPageHeader(
                title = title,
                modifier = Modifier.padding(headerPadding),
                onBackClick = onBackClick
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = bottomPadding),
            userScrollEnabled = loadState !is LoadState.Loading
        ) {
            if (isPhone) {
                item {
                    NeupPageHeader(
                        title = title,
                        modifier = Modifier.padding(headerPadding),
                        onBackClick = onBackClick
                    )
                }
            }

            when (loadState) {
                LoadState.Loading -> item { skeletonContent() }

                is LoadState.Loaded -> {
                    pagingItems(
                        cursorPage = loadState.value,
                        isListLoadFailed = isListLoadFailed,
                        emptyMessage = emptyMessage,
                        hasTopDivider = hasTopDivider,
                        itemKey = itemKey,
                        onEndReach = onEndReach,
                        onLoadMoreClick = onLoadMoreClick,
                        itemContent = itemContent
                    )
                }

                LoadState.NotFound, LoadState.Failed -> item { NeupLoadFailedPlaceholder() }
            }
        }
    }
}

private fun <T> LazyListScope.pagingItems(
    cursorPage: CursorPageUiModel<T>,
    isListLoadFailed: Boolean,
    emptyMessage: String,
    hasTopDivider: Boolean,
    itemKey: (T) -> Long,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit,
    itemContent: @Composable (T) -> Unit
) {
    if (cursorPage.items.isEmpty() && !cursorPage.hasNext) {
        item {
            val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
            val horizontalPadding = if (isPhone) {
                NeupPagingListDimens.phoneHorizontalPadding
            } else {
                NeupPagingListDimens.webHorizontalPadding
            }
            val emptyStyle = if (isPhone) {
                NeupTheme.typography.bodySmRegular
            } else {
                NeupTheme.typography.bodyMdRegular
            }

            Text(
                text = emptyMessage,
                modifier = Modifier.padding(horizontal = horizontalPadding),
                color = NeupTheme.colors.textMuted,
                style = emptyStyle
            )
        }
    } else {
        if (hasTopDivider) {
            item { HorizontalDivider(color = NeupTheme.colors.borderDefault) }
        }

        items(items = cursorPage.items, key = itemKey) { item ->
            itemContent(item)

            HorizontalDivider(color = NeupTheme.colors.borderDefault)
        }
    }

    if (cursorPage.hasNext) {
        item {
            LaunchedEffect(cursorPage.nextCursor) { onEndReach() }

            NeupListFooter(
                isLoading = !isListLoadFailed,
                onLoadMoreClick = onLoadMoreClick,
                modifier = Modifier.padding(top = NeupPagingListDimens.footerTopPadding)
            )
        }
    }
}

private fun pagingTopPadding(isPhone: Boolean, hasBackButton: Boolean): Dp = when {
    isPhone && hasBackButton -> NeupPagingListDimens.phoneBackTopPadding
    isPhone -> NeupPagingListDimens.phoneTopPadding
    hasBackButton -> NeupPagingListDimens.webBackTopPadding
    else -> NeupPagingListDimens.webTopPadding
}

@Preview(name = "웹사이트")
@Composable
private fun NeupPagingListWebPreview() {
    val cursorPage = CursorPageUiModel(items = listOf(1L, 2L, 3L), nextCursor = "3")

    NeupTheme {
        NeupPagingList(
            title = "새 소식",
            loadState = LoadState.Loaded(cursorPage),
            isListLoadFailed = false,
            emptyMessage = "아직 새 소식이 없어요.",
            itemKey = { id -> id },
            onEndReach = {},
            onLoadMoreClick = {},
            skeletonContent = {}
        ) { id ->
            Text(text = "소식 $id")
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun NeupPagingListPhonePreview() {
    val cursorPage = CursorPageUiModel(items = listOf(1L, 2L, 3L), nextCursor = "3")

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NeupPagingList(
            title = "내가 쓴 댓글",
            loadState = LoadState.Loaded(cursorPage),
            isListLoadFailed = true,
            emptyMessage = "소개 글에 댓글을 남기면 여기에 모여요.",
            itemKey = { id -> id },
            onEndReach = {},
            onLoadMoreClick = {},
            hasTopDivider = true,
            onBackClick = {},
            skeletonContent = {}
        ) { id ->
            Text(text = "댓글 $id")
        }
    }
}