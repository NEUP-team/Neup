package com.neup.data.feature.post.repository

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.respondJson
import com.neup.data.common.network.testHttpClient
import com.neup.data.feature.auth.api.AuthApi
import com.neup.data.feature.auth.local.clearLoginRecord
import com.neup.data.feature.auth.local.saveLoginRecord
import com.neup.data.feature.post.api.PostApi
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.post.model.MyReportBoard
import com.neup.domain.feature.post.model.PostCommentCreateBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.domain.feature.post.model.PostPageBoard
import com.neup.domain.feature.post.model.PostReportCreateBoard
import com.neup.domain.feature.post.model.PostWriteBoard
import com.neup.domain.feature.post.usecase.DeleteCommentUseCase
import com.neup.domain.feature.post.usecase.DeletePostUseCase
import com.neup.domain.feature.post.usecase.GetCommentUseCase
import com.neup.domain.feature.post.usecase.GetCommentsUseCase
import com.neup.domain.feature.post.usecase.GetPostDetailUseCase
import com.neup.domain.feature.post.usecase.GetRelatedPostsUseCase
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val REFRESH_PATH = "/api/v1/auth/refresh"
private const val EMPTY_PAGE_JSON =
    """{"items":[],"page":1,"totalPages":0,"totalCount":0}"""
private const val POST_JSON = """
    {
        "id": 1,
        "author": {"id": 2, "nickname": "모카"},
        "subjectName": "뜨개질",
        "category": "HOBBY",
        "reason": "좋아요.",
        "hooks": ["COMFORT"],
        "thanksCount": 3,
        "commentCount": 4,
        "isThanked": true,
        "isBookmarked": false,
        "isHidden": false,
        "createdAt": "2026-12-29T00:00:00Z",
        "newField": "새 값"
    }
"""

class PostRepositoryImplTest {
    private var refreshStatus = HttpStatusCode.OK
    private var responseStatus = HttpStatusCode.OK
    private var responseContent = "{}"
    private val requests = mutableListOf<String>()
    private val authorizations = mutableListOf<String?>()
    private val bodies = mutableListOf<String>()
    private val postWrite = PostWriteBoard(
        subjectName = "뜨개질",
        category = "HOBBY",
        reason = "좋아요.",
        guides = listOf(
            PostGuideBoard(order = 2, kind = "LINK", title = "둘째", url = "https://b.com"),
            PostGuideBoard(order = 1, kind = "VIDEO", title = "첫째", url = "https://a.com")
        ),
        nextStep = null,
        hooks = listOf("COMFORT")
    )

    @BeforeTest
    fun setUp() = clearLoginRecord()

    @AfterTest
    fun tearDown() = clearLoginRecord()

    @Test
    fun `로그인해야 하는 요청은 정해진 주소로 토큰과 함께 보낸다`() = runTest {
        val repository = createRepository()
        val report = PostReportCreateBoard(reason = "SPAM", detail = null)
        val comment = PostCommentCreateBoard(content = "좋아요")
        val calls = listOf<Pair<String, suspend () -> Result<*>>>(
            "GET /api/v1/users/me/posts?size=24" to { repository.getMyPosts(null, 24) },
            "GET /api/v1/users/me/posts?cursor=5&size=24" to { repository.getMyPosts("5", 24) },
            "GET /api/v1/users/me/stats" to { repository.getMyStats() },
            "POST /api/v1/posts" to { repository.createPost(postWrite) },
            "PUT /api/v1/posts/7" to { repository.updatePost(7L, postWrite) },
            "DELETE /api/v1/posts/7" to { repository.deletePost(7L) },
            "GET /api/v1/users/me/comments?size=20" to { repository.getMyComments(null, 20) },
            "GET /api/v1/users/me/comments?cursor=5&size=20" to {
                repository.getMyComments("5", 20)
            },
            "POST /api/v1/posts/7/comments" to { repository.createComment(7L, comment) },
            "DELETE /api/v1/posts/7/comments/9" to {
                repository.deleteComment(postId = 7L, commentId = 9L)
            },
            "POST /api/v1/posts/7/thanks" to { repository.sendThanks(7L) },
            "DELETE /api/v1/posts/7/thanks" to { repository.cancelThanks(7L) },
            "GET /api/v1/users/me/thanks?cursor=5&size=24" to {
                repository.getThankedPosts("5", 24)
            },
            "GET /api/v1/users/me/bookmarks?cursor=5&size=24" to {
                repository.getBookmarkedPosts("5", 24)
            },
            "POST /api/v1/posts/7/bookmarks" to { repository.addBookmark(7L) },
            "DELETE /api/v1/posts/7/bookmarks" to { repository.removeBookmark(7L) },
            "GET /api/v1/users/me/reactions?cursor=5&size=20" to {
                repository.getReactions("5", 20)
            },
            "GET /api/v1/users/me/reactions/unseen-count" to {
                repository.getUnseenReactionCount()
            },
            "POST /api/v1/users/me/reactions/9/read" to { repository.readReaction(9L) },
            "POST /api/v1/users/me/reactions/seen" to { repository.markReactionsSeen() },
            "GET /api/v1/users/me/reports?size=20" to { repository.getMyReports(null, 20) },
            "GET /api/v1/users/me/reports?cursor=5&size=20" to {
                repository.getMyReports("5", 20)
            },
            "POST /api/v1/posts/7/reports" to { repository.reportPost(7L, report) },
            "POST /api/v1/posts/7/comments/9/reports" to {
                repository.reportComment(postId = 7L, commentId = 9L, report = report)
            }
        )

        calls.forEach { (_, call) -> call() }

        assertEquals(calls.map { (request, _) -> request }, requests)
        assertTrue(authorizations.all { it == "Bearer token" })
    }

    @Test
    fun `누구나 보는 요청은 로그인했을 때만 토큰을 보낸다`() = runTest {
        val loggedOutRepository = createRepository()
        loggedOutRepository.getPostDetail(7L)
        saveLoginRecord()
        val loggedInRepository = createRepository()

        loggedInRepository.getPostDetail(7L)
        loggedInRepository.getRelatedPosts(postId = 7L, cursor = "5", size = 24)
        loggedInRepository.getComments(postId = 7L, cursor = null, size = 20)
        loggedInRepository.getComment(postId = 7L, commentId = 9L)

        assertEquals(
            listOf(null) + List(4) { "Bearer token" },
            authorizations.toList()
        )
        assertEquals(
            listOf(
                "GET /api/v1/posts/7",
                "GET /api/v1/posts/7",
                "GET /api/v1/posts/7/related-posts?cursor=5&size=24",
                "GET /api/v1/posts/7/comments?size=20",
                "GET /api/v1/posts/7/comments/9"
            ),
            requests
        )
    }

    @Test
    fun `로그인했으면 내 반응이 보이게 토큰과 함께 목록을 부른다`() = runTest {
        saveLoginRecord()

        createRepository().getPostList()

        assertEquals(listOf<String?>("Bearer token"), authorizations)
    }

    @Test
    fun `로그인하지 않았으면 토큰 없이 목록을 부른다`() = runTest {
        createRepository().getPostList()

        assertEquals(listOf<String?>(null), authorizations)
    }

    @Test
    fun `로그인이 만료돼도 목록은 열린다`() = runTest {
        saveLoginRecord()
        refreshStatus = HttpStatusCode.Unauthorized
        responseContent = EMPTY_PAGE_JSON

        assertTrue(createRepository().getPostList().isSuccess)
        assertEquals(listOf<String?>(null), authorizations)
    }

    @Test
    fun `목록은 고른 조건만 주소에 넣고 응답을 그대로 읽는다`() = runTest {
        responseContent = """{"items":[$POST_JSON],"page":2,"totalPages":3,"totalCount":50}"""

        val page = createRepository().getPosts(
            category = "HOBBY",
            hooks = emptyList(),
            keyword = "뜨개",
            page = 2,
            size = 24
        ).getOrThrow()

        assertEquals(
            listOf("GET /api/v1/posts?category=HOBBY&keyword=%EB%9C%A8%EA%B0%9C&page=2&size=24"),
            requests
        )
        assertEquals(listOf(1L), page.items.map { it.id })
        assertEquals(2, page.page)
        assertEquals(3, page.totalPages)
        assertEquals(50, page.totalCount)
    }

    @Test
    fun `글을 올릴 때 자료는 순서대로 보내고 없는 값은 보내지 않는다`() = runTest {
        createRepository().createPost(postWrite)

        assertEquals(
            """{"subjectName":"뜨개질","category":"HOBBY","reason":"좋아요.",""" +
                """"guides":[{"kind":"VIDEO","title":"첫째","url":"https://a.com"},""" +
                """{"kind":"LINK","title":"둘째","url":"https://b.com"}],"hooks":["COMFORT"]}""",
            bodies.single()
        )
    }

    @Test
    fun `자료가 없는 글과 모르는 값이 섞인 응답도 읽는다`() = runTest {
        responseContent = """{"items":[$POST_JSON],"nextCursor":"1"}"""

        val page = createRepository().getMyPosts(cursor = null, size = 24).getOrThrow()

        val post = page.items.single()
        assertEquals("1", page.nextCursor)
        assertEquals("모카", post.author.nickname)
        assertEquals(3, post.thanksCount)
        assertEquals(4, post.commentCount)
        assertTrue(post.isThanked)
        assertNull(post.firstGuide)
    }

    @Test
    fun `꼭 있어야 하는 값이 빠진 응답은 실패로 돌려준다`() = runTest {
        responseContent = """{"items":[{"id":1}],"nextCursor":null}"""

        val result = createRepository().getMyPosts(cursor = null, size = 24)

        assertTrue(result.isFailure)
    }

    @Test
    fun `내가 쓴 댓글은 숨겨진 것까지 읽는다`() = runTest {
        val post = """"postId":7,"subjectName":"러닝","category":"HOBBY""""
        val createdAt = """"createdAt":"2026-12-30T00:00:00Z""""
        responseContent =
            """{"items":[{"id":2,$post,"content":"첫째","isHidden":false,$createdAt},""" +
                """{"id":1,$post,"content":"둘째","isHidden":true,$createdAt}],"nextCursor":"1"}"""

        val page = createRepository().getMyComments(cursor = null, size = 20).getOrThrow()

        val hiddenComment = page.items.last()
        assertEquals("1", page.nextCursor)
        assertEquals(listOf(2L, 1L), page.items.map { it.id })
        assertEquals(listOf(false, true), page.items.map { it.isHidden })
        assertEquals(7L, hiddenComment.postId)
        assertEquals("러닝", hiddenComment.subjectName)
        assertEquals("둘째", hiddenComment.content)
    }

    @Test
    fun `내가 한 신고는 처리 결과와 볼 수 없어 비어 있는 값까지 읽는다`() = runTest {
        val createdAt = """"createdAt":"2027-01-02T04:00:00Z""""
        val decidedAt = """"decidedAt":"2027-01-02T05:00:00Z""""
        responseContent =
            """{"items":[{"id":2,"targetType":"COMMENT","postId":7,"commentId":9,""" +
                """"subjectName":"러닝","content":"왜 해요?","reason":"ABUSE","detail":"자세히",""" +
                """"status":"KEPT","isPostVisible":true,$createdAt,$decidedAt},""" +
                """{"id":1,"targetType":"POST","postId":6,"commentId":null,""" +
                """"subjectName":null,"content":null,"reason":"SPAM","detail":null,""" +
                """"status":"WAITING","isPostVisible":false,$createdAt,"decidedAt":null}],""" +
                """"nextCursor":"1"}"""

        val page = createRepository().getMyReports(cursor = null, size = 20).getOrThrow()

        val commentReport = MyReportBoard(
            id = 2L,
            targetType = "COMMENT",
            postId = 7L,
            commentId = 9L,
            subjectName = "러닝",
            content = "왜 해요?",
            reason = "ABUSE",
            detail = "자세히",
            status = "KEPT",
            isPostVisible = true,
            createdAt = "2027-01-02T04:00:00Z",
            decidedAt = "2027-01-02T05:00:00Z"
        )
        val postReport = MyReportBoard(
            id = 1L,
            targetType = "POST",
            postId = 6L,
            commentId = null,
            subjectName = null,
            content = null,
            reason = "SPAM",
            detail = null,
            status = "WAITING",
            isPostVisible = false,
            createdAt = "2027-01-02T04:00:00Z",
            decidedAt = null
        )
        assertEquals(listOf(commentReport, postReport), page.items)
        assertEquals("1", page.nextCursor)
    }

    @Test
    fun `덕분에 빠진 글과 내가 쓴 댓글의 개수는 서버가 주면 읽고 주지 않으면 비워 둔다`() = runTest {
        val repository = createRepository()

        responseContent = """{"postCount":1,"thanksCount":2,"thankedPostCount":3,""" +
            """"bookmarkCount":4,"commentCount":5,"topHooks":[]}"""
        val stats = repository.getMyStats().getOrThrow()
        responseContent =
            """{"postCount":1,"thanksCount":2,"bookmarkCount":4,"topHooks":[]}"""
        val oldStats = repository.getMyStats().getOrThrow()

        assertEquals(3, stats.thankedPostCount)
        assertNull(oldStats.thankedPostCount)
        assertEquals(5, stats.commentCount)
        assertNull(oldStats.commentCount)
    }

    @Test
    fun `새 소식의 어긴 규칙을 읽고 null이면 없는 것으로 본다`() = runTest {
        val author = """{"id":2,"nickname":"서리"}"""
        val reaction = """"type":"WARNED","postId":7,"subjectName":"러닝","author":$author,""" +
            """"content":null,"isRead":false,"createdAt":"2026-12-30T00:00:00Z""""
        responseContent = """{"items":[{"id":2,$reaction,"violatedRule":"SPAM"},""" +
            """{"id":1,$reaction,"violatedRule":null}],"nextCursor":null}"""

        val reactions = createRepository().getReactions(null, 20).getOrThrow()

        assertEquals(listOf("SPAM", null), reactions.items.map { it.violatedRule })
    }

    @Test
    fun `이미 없는 글을 지우면 성공으로 본다`() = runTest {
        respondError(code = "POST_NOT_FOUND")

        assertEquals(Result.success(Unit), DeletePostUseCase(createRepository())(7L))
    }

    @Test
    fun `이미 없는 댓글을 지우면 없는 댓글이라는 실패로 알려 준다`() = runTest {
        respondError(code = "COMMENT_NOT_FOUND")

        val deleteResult = DeleteCommentUseCase(createRepository())(postId = 7L, commentId = 9L)

        val error = assertIs<ApiErrorException>(deleteResult.exceptionOrNull())
        assertEquals("COMMENT_NOT_FOUND", error.code)
    }

    @Test
    fun `없는 글을 열면 실패가 아니라 없음으로 돌려준다`() = runTest {
        val repository = createRepository()
        respondError(code = "POST_NOT_FOUND")

        assertEquals(Result.success(null), GetPostDetailUseCase(repository)(7L))
        assertEquals(Result.success(null), GetCommentsUseCase(repository)(7L))
        assertEquals(Result.success(null), GetRelatedPostsUseCase(repository)(7L))
        assertEquals(
            Result.success(null),
            GetCommentUseCase(repository)(postId = 7L, commentId = 9L)
        )
    }

    @Test
    fun `볼 수 없는 댓글을 열면 실패가 아니라 없음으로 돌려준다`() = runTest {
        val repository = createRepository()
        respondError(code = "COMMENT_NOT_FOUND")

        assertEquals(
            Result.success(null),
            GetCommentUseCase(repository)(postId = 7L, commentId = 9L)
        )
    }

    @Test
    fun `댓글 하나를 읽는다`() = runTest {
        responseContent = """
            {
                "id": 9,
                "author": {"id": 2, "nickname": "모카"},
                "content": "저도 빠졌어요.",
                "isPostAuthor": false,
                "hasSentThanks": true,
                "isMine": true,
                "createdAt": "2026-12-29T00:00:00Z"
            }
        """

        val comment = createRepository().getComment(postId = 7L, commentId = 9L).getOrThrow()

        assertEquals(9L, comment.id)
        assertEquals("모카", comment.author.nickname)
        assertEquals("저도 빠졌어요.", comment.content)
        assertTrue(comment.hasSentThanks)
        assertTrue(comment.isMine)
    }

    @Test
    fun `다른 오류는 없음으로 바꾸지 않는다`() = runTest {
        val repository = createRepository()
        respondError(code = "INTERNAL_ERROR", status = HttpStatusCode.InternalServerError)

        val results = listOf(
            GetPostDetailUseCase(repository)(7L),
            GetCommentsUseCase(repository)(7L),
            GetCommentUseCase(repository)(postId = 7L, commentId = 9L),
            GetRelatedPostsUseCase(repository)(7L),
            DeletePostUseCase(repository)(7L)
        )

        results.forEach { result ->
            val error = assertIs<ApiErrorException>(result.exceptionOrNull())
            assertEquals("INTERNAL_ERROR", error.code)
        }
    }

    @Test
    fun `고른 포인트마다 hook을 되풀이해 보낸다`() = runTest {
        responseContent = EMPTY_PAGE_JSON
        val repository = createRepository()

        repository.getPosts(
            category = null,
            hooks = listOf("COMFORT"),
            keyword = null,
            page = 1,
            size = 24
        )
        repository.getPosts(
            category = "HOBBY",
            hooks = listOf("CUTENESS", "COMFORT"),
            keyword = "뜨개",
            page = 2,
            size = 24
        )

        assertEquals(
            listOf(
                "GET /api/v1/posts?hook=COMFORT&page=1&size=24",
                "GET /api/v1/posts?category=HOBBY&hook=CUTENESS&hook=COMFORT" +
                    "&keyword=%EB%9C%A8%EA%B0%9C&page=2&size=24"
            ),
            requests
        )
    }

    private suspend fun PostRepositoryImpl.getPostList(): Result<PostPageBoard> = getPosts(
        category = null,
        hooks = emptyList(),
        keyword = null,
        page = 1,
        size = 24
    )

    private fun respondError(code: String, status: HttpStatusCode = HttpStatusCode.NotFound) {
        responseContent = """{"code":"$code","message":"실패"}"""
        responseStatus = status
    }

    private fun TestScope.createRepository(): PostRepositoryImpl {
        val httpClient = testHttpClient { request ->
            if (request.url.encodedPath == REFRESH_PATH) {
                respondJson(
                    content = """{"accessToken":"token","expiresAt":""}""",
                    status = refreshStatus
                )
            } else {
                requests += "${request.method.value} ${request.url.encodedPathAndQuery}"
                authorizations += request.headers[HttpHeaders.Authorization]
                bodies += request.body.toByteArray().decodeToString()
                respondJson(content = responseContent, status = responseStatus)
            }
        }
        val accessTokenManager = AccessTokenManager(
            authApi = AuthApi(httpClient),
            onLoginExpired = {},
            onConsentRequired = {},
            onAccountSuspended = {}
        )

        return PostRepositoryImpl(
            postApi = PostApi(httpClient),
            accessTokenManager = accessTokenManager
        )
    }
}