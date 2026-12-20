package com.neup.presentation.ui.mypage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.mypage.component.MyPageSkeleton
import com.neup.presentation.ui.mypage.component.MyPageStatCard
import com.neup.presentation.ui.mypage.component.MyPostCard
import com.neup.presentation.ui.mypage.model.MyPageUiAction
import com.neup.presentation.ui.mypage.model.MyPageUiEvent
import com.neup.presentation.ui.mypage.model.MyPageUiState
import com.neup.presentation.ui.mypage.model.MyPostUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.menu_my_page
import com.neup.resources.my_page_load_failed
import com.neup.resources.my_page_post_count
import com.neup.resources.my_page_post_count_label
import com.neup.resources.my_page_posts_empty_phone
import com.neup.resources.my_page_posts_empty_web
import com.neup.resources.my_page_posts_title
import com.neup.resources.my_page_thanks_count
import com.neup.resources.my_page_thanks_count_label
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object MyPageScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
    val webSectionSpacing = 32.dp
    val phoneSectionSpacing = 24.dp
    val webColumnSpacing = 32.dp
    val statSpacing = 12.dp
    val webItemSpacing = 12.dp
    val phoneItemSpacing = 10.dp
}

@Composable
fun MyPageScreen(
    onNavigateToPostDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyPageViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is MyPageUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                MyPageUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.my_page_load_failed))
                }
            }
        }
    }

    MyPageContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyPageContent(
    uiState: MyPageUiState,
    onAction: (MyPageUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val horizontalPadding = if (isPhone) {
        MyPageScreenDimens.phoneHorizontalPadding
    } else {
        MyPageScreenDimens.webHorizontalPadding
    }
    val topPadding = if (isPhone) {
        MyPageScreenDimens.phoneTopPadding
    } else {
        MyPageScreenDimens.webTopPadding
    }
    val sectionSpacing = if (isPhone) {
        MyPageScreenDimens.phoneSectionSpacing
    } else {
        MyPageScreenDimens.webSectionSpacing
    }
    val sectionPadding = PaddingValues(
        start = horizontalPadding,
        top = sectionSpacing,
        end = horizontalPadding
    )

    Column(modifier = modifier.fillMaxSize()) {
        NeupPageHeader(
            title = stringResource(Res.string.menu_my_page),
            modifier = Modifier.padding(
                start = horizontalPadding,
                top = topPadding,
                end = horizontalPadding
            )
        )

        when (val loadState = uiState.loadState) {
            LoadState.Loading -> MyPageSkeleton(modifier = Modifier.padding(sectionPadding))

            is LoadState.Loaded -> {
                MyPageStatsSection(
                    postCount = loadState.value.size,
                    thanksCount = uiState.thanksCount,
                    modifier = Modifier.padding(sectionPadding)
                )

                MyPagePostsSection(
                    posts = loadState.value,
                    onPostClick = { postId -> onAction(MyPageUiAction.PostClick(postId)) },
                    modifier = Modifier
                        .weight(1f)
                        .padding(sectionPadding)
                )
            }

            LoadState.NotFound, LoadState.Failed -> {
                NeupLoadFailedPlaceholder(
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }
        }
    }
}

@Composable
private fun MyPageStatsSection(
    postCount: Int,
    thanksCount: Int,
    modifier: Modifier = Modifier
) {
    val postCountText = formatCount(postCount)
    val thanksCountText = formatCount(thanksCount)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(MyPageScreenDimens.statSpacing)
    ) {
        MyPageStatCard(
            label = stringResource(Res.string.my_page_post_count_label),
            value = stringResource(Res.string.my_page_post_count, postCountText),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        MyPageStatCard(
            label = stringResource(Res.string.my_page_thanks_count_label),
            value = stringResource(Res.string.my_page_thanks_count, thanksCountText),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

@Composable
private fun MyPagePostsSection(
    posts: List<MyPostUiModel>,
    onPostClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val titleStyle = if (isPhone) {
        NeupTheme.typography.captionLgExtraBold
    } else {
        NeupTheme.typography.bodySmExtraBold
    }
    val emptyStyle = if (isPhone) {
        NeupTheme.typography.bodySmRegular
    } else {
        NeupTheme.typography.bodyMdRegular
    }
    val emptyMessageRes = if (isPhone) {
        Res.string.my_page_posts_empty_phone
    } else {
        Res.string.my_page_posts_empty_web
    }
    val itemSpacing = if (isPhone) {
        MyPageScreenDimens.phoneItemSpacing
    } else {
        MyPageScreenDimens.webItemSpacing
    }
    val bottomPadding = if (isPhone) {
        MyPageScreenDimens.phoneBottomPadding
    } else {
        MyPageScreenDimens.webBottomPadding
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MyPageScreenDimens.webColumnSpacing)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(itemSpacing)
        ) {
            Text(
                text = stringResource(Res.string.my_page_posts_title),
                color = NeupTheme.colors.textMuted,
                style = titleStyle
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(itemSpacing)
            ) {
                if (posts.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(emptyMessageRes),
                            color = NeupTheme.colors.textMuted,
                            style = emptyStyle
                        )
                    }
                } else {
                    items(items = posts, key = { post -> post.id }) { post ->
                        MyPostCard(
                            post = post,
                            onClick = { onPostClick(post.id) }
                        )
                    }
                }
            }
        }

        if (!isPhone) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyPageContentWebPreview() {
    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(loadState = LoadState.Loaded(DummyData.dummyMyPosts)),
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageContentPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageContent(
            uiState = MyPageUiState(loadState = LoadState.Loaded(DummyData.dummyMyPosts)),
            onAction = {}
        )
    }
}

@Preview(name = "소개한 글 없음")
@Composable
private fun MyPageContentEmptyPreview() {
    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(loadState = LoadState.Loaded(emptyList())),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun MyPageContentLoadingPreview() {
    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun MyPageContentLoadFailedPreview() {
    NeupTheme {
        MyPageContent(
            uiState = MyPageUiState(loadState = LoadState.Failed),
            onAction = {}
        )
    }
}