package com.neup.presentation.ui.component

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

private object NeupPagingGridDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 24.dp
    val webBottomPadding = 64.dp
    val webHeaderSpacing = 24.dp
    val webItemSpacing = 20.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 16.dp
    val phoneBottomPadding = 24.dp
    val phoneItemSpacing = 12.dp
    val webPhotoCardRowSpacing = 28.dp
    val phonePhotoCardRowSpacing = 20.dp
    val webListItemSpacing = 36.dp
    val phoneListItemSpacing = 26.dp
}

enum class NeupPagingGridType {
    CARD,
    PHOTO_CARD,
    LIST
}

private const val SINGLE_COLUMN_COUNT = 1
private const val PHONE_PHOTO_CARD_COLUMN_COUNT = 2
private const val SKELETON_ITEM_COUNT = 6

@Composable
fun <T> NeupPagingGrid(
    title: String,
    loadState: LoadState<CursorPageUiModel<T>>,
    isListLoadFailed: Boolean,
    itemKey: (T) -> Long,
    onBackClick: () -> Unit,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: NeupPagingGridType = NeupPagingGridType.CARD,
    notFoundContent: @Composable () -> Unit = { NeupLoadFailedPlaceholder() },
    skeletonContent: @Composable () -> Unit,
    emptyContent: @Composable () -> Unit,
    itemContent: @Composable (T) -> Unit
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val columns = pagingColumns(isPhone = isPhone, type = type)
    val rowSpacing = pagingRowSpacing(isPhone = isPhone, type = type)
    val columnSpacing = if (isPhone) {
        NeupPagingGridDimens.phoneItemSpacing
    } else {
        NeupPagingGridDimens.webItemSpacing
    }
    val contentPadding = if (isPhone) {
        PaddingValues(
            start = NeupPagingGridDimens.phoneHorizontalPadding,
            top = NeupPagingGridDimens.phoneTopPadding,
            end = NeupPagingGridDimens.phoneHorizontalPadding,
            bottom = NeupPagingGridDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = NeupPagingGridDimens.webHorizontalPadding,
            top = NeupPagingGridDimens.webHeaderSpacing,
            end = NeupPagingGridDimens.webHorizontalPadding,
            bottom = NeupPagingGridDimens.webBottomPadding
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (!isPhone) {
            NeupPageHeader(
                title = title,
                modifier = Modifier.padding(
                    start = NeupPagingGridDimens.webHorizontalPadding,
                    top = NeupPagingGridDimens.webTopPadding,
                    end = NeupPagingGridDimens.webHorizontalPadding
                ),
                onBackClick = onBackClick
            )
        }

        LazyVerticalGrid(
            columns = columns,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(rowSpacing),
            horizontalArrangement = Arrangement.spacedBy(columnSpacing),
            userScrollEnabled = loadState !is LoadState.Loading
        ) {
            if (isPhone) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    NeupPageHeader(
                        title = title,
                        onBackClick = onBackClick
                    )
                }
            }

            when (loadState) {
                LoadState.Loading -> items(count = SKELETON_ITEM_COUNT) { skeletonContent() }

                is LoadState.Loaded -> {
                    pagingItems(
                        cursorPage = loadState.value,
                        isListLoadFailed = isListLoadFailed,
                        itemKey = itemKey,
                        onEndReach = onEndReach,
                        onLoadMoreClick = onLoadMoreClick,
                        emptyContent = emptyContent,
                        itemContent = itemContent
                    )
                }

                LoadState.NotFound -> {
                    item(span = { GridItemSpan(maxLineSpan) }) { notFoundContent() }
                }

                LoadState.Failed -> {
                    item(span = { GridItemSpan(maxLineSpan) }) { NeupLoadFailedPlaceholder() }
                }
            }
        }
    }
}

private fun <T> LazyGridScope.pagingItems(
    cursorPage: CursorPageUiModel<T>,
    isListLoadFailed: Boolean,
    itemKey: (T) -> Long,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit,
    emptyContent: @Composable () -> Unit,
    itemContent: @Composable (T) -> Unit
) {
    if (cursorPage.items.isEmpty() && !cursorPage.hasNext) {
        item(span = { GridItemSpan(maxLineSpan) }) { emptyContent() }
    } else {
        items(items = cursorPage.items, key = itemKey) { item -> itemContent(item) }
    }

    if (cursorPage.hasNext) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            LaunchedEffect(cursorPage.nextCursor) { onEndReach() }

            NeupListFooter(
                isLoading = !isListLoadFailed,
                onLoadMoreClick = onLoadMoreClick
            )
        }
    }
}

private fun pagingColumns(isPhone: Boolean, type: NeupPagingGridType): GridCells = when (type) {
    NeupPagingGridType.CARD -> {
        if (isPhone) GridCells.Fixed(SINGLE_COLUMN_COUNT) else NeupCardGridCells
    }

    NeupPagingGridType.PHOTO_CARD -> {
        if (isPhone) GridCells.Fixed(PHONE_PHOTO_CARD_COLUMN_COUNT) else NeupCardGridCells
    }

    NeupPagingGridType.LIST -> GridCells.Fixed(SINGLE_COLUMN_COUNT)
}

private fun pagingRowSpacing(isPhone: Boolean, type: NeupPagingGridType): Dp = when (type) {
    NeupPagingGridType.CARD -> {
        if (isPhone) {
            NeupPagingGridDimens.phoneItemSpacing
        } else {
            NeupPagingGridDimens.webItemSpacing
        }
    }

    NeupPagingGridType.PHOTO_CARD -> {
        if (isPhone) {
            NeupPagingGridDimens.phonePhotoCardRowSpacing
        } else {
            NeupPagingGridDimens.webPhotoCardRowSpacing
        }
    }

    NeupPagingGridType.LIST -> {
        if (isPhone) {
            NeupPagingGridDimens.phoneListItemSpacing
        } else {
            NeupPagingGridDimens.webListItemSpacing
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun NeupPagingGridWebPreview() {
    val cursorPage = CursorPageUiModel(items = listOf(1L, 2L, 3L, 4L, 5L), nextCursor = "5")

    NeupTheme {
        NeupPagingGrid(
            title = "내가 소개한 것",
            loadState = LoadState.Loaded(cursorPage),
            isListLoadFailed = false,
            itemKey = { id -> id },
            onBackClick = {},
            onEndReach = {},
            onLoadMoreClick = {},
            skeletonContent = {},
            emptyContent = {}
        ) { id ->
            Text(text = "카드 $id")
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun NeupPagingGridPhonePreview() {
    val cursorPage = CursorPageUiModel(items = listOf(1L, 2L, 3L), nextCursor = "3")

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NeupPagingGrid(
            title = "내가 소개한 것",
            loadState = LoadState.Loaded(cursorPage),
            isListLoadFailed = true,
            itemKey = { id -> id },
            onBackClick = {},
            onEndReach = {},
            onLoadMoreClick = {},
            skeletonContent = {},
            emptyContent = {}
        ) { id ->
            Text(text = "카드 $id")
        }
    }
}