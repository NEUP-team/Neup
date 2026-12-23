package com.neup.presentation.ui.reaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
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

private object ReactionScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webListTopPadding = 0.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
    val webSectionSpacing = 32.dp
    val phoneSectionSpacing = 24.dp
    val webColumnSpacing = 32.dp
    val webItemSpacing = 12.dp
    val phoneItemSpacing = 10.dp
}

@Composable
fun ReactionScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReactionViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is ReactionUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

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
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val horizontalPadding = if (isPhone) {
        ReactionScreenDimens.phoneHorizontalPadding
    } else {
        ReactionScreenDimens.webHorizontalPadding
    }
    val topPadding = if (isPhone) {
        ReactionScreenDimens.phoneTopPadding
    } else {
        ReactionScreenDimens.webTopPadding
    }
    val bottomPadding = if (isPhone) {
        ReactionScreenDimens.phoneBottomPadding
    } else {
        ReactionScreenDimens.webBottomPadding
    }
    val itemSpacing = if (isPhone) {
        ReactionScreenDimens.phoneItemSpacing
    } else {
        ReactionScreenDimens.webItemSpacing
    }
    val listTopPadding = if (isPhone) topPadding else ReactionScreenDimens.webListTopPadding
    val isListHalfWidth = !isPhone && uiState.loadState is LoadState.Loaded

    Column(modifier = modifier.fillMaxSize()) {
        if (!isPhone) {
            NeupPageHeader(
                title = stringResource(Res.string.menu_reaction),
                modifier = Modifier.padding(
                    start = horizontalPadding,
                    top = topPadding,
                    end = horizontalPadding,
                    bottom = ReactionScreenDimens.webSectionSpacing
                )
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(ReactionScreenDimens.webColumnSpacing)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = listTopPadding, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(itemSpacing),
                userScrollEnabled = uiState.loadState !is LoadState.Loading
            ) {
                if (isPhone) {
                    item {
                        val headerBottomPadding = ReactionScreenDimens.phoneSectionSpacing -
                            ReactionScreenDimens.phoneItemSpacing

                        NeupPageHeader(
                            title = stringResource(Res.string.menu_reaction),
                            modifier = Modifier.padding(bottom = headerBottomPadding)
                        )
                    }
                }

                when (val loadState = uiState.loadState) {
                    LoadState.Loading -> item { ReactionSkeleton() }

                    is LoadState.Loaded -> {
                        reactionItems(
                            reactions = loadState.value,
                            isListLoadFailed = uiState.isListLoadFailed,
                            onReactionClick = { reaction ->
                                onAction(
                                    ReactionUiAction.ReactionClick(reaction.id, reaction.postId)
                                )
                            },
                            onEndReach = { onAction(ReactionUiAction.EndReach) },
                            onLoadMoreClick = { onAction(ReactionUiAction.LoadMoreClick) }
                        )
                    }

                    LoadState.NotFound, LoadState.Failed -> item { NeupLoadFailedPlaceholder() }
                }
            }

            if (isListHalfWidth) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

private fun LazyListScope.reactionItems(
    reactions: CursorPageUiModel<ReactionUiModel>,
    isListLoadFailed: Boolean,
    onReactionClick: (ReactionUiModel) -> Unit,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit
) {
    if (reactions.items.isEmpty() && !reactions.hasNext) {
        item {
            val emptyStyle = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
                NeupTheme.typography.bodySmRegular
            } else {
                NeupTheme.typography.bodyMdRegular
            }

            Text(
                text = stringResource(Res.string.reaction_empty),
                color = NeupTheme.colors.textMuted,
                style = emptyStyle
            )
        }
    } else {
        items(items = reactions.items, key = { reaction -> reaction.id }) { reaction ->
            ReactionItem(
                reaction = reaction,
                onClick = { onReactionClick(reaction) }
            )
        }
    }

    if (reactions.hasNext) {
        item {
            LaunchedEffect(reactions.nextCursor) { onEndReach() }

            NeupListFooter(
                isLoading = !isListLoadFailed,
                onLoadMoreClick = onLoadMoreClick
            )
        }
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