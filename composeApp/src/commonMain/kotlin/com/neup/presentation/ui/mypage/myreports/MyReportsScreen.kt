package com.neup.presentation.ui.mypage.myreports

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupPagingList
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.myreports.component.MyReportItem
import com.neup.presentation.ui.mypage.myreports.component.MyReportsSkeleton
import com.neup.presentation.ui.mypage.myreports.model.MyReportUiModel
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiAction
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiEvent
import com.neup.presentation.ui.mypage.myreports.model.MyReportsUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_reports_empty
import com.neup.resources.my_reports_load_failed
import com.neup.resources.my_reports_title
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MyReportsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToCommentPostDetail: (Long, Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyReportsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyReportsUiEvent.NavigateBack -> onNavigateBack()

                is MyReportsUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                is MyReportsUiEvent.NavigateToCommentPostDetail -> {
                    onNavigateToCommentPostDetail(event.postId, event.commentId)
                }

                MyReportsUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_reports_load_failed))
                }
            }
        }
    }

    MyReportsContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyReportsContent(
    uiState: MyReportsUiState,
    onAction: (MyReportsUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    NeupPagingList(
        title = stringResource(Res.string.my_reports_title),
        loadState = uiState.loadState,
        isListLoadFailed = uiState.isListLoadFailed,
        emptyMessage = stringResource(Res.string.my_reports_empty),
        itemKey = { report -> report.id },
        onEndReach = { onAction(MyReportsUiAction.EndReach) },
        onLoadMoreClick = { onAction(MyReportsUiAction.LoadMoreClick) },
        modifier = modifier,
        hasTopDivider = true,
        onBackClick = { onAction(MyReportsUiAction.BackClick) },
        skeletonContent = { MyReportsSkeleton() }
    ) { report ->
        MyReportItem(
            report = report,
            onClick = { onAction(MyReportsUiAction.ReportClick(report)) }
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyReportsContentWebPreview() {
    NeupTheme {
        MyReportsContent(
            uiState = MyReportsUiState(loadState = LoadState.Loaded(DummyData.dummyMyReports)),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyReportsContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyReportsContent(
            uiState = MyReportsUiState(loadState = LoadState.Loaded(DummyData.dummyMyReports)),
            onAction = {}
        )
    }
}

@Preview(name = "신고한 것 없음")
@Composable
private fun MyReportsContentEmptyPreview() {
    val emptyReports = CursorPageUiModel<MyReportUiModel>(items = emptyList(), nextCursor = null)

    NeupTheme {
        MyReportsContent(
            uiState = MyReportsUiState(loadState = LoadState.Loaded(emptyReports)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun MyReportsContentLoadingPreview() {
    NeupTheme {
        MyReportsContent(
            uiState = MyReportsUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun MyReportsContentLoadFailedPreview() {
    NeupTheme {
        MyReportsContent(
            uiState = MyReportsUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}