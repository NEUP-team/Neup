package com.neup.data.feature.post.repository

import com.neup.data.feature.post.fake.FakePostData
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.repository.PostRepository

class PostRepositoryImpl : PostRepository {
    private val thankedPostIds = mutableSetOf<Long>()

    override suspend fun getPosts(category: String?, hook: String?): Result<List<PostBoard>> {
        val posts = FakePostData.posts.filter { post ->
            val isCategoryMatched = category == null || post.category == category
            val isHookMatched = hook == null || hook in post.hooks

            isCategoryMatched && isHookMatched
        }.map { post -> post.copy(thanksCount = post.thanksCount + post.myThanksCount()) }

        return Result.success(posts)
    }

    override suspend fun getPostDetail(postId: Long): Result<PostDetailBoard?> {
        val post = FakePostData.posts.find { it.id == postId } ?: return Result.success(null)

        val postDetail = PostDetailBoard(
            id = post.id,
            author = post.author,
            subjectName = post.subjectName,
            category = post.category,
            reason = post.reason,
            hooks = post.hooks,
            starters = FakePostData.starters[post.id].orEmpty(),
            nextStep = FakePostData.nextSteps[post.id],
            thanksCount = post.thanksCount + post.myThanksCount(),
            isThanked = post.id in thankedPostIds,
            isMine = post.author.id == FakePostData.myAuthorId,
            createdAt = post.createdAt
        )

        return Result.success(postDetail)
    }
    override suspend fun sendThanks(postId: Long): Result<Unit> {
        thankedPostIds.add(postId)

        return Result.success(Unit)
    }

    override suspend fun cancelThanks(postId: Long): Result<Unit> {
        thankedPostIds.remove(postId)

        return Result.success(Unit)
    }

    private fun PostBoard.myThanksCount(): Int = if (id in thankedPostIds) 1 else 0
}