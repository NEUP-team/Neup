package com.neup.domain.feature.post.repository

import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.model.PostCommentCreateBoard
import com.neup.domain.feature.post.model.PostCreateBoard
import com.neup.domain.feature.post.model.PostDetailBoard

interface PostRepository {
    suspend fun getPosts(category: String?, hook: String?): Result<List<PostBoard>>

    suspend fun getMyPosts(): Result<List<PostBoard>>

    suspend fun getPostDetail(postId: Long): Result<PostDetailBoard?>

    suspend fun createPost(post: PostCreateBoard): Result<Long>

    suspend fun sendThanks(postId: Long): Result<Unit>

    suspend fun cancelThanks(postId: Long): Result<Unit>

    suspend fun getComments(postId: Long): Result<List<PostCommentBoard>>

    suspend fun createComment(
        postId: Long,
        comment: PostCommentCreateBoard
    ): Result<PostCommentBoard>

    suspend fun deleteComment(commentId: Long): Result<Unit>
}