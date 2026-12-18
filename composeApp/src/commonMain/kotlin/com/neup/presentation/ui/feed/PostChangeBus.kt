package com.neup.presentation.ui.feed

import com.neup.presentation.ui.feed.model.PostChange
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class PostChangeBus {
    private val _changes = MutableSharedFlow<PostChange>()
    val changes: SharedFlow<PostChange> = _changes.asSharedFlow()

    suspend fun send(change: PostChange) {
        _changes.emit(change)
    }
}