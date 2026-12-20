package com.neup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

class LeaveConfirmation {
    private var onLeaveRequest by mutableStateOf<(() -> Unit)?>(null)
    private var pendingLeave: (() -> Unit)? = null
    private var pendingCancel: (() -> Unit)? = null

    val isRequired: Boolean
        get() = onLeaveRequest != null

    fun requestLeave(onCancel: () -> Unit = {}, leave: () -> Unit) {
        val request = onLeaveRequest ?: return leave()

        pendingLeave = leave
        pendingCancel = onCancel
        request()
    }

    fun proceed() {
        val leave = pendingLeave ?: return
        clearPending()
        leave()
    }

    fun cancel() {
        val cancel = pendingCancel ?: return
        clearPending()
        cancel()
    }

    internal fun register(onLeaveRequest: () -> Unit) {
        this.onLeaveRequest = onLeaveRequest
    }

    internal fun unregister() {
        onLeaveRequest = null
        clearPending()
    }

    private fun clearPending() {
        pendingLeave = null
        pendingCancel = null
    }
}

val LocalLeaveConfirmation = staticCompositionLocalOf<LeaveConfirmation> {
    error("LocalLeaveConfirmation is not provided")
}

@Composable
fun LeaveConfirmEffect(
    isRequired: Boolean,
    onLeaveRequest: () -> Unit
) {
    val leaveConfirmation = LocalLeaveConfirmation.current

    val currentOnLeaveRequest by rememberUpdatedState(onLeaveRequest)

    DisposableEffect(leaveConfirmation, isRequired) {
        if (isRequired) {
            leaveConfirmation.register { currentOnLeaveRequest() }
        }

        onDispose {
            if (isRequired) {
                leaveConfirmation.unregister()
            }
        }
    }
}