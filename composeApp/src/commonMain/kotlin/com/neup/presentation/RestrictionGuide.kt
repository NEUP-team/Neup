package com.neup.presentation

import com.neup.presentation.model.RestrictionNotice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RestrictionGuide {
    private val _notice = MutableStateFlow<RestrictionNotice?>(null)
    val notice: StateFlow<RestrictionNotice?> = _notice.asStateFlow()

    fun show(notice: RestrictionNotice) {
        _notice.value = notice
    }

    fun hide() {
        _notice.value = null
    }
}