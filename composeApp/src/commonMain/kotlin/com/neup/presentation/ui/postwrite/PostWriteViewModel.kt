package com.neup.presentation.ui.postwrite

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.post.model.PostWriteBoard
import com.neup.domain.feature.post.usecase.CreatePostUseCase
import com.neup.domain.feature.post.usecase.GetPostDetailUseCase
import com.neup.domain.feature.post.usecase.UpdatePostUseCase
import com.neup.domain.feature.user.usecase.GetMySanctionUseCase
import com.neup.presentation.LoginGuide
import com.neup.presentation.LoginSession
import com.neup.presentation.RestrictionGuide
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.model.LoginState
import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.model.RestrictionType
import com.neup.presentation.model.toRestrictionNotice
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.PostErrorCode
import com.neup.presentation.ui.feed.postdetail.model.toUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.postwrite.model.PostWriteFormFieldState
import com.neup.presentation.ui.postwrite.model.PostWriteInputUiModel
import com.neup.presentation.ui.postwrite.model.PostWriteMode
import com.neup.presentation.ui.postwrite.model.PostWriteMutation
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiEvent
import com.neup.presentation.ui.postwrite.model.PostWriteUiState
import com.neup.presentation.ui.postwrite.model.toBoard
import com.neup.presentation.ui.postwrite.model.toPostWriteInputUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

class PostWriteViewModel(
    mode: PostWriteMode,
    savedStateHandle: SavedStateHandle,
    private val getPostDetailUseCase: GetPostDetailUseCase,
    private val createPostUseCase: CreatePostUseCase,
    private val updatePostUseCase: UpdatePostUseCase,
    private val getMySanctionUseCase: GetMySanctionUseCase,
    private val loginSession: LoginSession,
    private val loginGuide: LoginGuide,
    private val restrictionGuide: RestrictionGuide,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val editPostId: Long? = when (mode) {
        PostWriteMode.WRITE -> null
        PostWriteMode.EDIT -> savedStateHandle.toRoute<AppRoute.PostEdit>().postId
    }

    private val _uiState = MutableStateFlow(
        when (mode) {
            PostWriteMode.WRITE -> PostWriteUiState()
            PostWriteMode.EDIT -> PostWriteUiState(mode = mode, loadState = LoadState.Loading)
        }
    )
    val uiState: StateFlow<PostWriteUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PostWriteUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PostWriteUiEvent> = _uiEvent.receiveAsFlow()

    val formFieldState = PostWriteFormFieldState(guideCount = _uiState.value.guideFormats.size)

    init {
        observeForm()
        observeLoginState()
        trackPostWriteOpen()
        fetchWriteSuspension()
        fetchPost()
    }

    fun onAction(action: PostWriteUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: PostWriteUiState, action: PostWriteUiAction) {
        when (action) {
            is PostWriteUiAction.StateOnly -> Unit

            PostWriteUiAction.SubmitClick -> submitPost(state)

            PostWriteUiAction.FeedClick -> sendEvent(PostWriteUiEvent.NavigateToFeed)

            PostWriteUiAction.LeaveConfirm -> sendEvent(PostWriteUiEvent.ProceedLeave)

            PostWriteUiAction.LeaveDismiss -> sendEvent(PostWriteUiEvent.CancelLeave)
        }
    }

    private fun sendEvent(event: PostWriteUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeForm() {
        viewModelScope.launch {
            snapshotFlow { formFieldState.toSummary() }
                .collect { form ->
                    val mutation = PostWriteMutation.FormEdited(form)
                    _uiState.update { reduce(it, mutation) }
                }
        }
    }

    private fun observeLoginState() {
        viewModelScope.launch {
            loginSession.loginState.collect { loginState ->
                _uiState.update { reduce(it, PostWriteMutation.LoginStateChanged(loginState)) }
            }
        }
    }

    private fun fetchWriteSuspension() {
        viewModelScope.launch {
            loginSession.loginState.first { loginState -> loginState is LoginState.LoggedIn }
            getMySanctionUseCase()
                .onSuccess { sanction ->
                    val notice = sanction.toRestrictionNotice(Clock.System.now())
                    if (notice.type == RestrictionType.WRITE_SUSPENDED) {
                        restrictionGuide.show(notice)
                    }
                }
        }
    }

    private fun fetchPost() {
        val postId = editPostId ?: return

        viewModelScope.launch {
            getPostDetailUseCase(postId)
                .onSuccess { postDetail ->
                    if (postDetail == null || !postDetail.isMine) {
                        _uiState.update { reduce(it, PostWriteMutation.PostNotFound) }
                        return@onSuccess
                    }

                    val input = postDetail.toPostWriteInputUiModel()
                    fillForm(input)
                    val mutation = PostWriteMutation.PostLoaded(
                        input = input,
                        form = formFieldState.toSummary()
                    )
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, PostWriteMutation.PostLoadFailed) }
                    sendEvent(PostWriteUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun trackPostWriteOpen() {
        if (editPostId == null) trackEvent(AnalyticsEvent.PostWriteOpen)
    }

    private fun fillForm(input: PostWriteInputUiModel) {
        formFieldState.subjectName.setTextAndPlaceCursorAtEnd(input.subjectName)
        formFieldState.reason.setTextAndPlaceCursorAtEnd(input.reason)
        formFieldState.guides.zip(input.guides).forEach { (fieldState, guide) ->
            fieldState.title.setTextAndPlaceCursorAtEnd(guide.title)
            fieldState.url.setTextAndPlaceCursorAtEnd(guide.url)
        }
        formFieldState.nextStep.setTextAndPlaceCursorAtEnd(input.nextStep)
    }

    private fun submitPost(state: PostWriteUiState) {
        if (!state.isSubmittable) return

        val category = state.category ?: return
        val guides = formFieldState.guides
            .zip(state.guideFormats)
            .filter { (fieldState, _) -> fieldState.toSummary().isComplete }
            .mapIndexed { index, (fieldState, format) ->
                val order = index + 1
                fieldState.toBoard(order, format)
            }
        val nextStep = formFieldState.nextStep.text.toString().trim()
        val post = PostWriteBoard(
            subjectName = formFieldState.subjectName.text.toString().trim(),
            category = category.name,
            reason = formFieldState.reason.text.toString().trim(),
            guides = guides,
            nextStep = nextStep.ifEmpty { null },
            hooks = state.hooks.map { hook -> hook.name }
        )
        val postId = editPostId

        if (postId == null) createPost(post) else updatePost(postId, post)
    }

    private fun createPost(post: PostWriteBoard) {
        viewModelScope.launch {
            createPostUseCase(post)
                .onSuccess { createdPost ->
                    val event = AnalyticsEvent.PostCreate(
                        postId = createdPost.id,
                        category = post.category,
                        guideCount = post.guides.size
                    )
                    trackEvent(event)
                    sendEvent(PostWriteUiEvent.NavigateToPostDetail(createdPost.id))
                }
                .onFailure { exception ->
                    handleSubmitFailure(exception, PostWriteUiEvent.ShowSubmitFailedSnackbar)
                }
        }
    }

    private fun updatePost(postId: Long, post: PostWriteBoard) {
        viewModelScope.launch {
            updatePostUseCase(postId, post)
                .onSuccess { postDetail ->
                    val postDetailUiModel = postDetail.toUiModel()
                    postChangeBus.send(PostChange.Updated(postDetailUiModel))
                    sendEvent(PostWriteUiEvent.NavigateToPostDetail(postId))
                }
                .onFailure { exception ->
                    handleSubmitFailure(exception, PostWriteUiEvent.ShowUpdateFailedSnackbar)
                }
        }
    }

    private fun handleSubmitFailure(exception: Throwable, failedEvent: PostWriteUiEvent) {
        val code = (exception as? ApiErrorException)?.code
        if (code == PostErrorCode.POST_NOT_FOUND) {
            _uiState.update { reduce(it, PostWriteMutation.PostNotFound) }
            return
        }

        _uiState.update { reduce(it, PostWriteMutation.RequestFailed) }
        when (code) {
            PostErrorCode.INVALID_REQUEST -> sendEvent(PostWriteUiEvent.ShowInputInvalidSnackbar)

            PostErrorCode.POST_HIDDEN -> sendEvent(PostWriteUiEvent.ShowPostHiddenSnackbar)

            PostErrorCode.UNAUTHORIZED,
            PostErrorCode.INVALID_REFRESH_TOKEN -> loginGuide.show()

            PostErrorCode.ACCOUNT_SUSPENDED -> Unit

            PostErrorCode.WRITE_SUSPENDED -> restrictionGuide.requestWriteSuspension()

            PostErrorCode.CONTENT_NOT_ALLOWED -> {
                restrictionGuide.show(RestrictionNotice(RestrictionType.CONTENT_NOT_ALLOWED))
            }

            PostErrorCode.TOO_MANY_REQUESTS -> sendEvent(PostWriteUiEvent.ShowTooManyRequestsSnackbar)

            PostErrorCode.DAILY_LIMIT_EXCEEDED -> {
                restrictionGuide.show(RestrictionNotice(RestrictionType.POST_DAILY_LIMIT))
            }

            else -> sendEvent(failedEvent)
        }
    }
}