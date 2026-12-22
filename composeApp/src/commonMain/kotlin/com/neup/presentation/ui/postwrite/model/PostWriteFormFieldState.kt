package com.neup.presentation.ui.postwrite.model

import androidx.compose.foundation.text.input.TextFieldState

class PostWriteFormFieldState(starterCount: Int) {
    val subjectName = TextFieldState()
    val reason = TextFieldState()
    val starters = List(starterCount) { PostWriteStarterFieldState() }
    val nextStep = TextFieldState()

    fun toSummary(): PostWriteFormSummary =
        PostWriteFormSummary(
            subjectName = subjectName.text.toString().trim(),
            reason = reason.text.toString().trim(),
            starters = starters.map { starter -> starter.toSummary() },
            nextStep = nextStep.text.toString().trim()
        )
}