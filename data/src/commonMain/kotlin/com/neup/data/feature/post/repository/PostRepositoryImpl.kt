package com.neup.data.feature.post.repository

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.apiCall
import com.neup.data.feature.post.api.PostApi
import com.neup.data.feature.post.model.toDataModel
import com.neup.data.feature.post.model.toDomainModel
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
import com.neup.domain.feature.post.repository.PostRepository

class PostRepositoryImpl(
    private val postApi: PostApi,
    private val accessTokenManager: AccessTokenManager
) : PostRepository {
    override suspend fun getPosts(
        category: String?,
        hooks: List<String>,
        keyword: String?,
        page: Int,
        size: Int
    ): Result<PostPageBoard> =
        apiCall("소개 글 목록을 불러오지 못했습니다.") {
            accessTokenManager.withAccessTokenIfLoggedIn { accessToken ->
                postApi.getPosts(
                    accessToken = accessToken,
                    category = category,
                    hooks = hooks,
                    keyword = keyword,
                    page = page,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun getMyPosts(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>> =
        apiCall("내가 소개한 최애를 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.getMyPosts(
                    accessToken = accessToken,
                    cursor = cursor,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun getRelatedPosts(
        postId: Long,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>> =
        apiCall("같은 포인트로 빠진 다른 최애를 불러오지 못했습니다.") {
            accessTokenManager.withAccessTokenIfLoggedIn { accessToken ->
                postApi.getRelatedPosts(
                    accessToken = accessToken,
                    postId = postId,
                    cursor = cursor,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun getPostDetail(postId: Long): Result<PostDetailBoard> =
        apiCall("소개 글을 불러오지 못했습니다.") {
            accessTokenManager.withAccessTokenIfLoggedIn { accessToken ->
                postApi.getPostDetail(accessToken, postId).toDomainModel()
            }
        }

    override suspend fun getMyStats(): Result<PostStatsBoard> =
        apiCall("나의 최애들 숫자를 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.getMyStats(accessToken).toDomainModel()
            }
        }

    override suspend fun createPost(post: PostWriteBoard): Result<PostDetailBoard> =
        apiCall("소개 글을 올리지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.createPost(accessToken, post.toDataModel()).toDomainModel()
            }
        }

    override suspend fun updatePost(postId: Long, post: PostWriteBoard): Result<PostDetailBoard> =
        apiCall("소개 글을 고치지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.updatePost(
                    accessToken = accessToken,
                    postId = postId,
                    request = post.toDataModel()
                ).toDomainModel()
            }
        }

    override suspend fun deletePost(postId: Long): Result<Unit> =
        apiCall("소개 글을 지우지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.deletePost(accessToken, postId)
            }
        }

    override suspend fun getComments(
        postId: Long,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostCommentBoard>> =
        apiCall("댓글을 불러오지 못했습니다.") {
            accessTokenManager.withAccessTokenIfLoggedIn { accessToken ->
                postApi.getComments(
                    accessToken = accessToken,
                    postId = postId,
                    cursor = cursor,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun getMyComments(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<MyCommentBoard>> =
        apiCall("내가 쓴 댓글을 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.getMyComments(
                    accessToken = accessToken,
                    cursor = cursor,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun getComment(postId: Long, commentId: Long): Result<PostCommentBoard> =
        apiCall("댓글을 불러오지 못했습니다.") {
            accessTokenManager.withAccessTokenIfLoggedIn { accessToken ->
                postApi.getComment(
                    accessToken = accessToken,
                    postId = postId,
                    commentId = commentId
                ).toDomainModel()
            }
        }

    override suspend fun createComment(
        postId: Long,
        comment: PostCommentCreateBoard
    ): Result<PostCommentBoard> =
        apiCall("댓글을 올리지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.createComment(
                    accessToken = accessToken,
                    postId = postId,
                    request = comment.toDataModel()
                ).toDomainModel()
            }
        }

    override suspend fun deleteComment(postId: Long, commentId: Long): Result<Unit> =
        apiCall("댓글을 지우지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.deleteComment(
                    accessToken = accessToken,
                    postId = postId,
                    commentId = commentId
                )
            }
        }

    override suspend fun sendThanks(postId: Long): Result<PostThanksBoard> =
        apiCall("덕분에 빠졌어요를 보내지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.sendThanks(accessToken, postId).toDomainModel()
            }
        }

    override suspend fun cancelThanks(postId: Long): Result<PostThanksBoard> =
        apiCall("덕분에 빠졌어요를 취소하지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.cancelThanks(accessToken, postId).toDomainModel()
            }
        }

    override suspend fun getThankedPosts(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>> =
        apiCall("덕분에 빠진 최애를 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.getThankedPosts(
                    accessToken = accessToken,
                    cursor = cursor,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun getBookmarkedPosts(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostBoard>> =
        apiCall("담아 둔 최애를 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.getBookmarkedPosts(
                    accessToken = accessToken,
                    cursor = cursor,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun addBookmark(postId: Long): Result<PostBookmarkBoard> =
        apiCall("소개 글을 담아 두지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.addBookmark(accessToken, postId).toDomainModel()
            }
        }

    override suspend fun removeBookmark(postId: Long): Result<PostBookmarkBoard> =
        apiCall("담아 두기를 취소하지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.removeBookmark(accessToken, postId).toDomainModel()
            }
        }

    override suspend fun getReactions(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<PostReactionBoard>> =
        apiCall("새 소식을 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.getReactions(
                    accessToken = accessToken,
                    cursor = cursor,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun getUnseenReactionCount(): Result<Int> =
        apiCall("새 소식 수를 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.getUnseenReactionCount(accessToken).count
            }
        }

    override suspend fun readReaction(reactionId: Long): Result<Unit> =
        apiCall("새 소식을 읽음으로 바꾸지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.readReaction(accessToken, reactionId)
            }
        }

    override suspend fun markReactionsSeen(): Result<Unit> =
        apiCall("새 소식을 확인으로 바꾸지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.markReactionsSeen(accessToken)
            }
        }

    override suspend fun getMyReports(
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<MyReportBoard>> =
        apiCall("내가 신고한 것을 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.getMyReports(
                    accessToken = accessToken,
                    cursor = cursor,
                    size = size
                ).toDomainModel()
            }
        }

    override suspend fun reportPost(postId: Long, report: PostReportCreateBoard): Result<Unit> =
        apiCall("소개 글을 신고하지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.reportPost(
                    accessToken = accessToken,
                    postId = postId,
                    request = report.toDataModel()
                )
            }
        }

    override suspend fun reportComment(
        postId: Long,
        commentId: Long,
        report: PostReportCreateBoard
    ): Result<Unit> =
        apiCall("댓글을 신고하지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                postApi.reportComment(
                    accessToken = accessToken,
                    postId = postId,
                    commentId = commentId,
                    request = report.toDataModel()
                )
            }
        }
}