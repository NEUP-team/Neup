package com.neup.presentation

import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.ui.model.ViolatedRule
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class RestrictionGuide {
    private val _notice = MutableStateFlow<RestrictionNotice?>(null)
    val notice: StateFlow<RestrictionNotice?> = _notice.asStateFlow()

    private val _writeSuspensionRequests = Channel<ViolatedRule>(Channel.CONFLATED)
    val writeSuspensionRequests: Flow<ViolatedRule> = _writeSuspensionRequests.receiveAsFlow()

    fun show(notice: RestrictionNotice) {
        _notice.value = notice
    }

    fun hide() {
        _notice.value = null
    }

    fun requestWriteSuspension(violatedRule: ViolatedRule = ViolatedRule.UNKNOWN) {
        _writeSuspensionRequests.trySend(violatedRule)
    }
}