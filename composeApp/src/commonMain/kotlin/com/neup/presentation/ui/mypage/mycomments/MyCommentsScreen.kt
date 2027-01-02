package com.neup.presentation.ui.mypage.mycomments

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupPagingList
import com.neup.presentation.ui.component.dialog.NeupConfirmDialog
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
import com.neup.resources.my_page_comment_not_deletable
import com.neup.resources.my_page_comments_empty
import com.neup.resources.my_page_comments_load_failed
import com.neup.resources.my_page_comments_title
import com.neup.resources.post_detail_comment_delete_confirm
import com.neup.resources.post_detail_comment_delete_dismiss
import com.neup.resources.post_detail_comment_delete_failed
import com.neup.resources.post_detail_comment_delete_message
import com.neup.resources.post_detail_comment_delete_title
import com.neup.resources.post_detail_comment_not_found
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MyCommentsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToCommentPostDetail: (Long, Long) -> Unit,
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

                is MyCommentsUiEvent.NavigateToCommentPostDetail -> {
                    onNavigateToCommentPostDetail(event.postId, event.commentId)
                }

                MyCommentsUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_comments_load_failed))
                }

                MyCommentsUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }

                MyCommentsUiEvent.ShowCommentNotFoundSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_comment_not_found))
                }

                MyCommentsUiEvent.ShowCommentNotDeletableSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_comment_not_deletable))
                }

                MyCommentsUiEvent.ShowCommentDeleteFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_comment_delete_failed))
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
    NeupPagingList(
        title = stringResource(Res.string.my_page_comments_title),
        loadState = uiState.loadState,
        isListLoadFailed = uiState.isListLoadFailed,
        emptyMessage = stringResource(Res.string.my_page_comments_empty),
        itemKey = { comment -> comment.id },
        onEndReach = { onAction(MyCommentsUiAction.EndReach) },
        onLoadMoreClick = { onAction(MyCommentsUiAction.LoadMoreClick) },
        modifier = modifier,
        hasTopDivider = true,
        onBackClick = { onAction(MyCommentsUiAction.BackClick) },
        skeletonContent = { MyCommentsSkeleton() }
    ) { comment ->
        MyCommentItem(
            comment = comment,
            onClick = { onAction(MyCommentsUiAction.CommentClick(comment)) },
            onDeleteClick = { onAction(MyCommentsUiAction.CommentDeleteClick(comment)) }
        )
    }

    if (uiState.isCommentDeleteDialogVisible) {
        NeupConfirmDialog(
            title = stringResource(Res.string.post_detail_comment_delete_title),
            message = stringResource(Res.string.post_detail_comment_delete_message),
            dismissText = stringResource(Res.string.post_detail_comment_delete_dismiss),
            confirmText = stringResource(Res.string.post_detail_comment_delete_confirm),
            onDismiss = { onAction(MyCommentsUiAction.CommentDeleteDismiss) },
            onConfirm = { onAction(MyCommentsUiAction.CommentDeleteConfirm) }
        )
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