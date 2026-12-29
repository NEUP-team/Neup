package com.neup.presentation.ui.mypage.myposts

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
import com.neup.presentation.ui.mypage.component.MyPageCardSkeleton
import com.neup.presentation.ui.mypage.component.MyPostCard
import com.neup.presentation.ui.mypage.model.MyPostUiModel
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiAction
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiEvent
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_page_load_failed
import com.neup.resources.my_page_posts_empty_phone
import com.neup.resources.my_page_posts_empty_web
import com.neup.resources.my_page_posts_title
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MyPostsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyPostsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyPostsUiEvent.NavigateBack -> onNavigateBack()

                is MyPostsUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                MyPostsUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_load_failed))
                }
            }
        }
    }

    MyPostsContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyPostsContent(
    uiState: MyPostsUiState,
    onAction: (MyPostsUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val emptyRes = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        Res.string.my_page_posts_empty_phone
    } else {
        Res.string.my_page_posts_empty_web
    }

    NeupPagingGrid(
        title = stringResource(Res.string.my_page_posts_title),
        loadState = uiState.loadState,
        isListLoadFailed = uiState.isListLoadFailed,
        itemKey = { post -> post.id },
        onBackClick = { onAction(MyPostsUiAction.BackClick) },
        onEndReach = { onAction(MyPostsUiAction.EndReach) },
        onLoadMoreClick = { onAction(MyPostsUiAction.LoadMoreClick) },
        modifier = modifier,
        skeletonContent = { MyPageCardSkeleton(modifier = Modifier.neupShimmer()) },
        emptyContent = { NeupEmptyPlaceholder(message = stringResource(emptyRes)) }
    ) { post ->
        MyPostCard(
            post = post,
            onClick = { onAction(MyPostsUiAction.PostClick(post.id)) }
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyPostsContentWebPreview() {
    val loadState = LoadState.Loaded(DummyData.dummyMyPage.posts)

    NeupTheme {
        MyPostsContent(
            uiState = MyPostsUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPostsContentPhonePreview() {
    val loadState = LoadState.Loaded(DummyData.dummyMyPage.posts)

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPostsContent(
            uiState = MyPostsUiState(loadState = loadState),
            onAction = {}
        )
    }
}

@Preview(name = "소개한 글 없음")
@Composable
private fun MyPostsContentEmptyPreview() {
    val emptyPosts = CursorPageUiModel<MyPostUiModel>(items = emptyList(), nextCursor = null)

    NeupTheme {
        MyPostsContent(
            uiState = MyPostsUiState(loadState = LoadState.Loaded(emptyPosts)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun MyPostsContentLoadingPreview() {
    NeupTheme {
        MyPostsContent(
            uiState = MyPostsUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun MyPostsContentLoadFailedPreview() {
    NeupTheme {
        MyPostsContent(
            uiState = MyPostsUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}