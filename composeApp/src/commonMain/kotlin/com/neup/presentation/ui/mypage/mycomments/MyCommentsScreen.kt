package com.neup.presentation.ui.mypage.mycomments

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupListFooter
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.mycomments.component.MyCommentItem
import com.neup.presentation.ui.mypage.mycomments.component.MyCommentsSkeleton
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentUiModel
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiAction
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiEvent
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_page_comments_empty
import com.neup.resources.my_page_comments_load_failed
import com.neup.resources.my_page_comments_title
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object MyCommentsScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 24.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 16.dp
    val phoneBottomPadding = 24.dp
    val webHeaderBottomPadding = 20.dp
    val phoneHeaderBottomPadding = 12.dp
    val footerTopPadding = 12.dp
}

@Composable
fun MyCommentsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyCommentsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyCommentsUiEvent.NavigateBack -> onNavigateBack()

                is MyCommentsUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                MyCommentsUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_comments_load_failed))
                }
            }
        }
    }

    MyCommentsContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyCommentsContent(
    uiState: MyCommentsUiState,
    onAction: (MyCommentsUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val headerPadding = if (isPhone) {
        PaddingValues(
            start = MyCommentsScreenDimens.phoneHorizontalPadding,
            top = MyCommentsScreenDimens.phoneTopPadding,
            end = MyCommentsScreenDimens.phoneHorizontalPadding,
            bottom = MyCommentsScreenDimens.phoneHeaderBottomPadding
        )
    } else {
        PaddingValues(
            start = MyCommentsScreenDimens.webHorizontalPadding,
            top = MyCommentsScreenDimens.webTopPadding,
            end = MyCommentsScreenDimens.webHorizontalPadding,
            bottom = MyCommentsScreenDimens.webHeaderBottomPadding
        )
    }
    val bottomPadding = if (isPhone) {
        MyCommentsScreenDimens.phoneBottomPadding
    } else {
        MyCommentsScreenDimens.webBottomPadding
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (!isPhone) {
            NeupPageHeader(
                title = stringResource(Res.string.my_page_comments_title),
                modifier = Modifier.padding(headerPadding),
                onBackClick = { onAction(MyCommentsUiAction.BackClick) }
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = bottomPadding),
            userScrollEnabled = uiState.loadState !is LoadState.Loading
        ) {
            if (isPhone) {
                item {
                    NeupPageHeader(
                        title = stringResource(Res.string.my_page_comments_title),
                        modifier = Modifier.padding(headerPadding),
                        onBackClick = { onAction(MyCommentsUiAction.BackClick) }
                    )
                }
            }

            when (val loadState = uiState.loadState) {
                LoadState.Loading -> item { MyCommentsSkeleton() }

                is LoadState.Loaded -> {
                    myCommentItems(
                        comments = loadState.value,
                        isListLoadFailed = uiState.isListLoadFailed,
                        onCommentClick = { postId ->
                            onAction(MyCommentsUiAction.CommentClick(postId))
                        },
                        onEndReach = { onAction(MyCommentsUiAction.EndReach) },
                        onLoadMoreClick = { onAction(MyCommentsUiAction.LoadMoreClick) }
                    )
                }

                LoadState.NotFound, LoadState.Failed -> item { NeupLoadFailedPlaceholder() }
            }
        }
    }
}

private fun LazyListScope.myCommentItems(
    comments: CursorPageUiModel<MyCommentUiModel>,
    isListLoadFailed: Boolean,
    onCommentClick: (Long) -> Unit,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit
) {
    if (comments.items.isEmpty() && !comments.hasNext) {
        item {
            val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
            val horizontalPadding = if (isPhone) {
                MyCommentsScreenDimens.phoneHorizontalPadding
            } else {
                MyCommentsScreenDimens.webHorizontalPadding
            }
            val emptyStyle = if (isPhone) {
                NeupTheme.typography.bodySmRegular
            } else {
                NeupTheme.typography.bodyMdRegular
            }

            Text(
                text = stringResource(Res.string.my_page_comments_empty),
                modifier = Modifier.padding(horizontal = horizontalPadding),
                color = NeupTheme.colors.textMuted,
                style = emptyStyle
            )
        }
    } else {
        item { HorizontalDivider(color = NeupTheme.colors.borderDefault) }

        items(items = comments.items, key = { comment -> comment.id }) { comment ->
            MyCommentItem(
                comment = comment,
                onClick = { onCommentClick(comment.postId) }
            )

            HorizontalDivider(color = NeupTheme.colors.borderDefault)
        }
    }

    if (comments.hasNext) {
        item {
            LaunchedEffect(comments.nextCursor) { onEndReach() }

            NeupListFooter(
                isLoading = !isListLoadFailed,
                onLoadMoreClick = onLoadMoreClick,
                modifier = Modifier.padding(top = MyCommentsScreenDimens.footerTopPadding)
            )
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyCommentsContentWebPreview() {
    NeupTheme {
        MyCommentsContent(
            uiState = MyCommentsUiState(loadState = LoadState.Loaded(DummyData.dummyMyComments)),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyCommentsContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyCommentsContent(
            uiState = MyCommentsUiState(loadState = LoadState.Loaded(DummyData.dummyMyComments)),
            onAction = {}
        )
    }
}

@Preview(name = "댓글 없음")
@Composable
private fun MyCommentsContentEmptyPreview() {
    val emptyComments = CursorPageUiModel<MyCommentUiModel>(items = emptyList(), nextCursor = null)

    NeupTheme {
        MyCommentsContent(
            uiState = MyCommentsUiState(loadState = LoadState.Loaded(emptyComments)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun MyCommentsContentLoadingPreview() {
    NeupTheme {
        MyCommentsContent(
            uiState = MyCommentsUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun MyCommentsContentLoadFailedPreview() {
    NeupTheme {
        MyCommentsContent(
            uiState = MyCommentsUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}