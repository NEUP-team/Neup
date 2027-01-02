package com.neup.presentation.ui.feed.postdetail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupIconButton
import com.neup.presentation.ui.component.NeupListFooter
import com.neup.presentation.ui.component.NeupLoadFailedPlaceholder
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.dialog.NeupConfirmDialog
import com.neup.presentation.ui.feed.component.PostLead
import com.neup.presentation.ui.feed.component.PostReason
import com.neup.presentation.ui.feed.component.PostTitle
import com.neup.presentation.ui.feed.postdetail.component.PostCommentForm
import com.neup.presentation.ui.feed.postdetail.component.PostCommentItem
import com.neup.presentation.ui.feed.postdetail.component.PostDetailSkeleton
import com.neup.presentation.ui.feed.postdetail.component.PostEmptyText
import com.neup.presentation.ui.feed.postdetail.component.PostGuideRow
import com.neup.presentation.ui.feed.postdetail.component.PostHiddenNotice
import com.neup.presentation.ui.feed.postdetail.component.PostNextStepText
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
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.afterFirstSentence
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.appeal_contact_copied
import com.neup.resources.appeal_contact_copy_failed
import com.neup.resources.ic_arrow_back
import com.neup.resources.ic_bookmark
import com.neup.resources.ic_bookmark_filled
import com.neup.resources.ic_share
import com.neup.resources.not_found_feed_button
import com.neup.resources.post_detail_action_failed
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
import com.neup.resources.post_detail_comment_unavailable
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
import com.neup.resources.post_detail_load_failed
import com.neup.resources.post_detail_not_found_subtitle
import com.neup.resources.post_detail_not_found_title
import com.neup.resources.post_detail_related_posts_more
import com.neup.resources.post_detail_related_posts_title
import com.neup.resources.post_detail_report_button
import com.neup.resources.post_detail_report_done
import com.neup.resources.post_detail_report_failed
import com.neup.resources.post_detail_report_title
import com.neup.resources.post_detail_reported
import com.neup.resources.post_detail_thanks_button
import com.neup.resources.post_detail_thanks_count
import com.neup.resources.post_share
import com.neup.resources.post_share_failed
import com.neup.resources.post_share_link_copied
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
    val webBodySpacing = 52.dp
    val webIntroSpacing = 16.dp
    val phoneIntroSpacing = 14.dp
    val dividerThickness = 1.dp
    val headerSpacing = 8.dp
    val titleRowSpacing = 8.dp
    val guidesBottomPadding = 12.dp
    val relatedPostSpacing = 12.dp
    val commentSpacing = 20.dp
    val thanksSpacing = 12.dp
    val thanksButtonSpacing = 8.dp
    val notFoundSpacing = 24.dp
    val commentScrollPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
}

private const val INTRO_COLUMN_WEIGHT = 2f
private const val RELATED_COLUMN_WEIGHT = 1f

@Composable
fun PostDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPostEdit: (Long) -> Unit,
    onNavigateToPostDetail: (Long) -> Unit,
    onNavigateToRelatedPosts: (Long) -> Unit,
    onNavigateToFeed: () -> Unit,
    modifier: Modifier = Modifier,
    highlightedCommentId: Long? = null,
    viewModel: PostDetailViewModel = koinViewModel(
        parameters = { parametersOf(highlightedCommentId) }
    )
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

                PostDetailUiEvent.ShowLoadFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_load_failed))
                }

                PostDetailUiEvent.ShowHighlightedCommentUnavailableSnackbar -> {
                    snackbar.show(getString(Res.string.post_detail_comment_unavailable))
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

                PostDetailUiEvent.ShowLinkCopiedSnackbar -> {
                    snackbar.show(getString(Res.string.post_share_link_copied))
                }

                PostDetailUiEvent.ShowShareFailedSnackbar -> {
                    snackbar.show(getString(Res.string.post_share_failed))
                }

                PostDetailUiEvent.ShowContactCopiedSnackbar -> {
                    snackbar.show(getString(Res.string.appeal_contact_copied))
                }

                PostDetailUiEvent.ShowContactCopyFailedSnackbar -> {
                    snackbar.show(getString(Res.string.appeal_contact_copy_failed))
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
                    isDialogVisible = uiState.isAnyDialogVisible,
                    submittingComment = uiState.submittingComment,
                    commentFieldState = commentFieldState,
                    isThanksRequestEnabled = uiState.isThanksRequestEnabled,
                    isBookmarkRequestEnabled = uiState.isBookmarkRequestEnabled,
                    isPostDeleteRequestEnabled = uiState.isPostDeleteRequestEnabled,
                    isCommentInputEnabled = !uiState.loginState.isLoginRequired,
                    isCommentSubmitEnabled = uiState.isCommentSubmitEnabled,
                    isCommentListLoadFailed = uiState.isCommentListLoadFailed,
                    onContactCopyClick = { onAction(PostDetailUiAction.ContactCopyClick) },
                    onPostReportClick = { onAction(PostDetailUiAction.PostReportClick) },
                    onGuideToggle = { guideOrder ->
                        onAction(PostDetailUiAction.GuideToggle(guideOrder))
                    },
                    onGuideLinkClick = { guideOrder, url ->
                        onAction(PostDetailUiAction.GuideLinkClick(guideOrder, url))
                    },
                    onThanksClick = { onAction(PostDetailUiAction.ThanksClick) },
                    onThanksCancelClick = { onAction(PostDetailUiAction.ThanksCancelClick) },
                    onShareClick = { onAction(PostDetailUiAction.ShareClick) },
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
                    onCommentsEndReach = { onAction(PostDetailUiAction.CommentsEndReach) },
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
    isDialogVisible: Boolean,
    submittingComment: PostCommentUiModel?,
    commentFieldState: TextFieldState,
    isThanksRequestEnabled: Boolean,
    isBookmarkRequestEnabled: Boolean,
    isPostDeleteRequestEnabled: Boolean,
    isCommentInputEnabled: Boolean,
    isCommentSubmitEnabled: Boolean,
    isCommentListLoadFailed: Boolean,
    onContactCopyClick: () -> Unit,
    onPostReportClick: () -> Unit,
    onGuideToggle: (Int) -> Unit,
    onGuideLinkClick: (Int, String) -> Unit,
    onThanksClick: () -> Unit,
    onThanksCancelClick: () -> Unit,
    onShareClick: () -> Unit,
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
    onCommentsEndReach: () -> Unit,
    onCommentsLoadMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sectionSpacing = postDetailSectionSpacing(isPhone)
    val introSpacing = if (isPhone) {
        PostDetailScreenDimens.phoneIntroSpacing
    } else {
        PostDetailScreenDimens.webIntroSpacing
    }
    val post = data.post

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        if (post.isHidden) {
            PostHiddenNotice(
                isUnderReview = post.isUnderReview,
                onContactCopyClick = onContactCopyClick
            )
        }

        if (isPhone) {
            Column(verticalArrangement = Arrangement.spacedBy(introSpacing)) {
                PostHeaderSection(
                    post = post,
                    isReported = isPostReported,
                    onReportClick = onPostReportClick
                )

                PostReasonSection(
                    post = post,
                    spacing = introSpacing
                )
            }

            PostGuidesSection(
                post = post,
                expandedGuideOrders = expandedGuideOrders,
                isDialogVisible = isDialogVisible,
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
                onShareClick = onShareClick,
                onBookmarkClick = onBookmarkClick,
                onBookmarkCancelClick = onBookmarkCancelClick,
                onEditClick = onEditClick,
                onPostDeleteClick = onPostDeleteClick
            )

            if (data.relatedPosts.items.isNotEmpty()) {
                HorizontalDivider(
                    thickness = PostDetailScreenDimens.dividerThickness,
                    color = NeupTheme.colors.borderDefault
                )

                PostRelatedPostsSection(
                    data = data,
                    onPostClick = onRelatedPostClick,
                    onViewAllClick = onRelatedPostsViewAllClick
                )
            }

            HorizontalDivider(
                thickness = PostDetailScreenDimens.dividerThickness,
                color = NeupTheme.colors.borderDefault
            )

            PostCommentsSection(
                data = data,
                reportedCommentIds = reportedCommentIds,
                submittingComment = submittingComment,
                commentFieldState = commentFieldState,
                isInputEnabled = isCommentInputEnabled,
                isSubmitEnabled = isCommentSubmitEnabled,
                isListLoadFailed = isCommentListLoadFailed,
                onDisabledInputClick = onDisabledCommentInputClick,
                onSubmitClick = onCommentSubmitClick,
                onDeleteClick = onCommentDeleteClick,
                onReportClick = onCommentReportClick,
                onEndReach = onCommentsEndReach,
                onLoadMoreClick = onCommentsLoadMoreClick
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.webBodySpacing)
            ) {
                Column(
                    modifier = Modifier.weight(INTRO_COLUMN_WEIGHT),
                    verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(introSpacing)) {
                        PostHeaderSection(
                            post = post,
                            isReported = isPostReported,
                            onReportClick = onPostReportClick
                        )

                        PostReasonSection(
                            post = post,
                            spacing = introSpacing
                        )

                        PostThanksSection(
                            post = post,
                            isThanksRequestEnabled = isThanksRequestEnabled,
                            isBookmarkRequestEnabled = isBookmarkRequestEnabled,
                            isPostDeleteRequestEnabled = isPostDeleteRequestEnabled,
                            onThanksClick = onThanksClick,
                            onThanksCancelClick = onThanksCancelClick,
                            onShareClick = onShareClick,
                            onBookmarkClick = onBookmarkClick,
                            onBookmarkCancelClick = onBookmarkCancelClick,
                            onEditClick = onEditClick,
                            onPostDeleteClick = onPostDeleteClick
                        )
                    }

                    HorizontalDivider(
                        thickness = PostDetailScreenDimens.dividerThickness,
                        color = NeupTheme.colors.borderDefault
                    )

                    PostGuidesSection(
                        post = post,
                        expandedGuideOrders = expandedGuideOrders,
                        isDialogVisible = isDialogVisible,
                        onGuideToggle = onGuideToggle,
                        onGuideLinkClick = onGuideLinkClick
                    )

                    HorizontalDivider(
                        thickness = PostDetailScreenDimens.dividerThickness,
                        color = NeupTheme.colors.borderDefault
                    )

                    PostCommentsSection(
                        data = data,
                        reportedCommentIds = reportedCommentIds,
                        submittingComment = submittingComment,
                        commentFieldState = commentFieldState,
                        isInputEnabled = isCommentInputEnabled,
                        isSubmitEnabled = isCommentSubmitEnabled,
                        isListLoadFailed = isCommentListLoadFailed,
                        onDisabledInputClick = onDisabledCommentInputClick,
                        onSubmitClick = onCommentSubmitClick,
                        onDeleteClick = onCommentDeleteClick,
                        onReportClick = onCommentReportClick,
                        onEndReach = onCommentsEndReach,
                        onLoadMoreClick = onCommentsLoadMoreClick
                    )
                }

                if (data.relatedPosts.items.isNotEmpty()) {
                    PostRelatedPostsSection(
                        data = data,
                        onPostClick = onRelatedPostClick,
                        onViewAllClick = onRelatedPostsViewAllClick,
                        modifier = Modifier.weight(RELATED_COLUMN_WEIGHT)
                    )
                }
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
    val reportTextRes = if (isReported) {
        Res.string.post_detail_report_done
    } else {
        Res.string.post_detail_report_button
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.headerSpacing)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.titleRowSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SelectionContainer(modifier = Modifier.weight(1f)) {
                PostTitle(
                    authorNickname = post.authorNickname,
                    subjectName = post.subjectName
                )
            }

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
        }
    }
}

@Composable
private fun PostReasonSection(
    post: PostDetailUiModel,
    spacing: Dp,
    modifier: Modifier = Modifier
) {
    SelectionContainer(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            PostLead(reason = post.reason)

            PostReason(
                reason = post.reason.afterFirstSentence(),
                hooks = post.hooks
            )
        }
    }
}

@Composable
private fun PostGuidesSection(
    post: PostDetailUiModel,
    expandedGuideOrders: Set<Int>,
    isDialogVisible: Boolean,
    onGuideToggle: (Int) -> Unit,
    onGuideLinkClick: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        PostSectionTitle(text = stringResource(Res.string.post_detail_guides_title))

        Column(modifier = Modifier.padding(bottom = PostDetailScreenDimens.guidesBottomPadding)) {
            if (post.guides.isEmpty()) {
                PostEmptyText(text = stringResource(Res.string.post_detail_guides_empty))
            } else {
                post.guides.forEach { guide ->
                    PostGuideRow(
                        isExpanded = guide.order in expandedGuideOrders,
                        onToggle = { onGuideToggle(guide.order) },
                        guide = guide,
                        isDialogVisible = isDialogVisible,
                        onLinkClick = { url -> onGuideLinkClick(guide.order, url) }
                    )
                }
            }
        }

        PostNextStepText(nextStep = post.nextStep)
    }
}

@Composable
private fun PostRelatedPostsSection(
    data: PostDetailData,
    onPostClick: (Long) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        PostSectionTitle(text = stringResource(Res.string.post_detail_related_posts_title))

        Column(
            verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.relatedPostSpacing)
        ) {
            data.relatedPosts.items.forEach { relatedPost ->
                RelatedPostCard(
                    post = relatedPost,
                    matchedHooks = relatedPost.hooks.filter { hook -> hook in data.post.hooks },
                    onClick = { onPostClick(relatedPost.id) }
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
    data: PostDetailData,
    reportedCommentIds: Set<Long>,
    submittingComment: PostCommentUiModel?,
    commentFieldState: TextFieldState,
    isInputEnabled: Boolean,
    isSubmitEnabled: Boolean,
    isListLoadFailed: Boolean,
    onDisabledInputClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onDeleteClick: (Long) -> Unit,
    onReportClick: (Long) -> Unit,
    onEndReach: () -> Unit,
    onLoadMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var isScrolledToComment by rememberSaveable { mutableStateOf(false) }

    val post = data.post
    val comments = data.comments
    val commentCountText = formatCount(post.commentCount)
    val emptyTextRes = if (post.isHidden) {
        Res.string.post_detail_comments_empty_hidden
    } else {
        Res.string.post_detail_comments_empty
    }

    LaunchedEffect(bringIntoViewRequester) {
        if (data.highlightedCommentId == null || isScrolledToComment) return@LaunchedEffect

        isScrolledToComment = true
        bringIntoViewRequester.bringIntoView()
    }

    Column(
        modifier = modifier
            .outsetVertical(PostDetailScreenDimens.commentScrollPadding)
            .bringIntoViewRequester(bringIntoViewRequester)
            .padding(PostDetailScreenDimens.commentScrollPadding)
    ) {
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

            if (comments.items.isEmpty() && !comments.hasNext && submittingComment == null) {
                PostEmptyText(text = stringResource(emptyTextRes))
            } else {
                comments.items.forEach { comment ->
                    PostCommentItem(
                        comment = comment,
                        isReported = comment.id in reportedCommentIds,
                        isDeletable = !post.isHidden && (post.isMine || comment.isMine),
                        isReportable = !post.isHidden && !comment.isMine,
                        onDeleteClick = { onDeleteClick(comment.id) },
                        onReportClick = { onReportClick(comment.id) },
                        isHighlighted = comment.id == data.highlightedCommentId
                    )
                }
            }

            submittingComment?.let { comment ->
                PostCommentItem(
                    comment = comment,
                    isReported = false,
                    isDeletable = false,
                    isReportable = false,
                    onDeleteClick = {},
                    onReportClick = {},
                    isSubmitting = true
                )
            }

            if (comments.hasNext) {
                key(comments.nextCursor) {
                    NeupListFooter(
                        isLoading = !isListLoadFailed,
                        onLoadMoreClick = onLoadMoreClick,
                        modifier = Modifier.onVisibilityChanged { isVisible ->
                            if (isVisible) onEndReach()
                        }
                    )
                }
            }
        }
    }
}

private fun Modifier.outsetVertical(outset: PaddingValues): Modifier =
    layout { measurable, constraints ->
        val top = outset.calculateTopPadding().roundToPx()
        val bottom = outset.calculateBottomPadding().roundToPx()
        val placeable = measurable.measure(constraints)
        val height = placeable.height - top - bottom

        layout(width = placeable.width, height = height) {
            placeable.place(x = 0, y = -top)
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
    onShareClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onBookmarkCancelClick: () -> Unit,
    onEditClick: () -> Unit,
    onPostDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thanksCountText = formatCount(post.thanksCount)
    val bookmarkTextRes = if (post.isBookmarked) {
        Res.string.post_detail_bookmarked
    } else {
        Res.string.post_detail_bookmark_button
    }
    val onBookmarkButtonClick = if (post.isBookmarked) onBookmarkCancelClick else onBookmarkClick
    val bookmarkIcon = if (post.isBookmarked) {
        Res.drawable.ic_bookmark_filled
    } else {
        Res.drawable.ic_bookmark
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostDetailScreenDimens.thanksSpacing)
    ) {
        Text(
            text = stringResource(Res.string.post_detail_thanks_count, thanksCountText),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(
                PostDetailScreenDimens.thanksButtonSpacing
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!post.isMine) {
                if (post.isThanked) {
                    PostThanksSentBox(
                        isCancelEnabled = isThanksRequestEnabled,
                        onCancelClick = onThanksCancelClick,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    NeupButton(
                        text = stringResource(Res.string.post_detail_thanks_button),
                        onClick = onThanksClick,
                        modifier = Modifier.weight(1f),
                        enabled = isThanksRequestEnabled
                    )
                }

                NeupIconButton(
                    icon = Res.drawable.ic_share,
                    contentDescription = stringResource(Res.string.post_share),
                    onClick = onShareClick
                )
                NeupIconButton(
                    icon = bookmarkIcon,
                    contentDescription = stringResource(bookmarkTextRes),
                    onClick = onBookmarkButtonClick,
                    enabled = isBookmarkRequestEnabled
                )
            } else {
                if (!post.isHidden) {
                    NeupButton(
                        text = stringResource(Res.string.post_detail_edit_button),
                        onClick = onEditClick,
                        modifier = Modifier.weight(1f),
                        color = NeupButtonColor.SECONDARY
                    )
                }

                NeupButton(
                    text = stringResource(Res.string.post_detail_delete_button),
                    onClick = onPostDeleteClick,
                    modifier = Modifier.weight(1f),
                    color = NeupButtonColor.SECONDARY,
                    enabled = isPostDeleteRequestEnabled
                )

                if (!post.isHidden) {
                    NeupIconButton(
                        icon = Res.drawable.ic_share,
                        contentDescription = stringResource(Res.string.post_share),
                        onClick = onShareClick
                    )
                }
            }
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

@Preview(name = "눌러서 온 댓글")
@Composable
private fun PostDetailContentHighlightedPreview() {
    val commentFieldState = rememberTextFieldState()
    val reportDetailFieldState = rememberTextFieldState()

    val data = PostDetailData(
        post = DummyData.dummyPostDetail,
        relatedPosts = DummyData.dummyRelatedPosts,
        comments = DummyData.dummyPostComments,
        highlightedCommentId = DummyData.dummyPostComments.items.last().id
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