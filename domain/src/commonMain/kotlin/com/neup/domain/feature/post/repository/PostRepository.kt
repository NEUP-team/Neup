package com.neup.domain.feature.post.repository

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.MyCommentBoard
import com.neup.domain.feature.post.model.MyReportBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostBookmarkBoard
import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.model.PostCommentCreateBoard
import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostPageBoard
import com.neup.domain.feature.post.model.PostReactionBoard
import com.neup.domain.feature.post.model.PostReportCreateBoard
import com.neup.domain.feature.post.model.PostStatsBoard
import com.neup.domain.feature.post.model.PostThanksBoard
import com.neup.domain.feature.post.model.PostWriteBoard

interface PostRepository {
    suspend fun getPosts(
        category: String?,
        hooks: List<String>,
        keyword: String?,
        page: Int,
        size: Int
    ): Result<PostPageBoard>

    suspend fun getMyPosts(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>>

    suspend fun getRelatedPosts(
        postId: Long,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>>

    suspend fun getPostDetail(postId: Long): Result<PostDetailBoard>

    suspend fun getMyStats(): Result<PostStatsBoard>

    suspend fun createPost(post: PostWriteBoard): Result<PostDetailBoard>

    suspend fun updatePost(postId: Long, post: PostWriteBoard): Result<PostDetailBoard>

    suspend fun deletePost(postId: Long): Result<Unit>

    suspend fun getComments(
        postId: Long,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostCommentBoard>>

    suspend fun getMyComments(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<MyCommentBoard>>

    suspend fun getComment(postId: Long, commentId: Long): Result<PostCommentBoard>

    suspend fun createComment(
        postId: Long,
        comment: PostCommentCreateBoard
    ): Result<PostCommentBoard>

    suspend fun deleteComment(postId: Long, commentId: Long): Result<Unit>

    suspend fun sendThanks(postId: Long): Result<PostThanksBoard>

    suspend fun cancelThanks(postId: Long): Result<PostThanksBoard>

    suspend fun getThankedPosts(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>>

    suspend fun getBookmarkedPosts(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>>

    suspend fun addBookmark(postId: Long): Result<PostBookmarkBoard>

    suspend fun removeBookmark(postId: Long): Result<PostBookmarkBoard>

    suspend fun getReactions(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostReactionBoard>>

    suspend fun getUnseenReactionCount(): Result<Int>

    suspend fun readReaction(reactionId: Long): Result<Unit>

    suspend fun markReactionsSeen(): Result<Unit>

    suspend fun getMyReports(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<MyReportBoard>>

    suspend fun reportPost(postId: Long, report: PostReportCreateBoard): Result<Unit>

    suspend fun reportComment(
        postId: Long,
        commentId: Long,
        report: PostReportCreateBoard
    ): Result<Unit>
}