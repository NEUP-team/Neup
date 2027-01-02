package com.neup.presentation.ui.feed.postdetail

import com.neup.presentation.ui.feed.postdetail.model.PostCommentUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailDialog
import com.neup.presentation.ui.feed.postdetail.model.PostDetailMutation
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiAction
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded

internal fun reduce(state: PostDetailUiState, action: PostDetailUiAction): PostDetailUiState =
    when (action) {
        is PostDetailUiAction.SideEffectOnly -> state

        PostDetailUiAction.PostReportClick -> {
            if (state.isReportable) {
                state.copy(dialog = PostDetailDialog.POST_REPORT, selectedReportReason = null)
            } else {
                state
            }
        }

        is PostDetailUiAction.GuideToggle -> {
            val expandedGuideOrders = if (action.guideOrder in state.expandedGuideOrders) {
                state.expandedGuideOrders - action.guideOrder
            } else {
                state.expandedGuideOrders + action.guideOrder
            }
            state.copy(expandedGuideOrders = expandedGuideOrders)
        }

        PostDetailUiAction.ThanksClick -> {
            if (state.isThanksRequestable) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.ThanksCancelClick -> {
            if (state.isThanksRequestEnabled) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.BookmarkClick -> {
            if (state.isBookmarkRequestable) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.BookmarkCancelClick -> {
            if (state.isBookmarkRequestEnabled) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.PostDeleteClick -> state.copy(dialog = PostDetailDialog.POST_DELETE)

        PostDetailUiAction.CommentSubmitClick -> {
            if (state.isCommentSubmittable) state.copy(isRequesting = true) else state
        }

        is PostDetailUiAction.CommentDeleteClick -> {
            state.copy(
                dialog = PostDetailDialog.COMMENT_DELETE,
                deleteTargetCommentId = action.commentId
            )
        }

        is PostDetailUiAction.CommentReportClick -> {
            if (state.isReportable) {
                state.copy(
                    dialog = PostDetailDialog.COMMENT_REPORT,
                    selectedReportReason = null,
                    reportTargetCommentId = action.commentId
                )
            } else {
                state
            }
        }

        PostDetailUiAction.CommentsEndReach -> {
            if (state.isCommentsEndReachEnabled) state.copy(isCommentListLoading = true) else state
        }

        PostDetailUiAction.CommentsLoadMoreClick -> {
            if (state.isCommentsLoadMoreEnabled) {
                state.copy(isCommentListLoading = true, isCommentListLoadFailed = false)
            } else {
                state
            }
        }

        is PostDetailUiAction.ReportReasonSelect -> {
            state.copy(selectedReportReason = action.reason)
        }

        PostDetailUiAction.PostReportConfirm -> {
            if (state.isReportSubmitEnabled) {
                state.copy(dialog = null, isRequesting = true)
            } else {
                state
            }
        }

        PostDetailUiAction.PostReportDismiss -> state.copy(dialog = null)

        PostDetailUiAction.PostDeleteConfirm -> {
            if (state.isPostDeleteRequestEnabled) {
                state.copy(dialog = null, isRequesting = true)
            } else {
                state
            }
        }

        PostDetailUiAction.PostDeleteDismiss -> state.copy(dialog = null)

        PostDetailUiAction.CommentDeleteConfirm -> {
            if (state.isCommentDeleteRequestEnabled) {
                state.copy(
                    dialog = null,
                    deleteTargetCommentId = null,
                    isRequesting = true
                )
            } else {
                state
            }
        }

        PostDetailUiAction.CommentDeleteDismiss -> {
            state.copy(dialog = null, deleteTargetCommentId = null)
        }

        PostDetailUiAction.CommentReportConfirm -> {
            if (state.isReportSubmitEnabled) {
                state.copy(
                    dialog = null,
                    reportTargetCommentId = null,
                    isRequesting = true
                )
            } else {
                state
            }
        }

        PostDetailUiAction.CommentReportDismiss -> {
            state.copy(dialog = null, reportTargetCommentId = null)
        }
    }

internal fun reduce(state: PostDetailUiState, mutation: PostDetailMutation): PostDetailUiState {
    val reduced = when (mutation) {
        PostDetailMutation.RequestFailed -> state

        is PostDetailMutation.PostDetailLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.data))
        }

        PostDetailMutation.PostDetailNotFound -> {
            state.copy(loadState = LoadState.NotFound)
        }

        PostDetailMutation.PostDetailLoadFailed -> {
            state.copy(loadState = LoadState.Failed)
        }

        is PostDetailMutation.RelatedPostsLoaded -> {
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(relatedPosts = mutation.relatedPosts)
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.NextCommentsLoaded -> {
            val loadState = state.loadState.mapLoaded { data ->
                val comments = data.comments.append(mutation.comments) { comment -> comment.id }
                val sortedComments = comments.items.sortedWith(
                    compareByDescending<PostCommentUiModel> { comment ->
                        comment.id == data.highlightedCommentId
                    }.thenBy { comment -> comment.createdAt }
                )
                data.copy(comments = comments.copy(items = sortedComments))
            }
            state.copy(loadState = loadState, isCommentListLoading = false)
        }

        PostDetailMutation.NextCommentsLoadFailed -> {
            state.copy(isCommentListLoading = false, isCommentListLoadFailed = true)
        }

        is PostDetailMutation.LoginStateChanged -> state.copy(loginState = mutation.loginState)

        is PostDetailMutation.LoginGuideChanged -> {
            state.copy(isLoginGuideDialogVisible = mutation.isVisible)
        }

        is PostDetailMutation.RestrictionNoticeChanged -> {
            state.copy(isRestrictionDialogVisible = mutation.isVisible)
        }

        is PostDetailMutation.ThanksChanged -> {
            val loadState = state.loadState.mapLoaded { data ->
                val post = data.post.copy(
                    thanksCount = mutation.thanksCount,
                    isThanked = mutation.isThanked
                )
                val comments = data.comments.items.map { comment ->
                    if (comment.isMine) {
                        comment.copy(hasSentThanks = mutation.isThanked)
                    } else {
                        comment
                    }
                }
                data.copy(post = post, comments = data.comments.copy(items = comments))
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.BookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(post = data.post.copy(isBookmarked = mutation.isBookmarked))
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.CommentInputEdited -> {
            state.copy(isCommentInputFilled = mutation.isFilled)
        }

        is PostDetailMutation.CommentSubmitStarted -> {
            state.copy(submittingComment = mutation.comment)
        }

        is PostDetailMutation.CommentCreated -> {
            val loadState = state.loadState.mapLoaded { data ->
                val commentCount = data.post.commentCount + 1
                val comments = data.comments.items + mutation.comment
                data.copy(
                    post = data.post.copy(commentCount = commentCount),
                    comments = data.comments.copy(items = comments)
                )
            }
            state.copy(loadState = loadState)
        }

        PostDetailMutation.PostReported -> state.copy(isPostReported = true)

        is PostDetailMutation.CommentDeleted -> {
            val loadState = state.loadState.mapLoaded { data ->
                val commentCount = data.post.commentCount - 1
                val comments = data.comments.items.filterNot { it.id == mutation.commentId }
                data.copy(
                    post = data.post.copy(commentCount = commentCount),
                    comments = data.comments.copy(items = comments)
                )
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.CommentReported -> {
            state.copy(reportedCommentIds = state.reportedCommentIds + mutation.commentId)
        }

        is PostDetailMutation.PostUpdated -> {
            val loadState = state.loadState.mapLoaded { data ->
                if (data.post.id == mutation.post.id) {
                    val relatedPosts = data.relatedPosts.items.filter { relatedPost ->
                        relatedPost.hooks.any { hook -> hook in mutation.post.hooks }
                    }
                    data.copy(
                        post = mutation.post,
                        relatedPosts = data.relatedPosts.copy(items = relatedPosts)
                    )
                } else {
                    data
                }
            }
            state.copy(loadState = loadState)
        }
    }

    return if (mutation is PostDetailMutation.RequestFinished) {
        reduced.copy(isRequesting = false, submittingComment = null)
    } else {
        reduced
    }
}