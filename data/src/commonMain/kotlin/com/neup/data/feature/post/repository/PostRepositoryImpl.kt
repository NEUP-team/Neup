package com.neup.data.feature.post.repository

import com.neup.data.feature.post.fake.FakePostData
import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.model.PostCommentCreateBoard
import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostPageBoard
import com.neup.domain.feature.post.model.PostReactionBoard
import com.neup.domain.feature.post.model.PostStatsBoard
import com.neup.domain.feature.post.model.PostWriteBoard
import com.neup.domain.feature.post.repository.PostRepository
import kotlin.time.Clock
import kotlin.time.Instant

class PostRepositoryImpl : PostRepository {
    private val posts = FakePostData.posts.toMutableList()
    private val guides = FakePostData.guides.toMutableMap()
    private val nextSteps = FakePostData.nextSteps.toMutableMap()
    private val thankedPostIds = mutableSetOf<Long>()
    private val bookmarks = FakePostData.bookmarks.toMutableMap()
    private val comments = FakePostData.comments
        .mapValues { (_, postComments) -> postComments.toMutableList() }
        .toMutableMap()
    private val reactions = FakePostData.reactions.toMutableList()
    private val readReactionIds = mutableSetOf<Long>()
    private val unseenReactionIds = reactions.filterNot { it.isRead }.map { it.id }.toMutableSet()

    override suspend fun getPosts(
        category: String?,
        hook: String?,
        page: Int,
        size: Int
    ): Result<PostPageBoard> {
        val filteredPosts = posts.filter { post ->
            val isCategoryMatched = category == null || post.category == category
            val isHookMatched = hook == null || hook in post.hooks

            isCategoryMatched && isHookMatched
        }.map { post ->
            val thanksCount = post.thanksCount + post.myThanksCount()
            post.copy(thanksCount = thanksCount)
        }

        val pages = filteredPosts.chunked(size)
        val postPage = PostPageBoard(
            items = pages.getOrNull(page - 1) ?: emptyList(),
            page = page,
            totalPages = pages.size,
            totalCount = filteredPosts.size
        )

        return Result.success(postPage)
    }

    override suspend fun getMyPosts(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>> {
        val myPosts = posts.filter { post -> post.author.id == FakePostData.myAuthorId }

        return Result.success(myPosts.toCursorPage(cursor, size) { post -> post.id })
    }

    override suspend fun getBookmarkedPosts(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>> {
        val bookmarkedPosts = posts
            .filter { post -> post.id in bookmarks }
            .sortedByDescending { post -> Instant.parse(bookmarks.getValue(post.id)) }

        return Result.success(bookmarkedPosts.toCursorPage(cursor, size) { post -> post.id })
    }

    override suspend fun getRelatedPosts(
        postId: Long,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>?> {
        val targetPost = posts.find { it.id == postId } ?: return Result.success(null)
        val relatedPosts = posts
            .filter { post -> post.id != postId && post.author.id != FakePostData.myAuthorId }
            .filter { post -> post.matchedHookCount(targetPost) > 0 }
            .sortedWith(
                compareByDescending<PostBoard> { post -> post.matchedHookCount(targetPost) }
                    .thenByDescending { post -> Instant.parse(post.createdAt) }
            )
            .map { post ->
                val thanksCount = post.thanksCount + post.myThanksCount()
                post.copy(thanksCount = thanksCount)
            }

        return Result.success(relatedPosts.toCursorPage(cursor, size) { post -> post.id })
    }

    override suspend fun getPostDetail(postId: Long): Result<PostDetailBoard?> {
        val post = posts.find { it.id == postId } ?: return Result.success(null)
        val thanksCount = post.thanksCount + post.myThanksCount()

        val postDetail = PostDetailBoard(
            id = post.id,
            author = post.author,
            subjectName = post.subjectName,
            category = post.category,
            reason = post.reason,
            hooks = post.hooks,
            guides = guides[post.id] ?: emptyList(),
            nextStep = nextSteps[post.id],
            thanksCount = thanksCount,
            commentCount = comments[postId]?.size ?: 0,
            isThanked = post.id in thankedPostIds,
            isBookmarked = post.id in bookmarks,
            isMine = post.author.id == FakePostData.myAuthorId,
            createdAt = post.createdAt
        )

        return Result.success(postDetail)
    }

    override suspend fun getComments(
        postId: Long,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostCommentBoard>> {
        val postComments = (comments[postId] ?: emptyList()).map { comment ->
            if (comment.isMine) comment.copy(hasSentThanks = postId in thankedPostIds) else comment
        }

        val lastCommentId = cursor?.toLong() ?: 0L
        val nextComments = postComments.filter { comment -> comment.id > lastCommentId }
        val items = nextComments.take(size)
        val nextCursor = if (nextComments.size > size) items.last().id.toString() else null

        return Result.success(CursorPageBoard(items = items, nextCursor = nextCursor))
    }

    override suspend fun getReactions(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostReactionBoard>> {
        val readReactions = reactions.map { reaction ->
            if (reaction.id in readReactionIds) reaction.copy(isRead = true) else reaction
        }

        return Result.success(readReactions.toCursorPage(cursor, size) { reaction -> reaction.id })
    }

    override suspend fun getMyStats(): Result<PostStatsBoard> {
        val myPosts = posts.filter { post -> post.author.id == FakePostData.myAuthorId }
        val myStats = PostStatsBoard(
            postCount = myPosts.size,
            thanksCount = myPosts.sumOf { post -> post.thanksCount },
            bookmarkCount = posts.count { post -> post.id in bookmarks },
            topHooks = emptyList()
        )

        return Result.success(myStats)
    }

    override suspend fun getUnseenReactionCount(): Result<Int> {
        return Result.success(unseenReactionIds.size)
    }

    override suspend fun createPost(post: PostWriteBoard): Result<Long> {
        val lastPostId = posts.maxOf { it.id }
        val postId = lastPostId + 1
        val createdPost = PostBoard(
            id = postId,
            author = FakePostData.myAuthor,
            subjectName = post.subjectName,
            category = post.category,
            reason = post.reason,
            hooks = post.hooks,
            thanksCount = 0,
            createdAt = Clock.System.now().toString()
        )

        posts.add(0, createdPost)
        guides[postId] = post.guides
        post.nextStep?.let { nextSteps[postId] = it }

        return Result.success(postId)
    }

    override suspend fun createComment(
        postId: Long,
        comment: PostCommentCreateBoard
    ): Result<PostCommentBoard> {
        val lastCommentId = comments.values.flatten().maxOfOrNull { it.id } ?: 0L
        val commentId = lastCommentId + 1
        val isPostAuthor = posts.any { post ->
            post.id == postId && post.author.id == FakePostData.myAuthorId
        }
        val createdComment = PostCommentBoard(
            id = commentId,
            author = FakePostData.myAuthor,
            content = comment.content,
            isPostAuthor = isPostAuthor,
            hasSentThanks = postId in thankedPostIds,
            isMine = true,
            createdAt = Clock.System.now().toString()
        )

        comments.getOrPut(postId) { mutableListOf() }.add(createdComment)

        return Result.success(createdComment)
    }

    override suspend fun updatePost(postId: Long, post: PostWriteBoard): Result<PostDetailBoard> {
        val postIndex = posts.indexOfFirst { post ->
            post.id == postId && post.author.id == FakePostData.myAuthorId
        }
        if (postIndex < 0) {
            return Result.failure(NoSuchElementException("내 소개 글을 찾을 수 없습니다."))
        }

        posts[postIndex] = posts[postIndex].copy(
            subjectName = post.subjectName,
            category = post.category,
            reason = post.reason,
            hooks = post.hooks
        )
        guides[postId] = post.guides
        val nextStep = post.nextStep
        if (nextStep == null) nextSteps.remove(postId) else nextSteps[postId] = nextStep

        return getPostDetail(postId).mapCatching { postDetail ->
            postDetail ?: error("고친 소개 글을 찾을 수 없습니다.")
        }
    }

    override suspend fun deletePost(postId: Long): Result<Unit> {
        val isRemoved = posts.removeAll { post ->
            post.id == postId && post.author.id == FakePostData.myAuthorId
        }
        if (!isRemoved) {
            return Result.failure(NoSuchElementException("내 소개 글을 찾을 수 없습니다."))
        }

        guides.remove(postId)
        nextSteps.remove(postId)
        thankedPostIds.remove(postId)
        bookmarks.remove(postId)
        comments.remove(postId)
        val deletedReactionIds = reactions
            .filter { reaction -> reaction.postId == postId }
            .map { reaction -> reaction.id }
        reactions.removeAll { reaction -> reaction.id in deletedReactionIds }
        unseenReactionIds.removeAll(deletedReactionIds)

        return Result.success(Unit)
    }

    override suspend fun deleteComment(commentId: Long): Result<Unit> {
        comments.values.forEach { postComments ->
            postComments.removeAll { comment -> comment.id == commentId }
        }

        return Result.success(Unit)
    }

    override suspend fun sendThanks(postId: Long): Result<Unit> {
        thankedPostIds.add(postId)

        return Result.success(Unit)
    }

    override suspend fun cancelThanks(postId: Long): Result<Unit> {
        thankedPostIds.remove(postId)

        return Result.success(Unit)
    }

    override suspend fun readReaction(reactionId: Long): Result<Unit> {
        readReactionIds.add(reactionId)

        return Result.success(Unit)
    }

    override suspend fun markReactionsSeen(): Result<Unit> {
        unseenReactionIds.clear()

        return Result.success(Unit)
    }

    override suspend fun addBookmark(postId: Long): Result<Unit> {
        bookmarks[postId] = Clock.System.now().toString()

        return Result.success(Unit)
    }

    override suspend fun removeBookmark(postId: Long): Result<Unit> {
        bookmarks.remove(postId)

        return Result.success(Unit)
    }

    private fun <T> List<T>.toCursorPage(
        cursor: String?,
        size: Int,
        idOf: (T) -> Long
    ): CursorPageBoard<T> {
        val startIndex = indexOfFirst { item -> idOf(item).toString() == cursor } + 1
        val items = drop(startIndex).take(size)
        val hasNext = startIndex + items.size < this.size
        val nextCursor = if (hasNext) idOf(items.last()).toString() else null

        return CursorPageBoard(items = items, nextCursor = nextCursor)
    }

    private fun PostBoard.matchedHookCount(targetPost: PostBoard): Int =
        hooks.count { hook -> hook in targetPost.hooks }

    private fun PostBoard.myThanksCount(): Int = if (id in thankedPostIds) 1 else 0
}