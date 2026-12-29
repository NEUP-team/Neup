package com.neup.presentation.ui.reaction

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.reaction.model.ReactionMutation
import com.neup.presentation.ui.reaction.model.ReactionUiAction
import com.neup.presentation.ui.reaction.model.ReactionUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReactionReducerTest {
    private val reaction = DummyData.dummyReactions.items.first().copy(
        id = 4L,
        postId = 7L,
        isRead = false
    )
    private val otherReaction = reaction.copy(id = 3L, postId = 8L)
    private val loadedState = ReactionUiState(
        loadState = LoadState.Loaded(
            CursorPageUiModel(items = listOf(reaction, otherReaction), nextCursor = "3")
        )
    )

    @Test
    fun `처음 불러오면 목록을 보여 주고 실패하면 실패로 바꾼다`() {
        val reactions = CursorPageUiModel(
            items = listOf(reaction, otherReaction),
            nextCursor = "3"
        )

        val firstState = reduce(ReactionUiState(), ReactionMutation.ReactionsLoaded(reactions))
        val failedState = reduce(ReactionUiState(), ReactionMutation.ReactionsLoadFailed)

        assertEquals(loadedState, firstState)
        assertEquals(LoadState.Failed, failedState.loadState)
    }

    @Test
    fun `다음 목록은 겹치는 것을 빼고 뒤에 붙인다`() {
        val nextReaction = reaction.copy(id = 2L)
        val nextReactions = CursorPageUiModel(
            items = listOf(otherReaction, nextReaction),
            nextCursor = null
        )
        val loadingState = reduce(loadedState, ReactionUiAction.EndReach)

        val nextState = reduce(loadingState, ReactionMutation.NextReactionsLoaded(nextReactions))

        assertFalse(nextState.isListLoading)
        assertEquals(
            listOf(reaction, otherReaction, nextReaction),
            nextState.loadState.loadedValue?.items
        )
    }

    @Test
    fun `부르는 중이거나 마지막이거나 아직 불러오지 않았으면 더 부르지 않는다`() {
        val lastPage = CursorPageUiModel(items = listOf(reaction), nextCursor = null)
        val states = listOf(
            loadedState.copy(isListLoading = true),
            ReactionUiState(loadState = LoadState.Loaded(lastPage)),
            ReactionUiState()
        )

        states.forEach { state ->
            assertEquals(state, reduce(state, ReactionUiAction.EndReach))
            assertEquals(state, reduce(state, ReactionUiAction.LoadMoreClick))
        }
    }

    @Test
    fun `더 보기를 누르면 실패 표시를 지우고 다시 부른다`() {
        val failedState = loadedState.copy(isListLoadFailed = true)

        val retryingState = reduce(failedState, ReactionUiAction.LoadMoreClick)

        assertTrue(retryingState.isListLoading)
        assertFalse(retryingState.isListLoadFailed)
    }

    @Test
    fun `글 이름을 고치면 그 글의 새 소식 이름이 모두 바뀐다`() {
        val sameReaction = reaction.copy(id = 2L)
        val reactions = CursorPageUiModel(
            items = listOf(reaction, otherReaction, sameReaction),
            nextCursor = null
        )
        val state = ReactionUiState(loadState = LoadState.Loaded(reactions))
        val mutation = ReactionMutation.PostUpdated(postId = 7L, subjectName = "고친 이름")

        val updatedState = reduce(state, mutation)

        assertEquals(
            listOf(
                reaction.copy(subjectName = "고친 이름"),
                otherReaction,
                sameReaction.copy(subjectName = "고친 이름")
            ),
            updatedState.loadState.loadedValue?.items
        )
    }

    @Test
    fun `불러오기 전에 온 변화는 버린다`() {
        val postUpdated = ReactionMutation.PostUpdated(postId = 7L, subjectName = "고친 이름")

        assertEquals(ReactionUiState(), reduce(ReactionUiState(), postUpdated))
        assertEquals(ReactionUiState(), reduce(ReactionUiState(), ReactionMutation.PostDeleted(7L)))
    }

    @Test
    fun `누른 새 소식만 읽음으로 바꾼다`() {
        val action = ReactionUiAction.ReactionClick(reactionId = reaction.id, postId = 7L)

        val reactions = reduce(loadedState, action).loadState.loadedValue?.items

        assertEquals(listOf(reaction.copy(isRead = true), otherReaction), reactions)
    }

    @Test
    fun `이어서 불러오지 못하면 자동으로 다시 부르지 않고 더 보기로만 부른다`() {
        val loadingState = reduce(loadedState, ReactionUiAction.EndReach)
        val failedState = reduce(loadingState, ReactionMutation.NextReactionsLoadFailed)

        assertTrue(loadingState.isListLoading)
        assertFalse(reduce(failedState, ReactionUiAction.EndReach).isListLoading)
        assertTrue(reduce(failedState, ReactionUiAction.LoadMoreClick).isListLoading)
    }

    @Test
    fun `지운 글의 새 소식은 목록에서 빠진다`() {
        val deletedState = reduce(loadedState, ReactionMutation.PostDeleted(postId = 7L))

        assertEquals(listOf(otherReaction), deletedState.loadState.loadedValue?.items)
    }
}