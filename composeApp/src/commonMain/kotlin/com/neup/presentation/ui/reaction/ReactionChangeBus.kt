package com.neup.presentation.ui.reaction

import com.neup.presentation.ui.reaction.model.ReactionChange
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class ReactionChangeBus {
    private val _changes = MutableSharedFlow<ReactionChange>()
    val changes: SharedFlow<ReactionChange> = _changes.asSharedFlow()

    suspend fun send(change: ReactionChange) {
        _changes.emit(change)
    }
}