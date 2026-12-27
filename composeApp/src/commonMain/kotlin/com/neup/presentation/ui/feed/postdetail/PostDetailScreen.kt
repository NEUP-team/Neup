package com.neup.presentation.ui.feed.postdetail

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.model.LoginState
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupBadge
import com.neup.presentation.ui.component.NeupBadgeColor
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupIconButton
import com.neup.presentation.ui.component.NeupListFooter
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.dialog.NeupConfirmDialog
import com.neup.presentation.ui.feed.component.PostHookTag
import com.neup.presentation.ui.feed.component.textColor
import com.neup.presentation.ui.feed.postdetail.component.PostCommentForm
import com.neup.presentation.ui.feed.postdetail.component.PostCommentItem
import com.neup.presentation.ui.feed.postdetail.component.PostDetailSkeleton
import com.neup.presentation.ui.feed.postdetail.component.PostEmptyText
import com.neup.presentation.ui.feed.postdetail.component.PostGuideRow
import com.neup.presentation.ui.feed.postdetail.component.PostReportDialog
import com.neup.presentation.ui.feed.postdetail.component.PostSectionTitle
import com.neup.presentation.ui.feed.postdetail.component.PostThanksSentBox
import com.neup.presentation.ui.feed.postdetail.component.RelatedPostCard
import com.neup.presentation.ui.feed.postdetail.model.PostCommentUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailData
import com.neup.presentation.ui.feed.postdetail.model.PostDetailDialog
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiAction
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiEvent
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.feed.postdetail.model.PostGuideUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.model.postTitleRes
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.ic_arrow_back
import com.neup.resources.not_found_feed_button
import com.neup.resources.post_detail_action_failed
import com.neup.resources.post_detail_author
import com.neup.resources.post_detail_back
import com.neup.resources.post_detail_bookmark_button
import com.neup.resources.post_detail_bookmark_failed
import com.neup.resources.post_detail_bookmarked
import com.neup.resources.post_detail_comment_delete_confirm
import com.neup.resources.post_detail_comment_delete_dismiss
import com.neup.resources.post_detail_comment_delete_failed
import com.neup.resources.post_detail_comment_delete_message
import com.neup.resources.post_detail_comment_delete_title
import com.neup.resources.post_detail_comment_not_found
import com.neup.resources.post_detail_comment_report_title
import com.neup.resources.post_detail_comments_empty
import com.neup.resources.post_detail_comments_empty_hidden
import com.neup.resources.post_detail_comments_title
import com.neup.resources.post_detail_delete_button
import com.neup.resources.post_detail_delete_confirm
import com.neup.resources.post_detail_delete_dismiss
import com.neup.resources.post_detail_delete_failed
import com.neup.resources.post_detail_delete_message
import com.neup.resources.post_detail_delete_title
import com.neup.resources.post_detail_deleted
import com.neup.resources.post_detail_edit_button
import com.neup.resources.post_detail_guides_empty
import com.neup.resources.post_detail_guides_title
import com.neup.resources.post_detail_hidden_notice
import com.neup.resources.post_detail_load_failed
import com.neup.resources.post_detail_next_step_empty
import com.neup.resources.post_detail_next_step_title
import com.neup.resources.post_detail_not_found_subtitle
import com.neup.resources.post_detail_not_found_title
import com.neup.resources.post_detail_reason_title
import com.neup.resources.post_detail_related_posts_more
import com.neup.resources.post_detail_related_posts_title
import com.neup.resources.post_detail_report_button
import com.neup.resources.post_detail_report_done
import com.neup.resources.post_detail_report_failed
import com.neup.resources.post_detail_report_title
import com.neup.resources.post_detail_reported
import com.neup.resources.post_detail_thanks_button
import com.neup.resources.post_detail_thanks_count
import com.neup.resources.post_hidden_badge
import com.neup.resources.post_write_submit_failed
import com.neup.resources.too_many_requests
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private object PostDetailScreenDimens {
    val webContentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 64.dp)
    val phoneContentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp)
    val webSectionSpacing = 32.dp
    val phoneSectionSpacing = 24.dp
    val webBodySpacing = 40.dp
    val headerSpacing = 8.dp
    val authorRowSpacing = 8.dp
    val hookRowTopPadding = 16.dp
    val hookSpacing = 6.dp
    val guideSpacing = 12.dp
    val relatedPostMinWidth = 220.dp
    val relatedPostSpacing = 12.dp
    val commentSpacing = 20.dp
    val asideWidth = 300.dp
    val asideRadius = 16.dp
    val asideBorderWidth = 1.dp
    val asidePadding = 20.dp
    val asideSpacing = 16.dp
    val notFoundSpacing = 24.dp
}

@Composable
fun PostDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    onLoginGuideRequest: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PostDetailViewModel = LocalUriHandler.current.let { uriHandler ->
        koinViewModel(parameters = { parametersOf(uriHandler) })
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbar = LocalNeupSnackbar.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                PostDetailUiEvent.NavigateBack -> onNavigateBack()

                is PostDetailUiEvent.NavigateToPostEdit -> onNavigateToPostEdit(event.postId)

                is PostDetailUiEvent.NavigateToPostDetail -> onNavigateToPostDetail(event.postId)

                is PostDetailUiEvent.NavigateToRelatedPosts -> {
                    onNavigateToRelatedPosts(event.postId)
                }

                PostDetailUiEvent.NavigateToFeed -> onNavigateToFeed()

                PostDetailUiEvent.ShowLoginGuide -> onLoginGuideRequest()

                PostDetailUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_load_failed))
                }

                PostDetailUiEvent.ShowTooManyRequestsSnackbar -> {
                    snackbar.show(getString(Res.string.too_many_requests))
                }

                PostDetailUiEvent.ShowReportedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_reported))
                }

                PostDetailUiEvent.ShowReportFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_report_failed))
                }

                PostDetailUiEvent.ShowCommentNotFoundSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_comment_not_found))
                }

                PostDetailUiEvent.ShowActionFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_action_failed))
                }

                PostDetailUiEvent.ShowBookmarkFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_bookmark_failed))
                }

                PostDetailUiEvent.ShowCommentSubmitFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_write_submit_failed))
                }

                PostDetailUiEvent.ShowCommentDeleteFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_comment_delete_failed))
                }

                PostDetailUiEvent.ShowPostDeletedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_deleted))
                }

                PostDetailUiEvent.ShowPostDeleteFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_delete_failed))
                }
            }
        }
    }

    PostDetailContent(
        uiState = uiState,
        commentFieldState = viewModel.commentFieldState,
        reportDetailFieldState = viewModel.reportDetailFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun PostDetailContent(
    uiState: PostDetailUiState,
    commentFieldState: TextFieldState,
    reportDetailFieldState: TextFieldState,
    onAction: (PostDetailUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val contentPadding = if (isPhone) {
        PostDetailScreenDimens.phoneContentPadding
    } else {
        PostDetailScreenDimens.webContentPadding
    }
    val sectionSpacing = postDetailSectionSpacing(isPhone)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        NeupIconButton(
            icon = Res.drawable.ic_arrow_back,
            contentDescription = stringResource(Res.string.post_detail_back),
            onClick = { onAction(PostDetailUiAction.BackClick) }
        )

        when (val loadState = uiState.loadState) {
            LoadState.Loading -> PostDetailSkeleton()

            is LoadState.Loaded -> {
                PostDetailBody(
                    data = loadState.value,
                    isPostReported = uiState.isPostReported,
                    reportedCommentIds = uiState.reportedCommentIds,
                    expandedGuideOrders = uiState.expandedGuideOrders,
                    isGuideEmbedVisible = uiState.dialog == null,
                    commentFieldState = commentFieldState,
                    isThanksRequestEnabled = uiState.isThanksRequestEnabled,
                    isBookmarkRequestEnabled = uiState.isBookmarkRequestEnabled,
                    isPostDeleteRequestEnabled = uiState.isPostDeleteRequestEnabled,
                    isCommentInputEnabled = uiState.loginState != LoginState.LoggedOut,
                    isCommentSubmitEnabled = uiState.isCommentSubmitEnabled,
                    isCommentListLoading = uiState.isCommentListLoading,
                    onPostReportClick = { onAction(PostDetailUiAction.PostReportClick) },
                    onGuideToggle = { guideOrder ->
                        onAction(PostDetailUiAction.GuideToggle(guideOrder))
                    },
                    onGuideLinkClick = { guideOrder, url ->
                        onAction(PostDetailUiAction.GuideLinkClick(guideOrder, url))
                    },
                    onThanksClick = { onAction(PostDetailUiAction.ThanksClick) },
                    onThanksCancelClick = { onAction(PostDetailUiAction.ThanksCancelClick) },
                    onBookmarkClick = { onAction(PostDetailUiAction.BookmarkClick) },
                    onBookmarkCancelClick = { onAction(PostDetailUiAction.BookmarkCancelClick) },
                    onEditClick = { onAction(PostDetailUiAction.EditClick) },
                    onPostDeleteClick = { onAction(PostDetailUiAction.PostDeleteClick) },
                    onRelatedPostClick = { postId ->
                        onAction(PostDetailUiAction.RelatedPostClick(postId))
                    },
                    onRelatedPostsViewAllClick = {
                        onAction(PostDetailUiAction.RelatedPostsViewAllClick)
                    },
                    onDisabledCommentInputClick = {
                        onAction(PostDetailUiAction.DisabledCommentInputClick)
                    },
                    onCommentSubmitClick = { onAction(PostDetailUiAction.CommentSubmitClick) },
                    onCommentDeleteClick = { commentId ->
                        onAction(PostDetailUiAction.CommentDeleteClick(commentId))
                    },
                    onCommentReportClick = { commentId ->
                        onAction(PostDetailUiAction.CommentReportClick(commentId))
                    },
                    onCommentsLoadMoreClick = { onAction(PostDetailUiAction.CommentsLoadMoreClick) }
                )
            }

            LoadState.NotFound -> {
                PostNotFoundSection(onFeedClick = { onAction(PostDetailUiAction.FeedClick) })
            }

            LoadState.Failed -> NeupLoadFailedPlaceholder()
        }
    }

    when (uiState.dialog) {
        PostDetailDialog.POST_REPORT -> {
            PostReportDialog(
                title = stringResource(Res.string.post_detail_report_title),
                selectedReason = uiState.selectedReportReason,
                detailFieldState = reportDetailFieldState,
                isConfirmEnabled = uiState.isReportSubmitEnabled,
                onReasonSelect = { reason ->
                    onAction(PostDetailUiAction.ReportReasonSelect(reason))
                },
                onDismiss = { onAction(PostDetailUiAction.PostReportDismiss) },
                onConfirm = { onAction(PostDetailUiAction.PostReportConfirm) }
            )
        }

        PostDetailDialog.POST_DELETE -> {
            NeupConfirmDialog(
                title = stringResource(Res.string.post_detail_delete_title),
                message = stringResource(Res.string.post_detail_delete_message),
                dismissText = stringResource(Res.string.post_detail_delete_dismiss),
                confirmText = stringResource(Res.string.post_detail_delete_confirm),
                onDismiss = { onAction(PostDetailUiAction.PostDeleteDismiss) },
                onConfirm = { onAction(PostDetailUiAction.PostDeleteConfirm) }
            )
        }

        PostDetailDialog.COMMENT_DELETE -> {
            NeupConfirmDialog(
                title = stringResource(Res.string.post_detail_comment_delete_title),
                message = stringResource(Res.string.post_detail_comment_delete_message),
                dismissText = stringResource(Res.string.post_detail_comment_delete_dismiss),
                confirmText = stringResource(Res.string.post_detail_comment_delete_confirm),
                onDismiss = { onAction(PostDetailUiAction.CommentDeleteDismiss) },
                onConfirm = { onAction(PostDetailUiAction.CommentDeleteConfirm) }
            )
        }

        PostDetailDialog.COMMENT_REPORT -> {
            PostReportDialog(
                title = stringResource(Res.string.post_detail_comment_report_title),
                selectedReason = uiState.selectedReportReason,
                detailFieldState = reportDetailFieldState,
                isConfirmEnabled = uiState.isReportSubmitEnabled,
                onReasonSelect = { reason ->
                    onAction(PostDetailUiAction.ReportReasonSelect(reason))
                },
                onDismiss = { onAction(PostDetailUiAction.CommentReportDismiss) },
                onConfirm = { onAction(PostDetailUiAction.CommentReportConfirm) }
            )
        }

        null -> Unit
    }
}

@Composable
private fun PostDetailBody(
    data: PostDetailData,
    isPostReported: Boolean,
    reportedCommentIds: Set<Long>,
    expandedGuideOrders: Set<Int>,
    isGuideEmbedVisible: Boolean,
    commentFieldState: TextFieldState,
    isThanksRequestEnabled: Boolean,
    isBookmarkRequestEnabled: Boolean,
    isPostDeleteRequestEnabled: Boolean,
    isCommentInputEnabled: Boolean,
    isCommentSubmitEnabled: Boolean,
    isCommentListLoading: Boolean,
    onPostReportClick: () -> Unit,
    onGuideToggle: (Int) -> Unit,
    onGuideLinkClick: (Int, String) -> Unit,
    onThanksClick: () -> Unit,
    onThanksCancelClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onBookmarkCancelClick: () -> Unit,
    onEditClick: () -> Unit,
    onPostDeleteClick: () -> Unit,
    onRelatedPostClick: (Long) -> Unit,
    onRelatedPostsViewAllClick: () -> Unit,
    onDisabledCommentInputClick: () -> Unit,
    onCommentSubmitClick: () -> Unit,
    onCommentDeleteClick: (Long) -> Unit,
    onCommentReportClick: (Long) -> Unit,
    onCommentsLoadMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sectionSpacing = postDetailSectionSpacing(isPhone)
    val post = data.post
    val comments = data.comments

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        PostHeaderSection(
            post = post,
            isReported = isPostReported,
            onReportClick = onPostReportClick
        )

        if (isPhone) {
            PostMainSection(
                post = post,
                expandedGuideOrders = expandedGuideOrders,
                isGuideEmbedVisible = isGuideEmbedVisible,
                onGuideToggle = onGuideToggle,
                onGuideLinkClick = onGuideLinkClick
            )

            PostThanksSection(
                post = post,
                isThanksRequestEnabled = isThanksRequestEnabled,
                isBookmarkRequestEnabled = isBookmarkRequestEnabled,
                isPostDeleteRequestEnabled = isPostDeleteRequestEnabled,
                onThanksClick = onThanksClick,
                onThanksCancelClick = onThanksCancelClick,
                onBookmarkClick = onBookmarkClick,
                onBookmarkCancelClick = onBookmarkCancelClick,
                onEditClick = onEditClick,
                onPostDeleteClick = onPostDeleteClick
            )

            if (data.relatedPosts.items.isNotEmpty()) {
                PostRelatedPostsSection(
                    data = data,
                    onPostClick = onRelatedPostClick,
                    onViewAllClick = onRelatedPostsViewAllClick
                )
            }

            PostCommentsSection(
                post = post,
                comments = comments,
                reportedCommentIds = reportedCommentIds,
                commentFieldState = commentFieldState,
                isInputEnabled = isCommentInputEnabled,
                isSubmitEnabled = isCommentSubmitEnabled,
                isListLoading = isCommentListLoading,
                onDisabledInputClick = onDisabledCommentInputClick,
                onSubmitClick = onCommentSubmitClick,
                onDeleteClick = onCommentDeleteClick,
                onReportClick = onCommentReportClick,
                onLoadMoreClick = onCommentsLoadMoreClick
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.webBodySpacing)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                ) {
                    PostMainSection(
                        post = post,
                        expandedGuideOrders = expandedGuideOrders,
                        isGuideEmbedVisible = isGuideEmbedVisible,
                        onGuideToggle = onGuideToggle,
                        onGuideLinkClick = onGuideLinkClick
                    )

                    if (data.relatedPosts.items.isNotEmpty()) {
                        PostRelatedPostsSection(
                            data = data,
                            onPostClick = onRelatedPostClick,
                            onViewAllClick = onRelatedPostsViewAllClick
                        )
                    }

                    PostCommentsSection(
                        post = post,
                        comments = comments,
                        reportedCommentIds = reportedCommentIds,
                        commentFieldState = commentFieldState,
                        isInputEnabled = isCommentInputEnabled,
                        isSubmitEnabled = isCommentSubmitEnabled,
                        isListLoading = isCommentListLoading,
                        onDisabledInputClick = onDisabledCommentInputClick,
                        onSubmitClick = onCommentSubmitClick,
                        onDeleteClick = onCommentDeleteClick,
                        onReportClick = onCommentReportClick,
                        onLoadMoreClick = onCommentsLoadMoreClick
                    )
                }

                PostThanksSection(
                    post = post,
                    isThanksRequestEnabled = isThanksRequestEnabled,
                    isBookmarkRequestEnabled = isBookmarkRequestEnabled,
                    isPostDeleteRequestEnabled = isPostDeleteRequestEnabled,
                    onThanksClick = onThanksClick,
                    onThanksCancelClick = onThanksCancelClick,
                    onBookmarkClick = onBookmarkClick,
                    onBookmarkCancelClick = onBookmarkCancelClick,
                    onEditClick = onEditClick,
                    onPostDeleteClick = onPostDeleteClick,
                    modifier = Modifier.width(PostDetailScreenDimens.asideWidth)
                )
            }
        }
    }
}

@Composable
private fun PostHeaderSection(
    post: PostDetailUiModel,
    isReported: Boolean,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val titleStyle = if (isPhone) {
        NeupTheme.typography.headingMdExtraBold
    } else {
        NeupTheme.typography.headingLgExtraBold
    }
    val authorStyle = if (isPhone) {
        NeupTheme.typography.bodySmRegular
    } else {
        NeupTheme.typography.bodyMdRegular
    }
    val categoryLabelRes = post.category.labelRes()
    val titleRes = postTitleRes(post.subjectName)
    val reportTextRes = if (isReported) {
        Res.string.post_detail_report_done
    } else {
        Res.string.post_detail_report_button
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.headerSpacing)
    ) {
        categoryLabelRes?.let {
            Text(
                text = stringResource(it),
                color = post.category.textColor(),
                style = NeupTheme.typography.bodySmBold
            )
        }
        Text(
            text = stringResource(titleRes, post.subjectName),
            style = titleStyle
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.authorRowSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.post_detail_author, post.authorNickname),
                modifier = Modifier.weight(weight = 1f, fill = false),
                color = NeupTheme.colors.textMuted,
                style = authorStyle
            )

            if (!post.isMine) {
                Text(
                    text = stringResource(reportTextRes),
                    modifier = Modifier.clickable(
                        interactionSource = null,
                        indication = null,
                        enabled = !isReported,
                        onClick = onReportClick
                    ),
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgExtraBold
                )
            }

            if (post.isHidden) {
                NeupBadge(
                    text = stringResource(Res.string.post_hidden_badge),
                    color = NeupBadgeColor.NEUTRAL
                )
            }
        }

        if (post.isHidden) {
            Text(
                text = stringResource(Res.string.post_detail_hidden_notice),
                color = NeupTheme.colors.textSubtle,
                style = NeupTheme.typography.bodySmRegular
            )
        }
    }
}

@Composable
private fun PostMainSection(
    post: PostDetailUiModel,
    expandedGuideOrders: Set<Int>,
    isGuideEmbedVisible: Boolean,
    onGuideToggle: (Int) -> Unit,
    onGuideLinkClick: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sectionSpacing = postDetailSectionSpacing(isPhone)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        PostReasonSection(
            reason = post.reason,
            hooks = post.hooks
        )

        PostGuidesSection(
            guides = post.guides,
            expandedGuideOrders = expandedGuideOrders,
            isEmbedVisible = isGuideEmbedVisible,
            onGuideToggle = onGuideToggle,
            onGuideLinkClick = onGuideLinkClick
        )

        PostNextStepSection(nextStep = post.nextStep)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PostReasonSection(
    reason: String,
    hooks: List<PostHook>,
    modifier: Modifier = Modifier
) {
    val hookLabelResList = hooks.mapNotNull { it.labelRes() }

    Column(modifier = modifier) {
        PostSectionTitle(text = stringResource(Res.string.post_detail_reason_title))

        Text(
            text = reason,
            style = postDetailBodyStyle()
        )

        if (hookLabelResList.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.padding(top = PostDetailScreenDimens.hookRowTopPadding),
                horizontalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.hookSpacing),
                verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.hookSpacing)
            ) {
                hookLabelResList.forEach { labelRes ->
                    PostHookTag(label = stringResource(labelRes))
                }
            }
        }
    }
}

@Composable
private fun PostGuidesSection(
    guides: List<PostGuideUiModel>,
    expandedGuideOrders: Set<Int>,
    isEmbedVisible: Boolean,
    onGuideToggle: (Int) -> Unit,
    onGuideLinkClick: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        PostSectionTitle(text = stringResource(Res.string.post_detail_guides_title))

        if (guides.isEmpty()) {
            PostEmptyText(text = stringResource(Res.string.post_detail_guides_empty))
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.guideSpacing)
            ) {
                guides.forEach { guide ->
                    PostGuideRow(
                        isExpanded = guide.order in expandedGuideOrders,
                        onToggle = { onGuideToggle(guide.order) },
                        guide = guide,
                        isEmbedVisible = isEmbedVisible,
                        onLinkClick = { url -> onGuideLinkClick(guide.order, url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PostNextStepSection(
    nextStep: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        PostSectionTitle(text = stringResource(Res.string.post_detail_next_step_title))

        if (nextStep == null) {
            PostEmptyText(text = stringResource(Res.string.post_detail_next_step_empty))
        } else {
            Text(
                text = nextStep,
                style = postDetailBodyStyle()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PostRelatedPostsSection(
    data: PostDetailData,
    onPostClick: (Long) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        PostSectionTitle(text = stringResource(Res.string.post_detail_related_posts_title))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.relatedPostSpacing),
            verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.relatedPostSpacing)
        ) {
            data.relatedPosts.items.forEach { relatedPost ->
                RelatedPostCard(
                    post = relatedPost,
                    matchedHooks = relatedPost.hooks.filter { hook -> hook in data.post.hooks },
                    onClick = { onPostClick(relatedPost.id) },
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = PostDetailScreenDimens.relatedPostMinWidth)
                )
            }
        }

        if (data.relatedPosts.hasNext) {
            NeupButton(
                text = stringResource(Res.string.post_detail_related_posts_more),
                onClick = onViewAllClick,
                modifier = Modifier.padding(top = PostDetailScreenDimens.relatedPostSpacing),
                color = NeupButtonColor.SECONDARY
            )
        }
    }
}

@Composable
private fun PostCommentsSection(
    post: PostDetailUiModel,
    comments: CursorPageUiModel<PostCommentUiModel>,
    reportedCommentIds: Set<Long>,
    commentFieldState: TextFieldState,
    isInputEnabled: Boolean,
    isSubmitEnabled: Boolean,
    isListLoading: Boolean,
    onDisabledInputClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onDeleteClick: (Long) -> Unit,
    onReportClick: (Long) -> Unit,
    onLoadMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val commentCountText = formatCount(post.commentCount)
    val emptyTextRes = if (post.isHidden) {
        Res.string.post_detail_comments_empty_hidden
    } else {
        Res.string.post_detail_comments_empty
    }

    Column(modifier = modifier) {
        PostSectionTitle(
            text = stringResource(Res.string.post_detail_comments_title, commentCountText)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.commentSpacing)
        ) {
            if (!post.isHidden) {
                PostCommentForm(
                    fieldState = commentFieldState,
                    isInputEnabled = isInputEnabled,
                    isSubmitEnabled = isSubmitEnabled,
                    onDisabledInputClick = onDisabledInputClick,
                    onSubmitClick = onSubmitClick
                )
            }

            if (comments.items.isEmpty() && !comments.hasNext) {
                PostEmptyText(text = stringResource(emptyTextRes))
            } else {
                comments.items.forEach { comment ->
                    PostCommentItem(
                        comment = comment,
                        isReported = comment.id in reportedCommentIds,
                        isActionVisible = !post.isHidden,
                        onDeleteClick = { onDeleteClick(comment.id) },
                        onReportClick = { onReportClick(comment.id) }
                    )
                }
            }

            if (comments.hasNext) {
                NeupListFooter(
                    isLoading = isListLoading,
                    onLoadMoreClick = onLoadMoreClick
                )
            }
        }
    }
}

@Composable
private fun PostThanksSection(
    post: PostDetailUiModel,
    isThanksRequestEnabled: Boolean,
    isBookmarkRequestEnabled: Boolean,
    isPostDeleteRequestEnabled: Boolean,
    onThanksClick: () -> Unit,
    onThanksCancelClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onBookmarkCancelClick: () -> Unit,
    onEditClick: () -> Unit,
    onPostDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(PostDetailScreenDimens.asideRadius)
    val thanksCountText = formatCount(post.thanksCount)
    val bookmarkTextRes = if (post.isBookmarked) {
        Res.string.post_detail_bookmarked
    } else {
        Res.string.post_detail_bookmark_button
    }
    val onBookmarkButtonClick = if (post.isBookmarked) onBookmarkCancelClick else onBookmarkClick
    val bookmarkButtonColor = if (post.isBookmarked) {
        NeupButtonColor.SELECTED
    } else {
        NeupButtonColor.SECONDARY
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = PostDetailScreenDimens.asideBorderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .padding(PostDetailScreenDimens.asidePadding),
        verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.asideSpacing)
    ) {
        Text(
            text = stringResource(Res.string.post_detail_thanks_count, thanksCountText),
            style = NeupTheme.typography.bodyMdBold
        )

        if (!post.isMine) {
            if (post.isThanked) {
                PostThanksSentBox(
                    isCancelEnabled = isThanksRequestEnabled,
                    onCancelClick = onThanksCancelClick
                )
            } else {
                NeupButton(
                    text = stringResource(Res.string.post_detail_thanks_button),
                    onClick = onThanksClick,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isThanksRequestEnabled
                )
            }

            NeupButton(
                text = stringResource(bookmarkTextRes),
                onClick = onBookmarkButtonClick,
                modifier = Modifier.fillMaxWidth(),
                color = bookmarkButtonColor,
                enabled = isBookmarkRequestEnabled
            )
        } else {
            if (!post.isHidden) {
                NeupButton(
                    text = stringResource(Res.string.post_detail_edit_button),
                    onClick = onEditClick,
                    modifier = Modifier.fillMaxWidth(),
                    color = NeupButtonColor.SECONDARY
                )
            }

            NeupButton(
                text = stringResource(Res.string.post_detail_delete_button),
                onClick = onPostDeleteClick,
                modifier = Modifier.fillMaxWidth(),
                color = NeupButtonColor.SECONDARY,
                enabled = isPostDeleteRequestEnabled
            )
        }
    }
}

@Composable
private fun PostNotFoundSection(
    onFeedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.notFoundSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.post_detail_not_found_title),
            subtitle = stringResource(Res.string.post_detail_not_found_subtitle),
            horizontalAlignment = Alignment.CenterHorizontally
        )

        NeupButton(
            text = stringResource(Res.string.not_found_feed_button),
            onClick = onFeedClick
        )
    }
}

@Composable
private fun postDetailBodyStyle() = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
    NeupTheme.typography.bodyMdRegular
} else {
    NeupTheme.typography.bodyXlRegular
}

private fun postDetailSectionSpacing(isPhone: Boolean) = if (isPhone) {
    PostDetailScreenDimens.phoneSectionSpacing
} else {
    PostDetailScreenDimens.webSectionSpacing
}

@Preview(name = "웹사이트")
@Composable
private fun PostDetailContentWebPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val data = PostDetailData(
        post = DummyData.dummyPostDetail,
        relatedPosts = DummyData.dummyRelatedPosts,
        comments = DummyData.dummyPostComments
    )

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.Loaded(data)),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostDetailContentPhonePreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val data = PostDetailData(
        post = DummyData.dummyPostDetail,
        relatedPosts = DummyData.dummyRelatedPosts,
        comments = DummyData.dummyPostComments
    )

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.Loaded(data)),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "덕분에 빠졌어요 보냄")
@Composable
private fun PostDetailContentThankedPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val post = DummyData.dummyPostDetail.copy(
        thanksCount = 13,
        isThanked = true
    )
    val data = PostDetailData(
        post = post,
        relatedPosts = DummyData.dummyRelatedPosts,
        comments = DummyData.dummyPostComments
    )

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.Loaded(data)),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "담아 둠")
@Composable
private fun PostDetailContentBookmarkedPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val post = DummyData.dummyPostDetail.copy(isBookmarked = true)
    val data = PostDetailData(
        post = post,
        relatedPosts = DummyData.dummyRelatedPosts,
        comments = DummyData.dummyPostComments
    )

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.Loaded(data)),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "신고함")
@Composable
private fun PostDetailContentReportedPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val data = PostDetailData(
        post = DummyData.dummyPostDetail,
        relatedPosts = DummyData.dummyRelatedPosts,
        comments = DummyData.dummyPostComments
    )

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(
                loadState = LoadState.Loaded(data),
                isPostReported = true
            ),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "내 글")
@Composable
private fun PostDetailContentMinePreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val post = DummyData.dummyPostDetail.copy(isMine = true)
    val data = PostDetailData(
        post = post,
        relatedPosts = DummyData.dummyRelatedPosts,
        comments = DummyData.dummyPostComments
    )

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.Loaded(data)),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "숨겨진 글")
@Composable
private fun PostDetailContentHiddenPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val post = DummyData.dummyPostDetail.copy(isMine = true, isHidden = true)
    val data = PostDetailData(
        post = post,
        relatedPosts = DummyData.dummyRelatedPosts,
        comments = DummyData.dummyPostComments
    )

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.Loaded(data)),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "입문 자료·다음 한 걸음·댓글 없음")
@Composable
private fun PostDetailContentEmptyPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val post = DummyData.dummyPostDetail.copy(
        guides = emptyList(),
        nextStep = null,
        commentCount = 0
    )
    val data = PostDetailData(
        post = post,
        relatedPosts = CursorPageUiModel(items = emptyList(), nextCursor = null),
        comments = CursorPageUiModel(items = emptyList(), nextCursor = null)
    )

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.Loaded(data)),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중")
@Composable
private fun PostDetailContentLoadingPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "없는 글")
@Composable
private fun PostDetailContentNotFoundPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.NotFound),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패")
@Composable
private fun PostDetailContentFailedPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    NeupTheme {
        PostDetailContent(
            uiState = PostDetailUiState(loadState = LoadState.Failed),
            commentFieldState = commentFieldState,
            reportDetailFieldState = reportDetailFieldState,
            onAction = {}
        )
    }
}