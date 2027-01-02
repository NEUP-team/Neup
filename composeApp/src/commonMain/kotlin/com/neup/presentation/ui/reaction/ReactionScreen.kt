package com.neup.presentation.ui.reaction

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
import com.neup.presentation.ui.reaction.component.ReactionItem
import com.neup.presentation.ui.reaction.component.ReactionSkeleton
import com.neup.presentation.ui.reaction.model.ReactionUiAction
import com.neup.presentation.ui.reaction.model.ReactionUiEvent
import com.neup.presentation.ui.reaction.model.ReactionUiModel
import com.neup.presentation.ui.reaction.model.ReactionUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.menu_reaction
import com.neup.resources.reaction_empty
import com.neup.resources.reaction_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReactionScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToMyReports: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReactionViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is ReactionUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                ReactionUiEvent.NavigateToMyReports -> onNavigateToMyReports()

                ReactionUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.reaction_load_failed))
                }
            }
        }
    }

    ReactionContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ReactionContent(
    uiState: ReactionUiState,
    onAction: (ReactionUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    NeupPagingList(
        title = stringResource(Res.string.menu_reaction),
        loadState = uiState.loadState,
        isListLoadFailed = uiState.isListLoadFailed,
        emptyMessage = stringResource(Res.string.reaction_empty),
        itemKey = { reaction -> reaction.id },
        onEndReach = { onAction(ReactionUiAction.EndReach) },
        onLoadMoreClick = { onAction(ReactionUiAction.LoadMoreClick) },
        modifier = modifier,
        skeletonContent = { ReactionSkeleton() }
    ) { reaction ->
        ReactionItem(
            reaction = reaction,
            onClick = { onAction(ReactionUiAction.ReactionClick(reaction.id)) }
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun ReactionContentWebPreview() {
    NeupTheme {
        ReactionContent(
            uiState = ReactionUiState(loadState = LoadState.Loaded(DummyData.dummyReactions)),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun ReactionContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        ReactionContent(
            uiState = ReactionUiState(loadState = LoadState.Loaded(DummyData.dummyReactions)),
            onAction = {}
        )
    }
}

@Preview(name = "새 소식 없음")
@Composable
private fun ReactionContentEmptyPreview() {
    val emptyReactions = CursorPageUiModel<ReactionUiModel>(items = emptyList(), nextCursor = null)

    NeupTheme {
        ReactionContent(
            uiState = ReactionUiState(loadState = LoadState.Loaded(emptyReactions)),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun ReactionContentLoadingPreview() {
    NeupTheme {
        ReactionContent(
            uiState = ReactionUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun ReactionContentLoadFailedPreview() {
    NeupTheme {
        ReactionContent(
            uiState = ReactionUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}