package com.neup.presentation.ui.mypage.mybookmarks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupEmptyPlaceholder
import com.neup.presentation.ui.component.NeupPagingGrid
import com.neup.presentation.ui.component.neupShimmer
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.component.MyBookmarkCard
import com.neup.presentation.ui.mypage.component.MyPageCardSkeleton
import com.neup.presentation.ui.mypage.model.MyBookmarkUiModel
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiAction
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiEvent
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_page_bookmarks_empty
import com.neup.resources.my_page_bookmarks_title
import com.neup.resources.my_page_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MyBookmarksScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyBookmarksViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyBookmarksUiEvent.NavigateBack -> onNavigateBack()

                is MyBookmarksUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                MyBookmarksUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_load_failed))
                }
            }
        }
    }

    MyBookmarksContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyBookmarksContent(
    uiState: MyBookmarksUiState,
    onAction: (MyBookmarksUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    NeupPagingGrid(
        title = stringResource(Res.string.my_page_bookmarks_title),
        loadState = uiState.loadState,
        isListLoadFailed = uiState.isListLoadFailed,
        itemKey = { bookmark -> bookmark.id },
        onBackClick = { onAction(MyBookmarksUiAction.BackClick) },
        onEndReach = { onAction(MyBookmarksUiAction.EndReach) },
        onLoadMoreClick = { onAction(MyBookmarksUiAction.LoadMoreClick) },
        modifier = modifier,
        skeletonContent = { MyPageCardSkeleton(modifier = Modifier.neupShimmer()) },
        emptyContent = {
            NeupEmptyPlaceholder(message = stringResource(Res.string.my_page_bookmarks_empty))
        }
    ) { bookmark ->
        MyBookmarkCard(
            bookmark = bookmark,
            onClick = { onAction(MyBookmarksUiAction.PostClick(bookmark.id)) }
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyBookmarksContentWebPreview() {
    val bookmarks = CursorPageUiModel(items = DummyData.dummyMyBookmarks, nextCursor = "6")
    val loadState = LoadState.Loaded(bookmarks)

    NeupTheme {
        MyBookmarksContent(
            uiState = MyBookmarksUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyBookmarksContentPhonePreview() {
    val bookmarks = CursorPageUiModel(items = DummyData.dummyMyBookmarks, nextCursor = "6")
    val loadState = LoadState.Loaded(bookmarks)

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyBookmarksContent(
            uiState = MyBookmarksUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "담아 둔 글 없음")
@Composable
private fun MyBookmarksContentEmptyPreview() {
    val emptyBookmarks = CursorPageUiModel<MyBookmarkUiModel>(
        items = emptyList(),
        nextCursor = null
    )

    NeupTheme {
        MyBookmarksContent(
            uiState = MyBookmarksUiState(loadState = LoadState.Loaded(emptyBookmarks)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun MyBookmarksContentLoadingPreview() {
    NeupTheme {
        MyBookmarksContent(
            uiState = MyBookmarksUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun MyBookmarksContentLoadFailedPreview() {
    NeupTheme {
        MyBookmarksContent(
            uiState = MyBookmarksUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}