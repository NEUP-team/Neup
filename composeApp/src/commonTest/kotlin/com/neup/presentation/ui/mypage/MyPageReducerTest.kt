package com.neup.presentation.ui.mypage

import com.neup.presentation.model.LoginState
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.postdetail.model.toPostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.model.MyPageData
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageStatsUiModel
import com.neup.presentation.ui.mypage.model.MyPageUiState
import kotlin.test.Test
import kotlin.test.assertEquals

class MyPageReducerTest {
    private val post = DummyData.dummyMyPosts.first().copy(id = 1L, thanksCount = 5)
    private val otherPost = post.copy(id = 2L, thanksCount = 2)
    private val thankedPost = DummyData.dummyPosts.first().copy(id = 11L)
    private val otherThankedPost = thankedPost.copy(id = 12L)
    private val stats = MyPageStatsUiModel(
        postCount = 4,
        thanksCount = 20,
        thankedPostCount = 2,
        bookmarkCount = 1,
        commentCount = 3
    )
    private val data = MyPageData(
        stats = stats,
        thankedPosts = CursorPageUiModel(
            items = listOf(thankedPost, otherThankedPost),
            nextCursor = null
        ),
        posts = CursorPageUiModel(items = listOf(post, otherPost), nextCursor = "2")
    )
    private val loadedState = MyPageUiState(loadState = LoadState.Loaded(data))

    @Test
    fun `불러오기 전에는 비어 있고 불러오면 세 개까지만 미리 보여 준다`() {
        val posts = listOf(1L, 2L, 3L, 4L).map { id -> post.copy(id = id) }
        val longData = data.copy(posts = CursorPageUiModel(items = posts, nextCursor = null))

        val longState = reduce(MyPageUiState(), MyPageMutation.MyPageLoaded(longData))

        assertEquals(emptyList(), MyPageUiState().posts)
        assertEquals(emptyList(), MyPageUiState().thankedPosts)
        assertEquals(posts.take(3), longState.posts)
    }

    @Test
    fun `불러오지 못하면 실패로 바꾼다`() {
        val failedState = reduce(MyPageUiState(), MyPageMutation.MyPageLoadFailed)

        assertEquals(LoadState.Failed, failedState.loadState)
    }

    @Test
    fun `로그인 상태가 바뀌면 불러온 값은 그대로 두고 로그인 상태만 바꾼다`() {
        val loginState = LoginState.LoggedIn(
            userId = 1L,
            nickname = "새 이름",
            isNicknameConfirmed = true
        )

        val changedState = reduce(loadedState, MyPageMutation.LoginStateChanged(loginState))

        assertEquals(loadedState.copy(loginState = loginState), changedState)
    }

    @Test
    fun `덕분에 빠졌어요를 누른 글은 맨 앞에 넣고 전체 개수를 더한다`() {
        val post = DummyData.dummyPostDetail.copy(id = 13L, isThanked = true)

        val toggledState = reduce(loadedState, MyPageMutation.ThanksToggled(post))

        assertEquals(
            listOf(post.toPostUiModel(), thankedPost, otherThankedPost),
            toggledState.thankedPosts
        )
        assertEquals(
            stats.copy(thankedPostCount = 3),
            toggledState.loadState.loadedValue?.stats
        )
    }

    @Test
    fun `덕분에 빠졌어요를 취소한 글은 빼고 전체 개수를 줄인다`() {
        val post = DummyData.dummyPostDetail.copy(id = thankedPost.id, isThanked = false)

        val toggledState = reduce(loadedState, MyPageMutation.ThanksToggled(post))

        assertEquals(listOf(otherThankedPost), toggledState.thankedPosts)
        assertEquals(
            stats.copy(thankedPostCount = 1),
            toggledState.loadState.loadedValue?.stats
        )
    }

    @Test
    fun `서버가 전체 개수를 주지 않았으면 목록만 바꾸고 개수는 비워 둔다`() {
        val unknownStats = stats.copy(thankedPostCount = null)
        val state = MyPageUiState(loadState = LoadState.Loaded(data.copy(stats = unknownStats)))
        val post = DummyData.dummyPostDetail.copy(id = 13L, isThanked = true)

        val toggledState = reduce(state, MyPageMutation.ThanksToggled(post))

        assertEquals(3, toggledState.thankedPosts.size)
        assertEquals(unknownStats, toggledState.loadState.loadedValue?.stats)
    }

    @Test
    fun `담아 두거나 취소하면 담아 둔 개수만 바뀐다`() {
        val addedState = reduce(loadedState, MyPageMutation.BookmarkChanged(isBookmarked = true))
        val canceledState = reduce(addedState, MyPageMutation.BookmarkChanged(isBookmarked = false))

        assertEquals(
            data.copy(stats = stats.copy(bookmarkCount = 2)),
            addedState.loadState.loadedValue
        )
        assertEquals(loadedState, canceledState)
    }

    @Test
    fun `글을 고치면 그 글의 이름만 바뀐다`() {
        val postDetail = DummyData.dummyPostDetail.copy(id = post.id, subjectName = "고친 이름")

        val updatedState = reduce(loadedState, MyPageMutation.PostUpdated(postDetail))

        assertEquals(listOf(post.copy(subjectName = "고친 이름"), otherPost), updatedState.posts)
    }

    @Test
    fun `글을 지우면 글 수와 그 글이 받은 덕분에 수를 뺀다`() {
        val mutation = MyPageMutation.PostDeleted(postId = post.id, thanksCount = 99)

        val deletedData = reduce(loadedState, mutation).loadState.loadedValue

        assertEquals(listOf(otherPost), deletedData?.posts?.items)
        assertEquals(stats.copy(postCount = 3, thanksCount = 15), deletedData?.stats)
    }

    @Test
    fun `목록에 아직 없는 글을 지워도 받은 덕분에 수를 뺀다`() {
        val mutation = MyPageMutation.PostDeleted(postId = 50L, thanksCount = 3)

        val deletedData = reduce(loadedState, mutation).loadState.loadedValue

        assertEquals(data.posts, deletedData?.posts)
        assertEquals(stats.copy(postCount = 3, thanksCount = 17), deletedData?.stats)
    }

    @Test
    fun `개수를 다시 받으면 개수만 바꾼다`() {
        val newStats = stats.copy(postCount = 3, thanksCount = 15, commentCount = 1)

        val reloadedState = reduce(loadedState, MyPageMutation.MyStatsLoaded(newStats))

        assertEquals(data.copy(stats = newStats), reloadedState.loadState.loadedValue)
    }

    @Test
    fun `댓글을 쓰거나 지우면 내가 쓴 댓글 수만 바뀐다`() {
        val createdState = reduce(loadedState, MyPageMutation.MyCommentCreated)
        val deletedState = reduce(loadedState, MyPageMutation.MyCommentDeleted)

        assertEquals(
            data.copy(stats = stats.copy(commentCount = 4)),
            createdState.loadState.loadedValue
        )
        assertEquals(
            data.copy(stats = stats.copy(commentCount = 2)),
            deletedState.loadState.loadedValue
        )
    }

    @Test
    fun `서버가 댓글 수를 주지 않았으면 댓글을 쓰거나 지워도 비워 둔다`() {
        val unknownData = data.copy(stats = stats.copy(commentCount = null))
        val unknownState = MyPageUiState(loadState = LoadState.Loaded(unknownData))
        val mutations = listOf(MyPageMutation.MyCommentCreated, MyPageMutation.MyCommentDeleted)

        mutations.forEach { mutation ->
            assertEquals(unknownState, reduce(unknownState, mutation))
        }
    }

    @Test
    fun `불러오기 전에 온 변화는 버린다`() {
        val mutations = listOf(
            MyPageMutation.MyStatsLoaded(stats),
            MyPageMutation.ThanksToggled(DummyData.dummyPostDetail),
            MyPageMutation.BookmarkChanged(isBookmarked = true),
            MyPageMutation.PostUpdated(DummyData.dummyPostDetail),
            MyPageMutation.PostDeleted(postId = 1L, thanksCount = 1),
            MyPageMutation.MyCommentCreated,
            MyPageMutation.MyCommentDeleted
        )

        mutations.forEach { mutation ->
            assertEquals(MyPageUiState(), reduce(MyPageUiState(), mutation))
        }
    }
}