package com.neup.presentation.ui.mypage.mythanks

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
import com.neup.presentation.ui.component.NeupPagingGridType
import com.neup.presentation.ui.feed.component.PostSummaryCard
import com.neup.presentation.ui.feed.component.PostSummaryCardSkeleton
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiAction
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiEvent
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_page_load_failed
import com.neup.resources.my_page_thanks_empty
import com.neup.resources.my_page_thanks_title
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MyThanksScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyThanksViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyThanksUiEvent.NavigateBack -> onNavigateBack()

                is MyThanksUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                MyThanksUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_load_failed))
                }
            }
        }
    }

    MyThanksContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyThanksContent(
    uiState: MyThanksUiState,
    onAction: (MyThanksUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    NeupPagingGrid(
        title = stringResource(Res.string.my_page_thanks_title),
        loadState = uiState.loadState,
        isListLoadFailed = uiState.isListLoadFailed,
        itemKey = { post -> post.id },
        onBackClick = { onAction(MyThanksUiAction.BackClick) },
        onEndReach = { onAction(MyThanksUiAction.EndReach) },
        onLoadMoreClick = { onAction(MyThanksUiAction.LoadMoreClick) },
        modifier = modifier,
        type = NeupPagingGridType.PHOTO_CARD,
        skeletonContent = { PostSummaryCardSkeleton() },
        emptyContent = {
            NeupEmptyPlaceholder(message = stringResource(Res.string.my_page_thanks_empty))
        }
    ) { post ->
        PostSummaryCard(
            post = post,
            onClick = { onAction(MyThanksUiAction.PostClick(post.id)) }
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyThanksContentWebPreview() {
    val posts = CursorPageUiModel(items = DummyData.dummyPosts, nextCursor = "6")
    val loadState = LoadState.Loaded(posts)

    NeupTheme {
        MyThanksContent(
            uiState = MyThanksUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyThanksContentPhonePreview() {
    val posts = CursorPageUiModel(items = DummyData.dummyPosts, nextCursor = "6")
    val loadState = LoadState.Loaded(posts)

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyThanksContent(
            uiState = MyThanksUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "덕분에 빠진 글 없음")
@Composable
private fun MyThanksContentEmptyPreview() {
    val emptyPosts = CursorPageUiModel<PostUiModel>(
        items = emptyList(),
        nextCursor = null
    )

    NeupTheme {
        MyThanksContent(
            uiState = MyThanksUiState(loadState = LoadState.Loaded(emptyPosts)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun MyThanksContentLoadingPreview() {
    NeupTheme {
        MyThanksContent(
            uiState = MyThanksUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun MyThanksContentLoadFailedPreview() {
    NeupTheme {
        MyThanksContent(
            uiState = MyThanksUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}