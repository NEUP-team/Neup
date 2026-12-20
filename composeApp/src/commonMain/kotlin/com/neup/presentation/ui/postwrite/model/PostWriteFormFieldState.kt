package com.neup.presentation.ui.postwrite.model

import androidx.compose.foundation.text.input.TextFieldState

class PostWriteFormFieldState(starterCount: Int) {
    val subjectName = TextFieldState()
    val reason = TextFieldState()
    val starters = List(starterCount) { PostWriteStarterFieldState() }
    val nextStep = TextFieldState()

    fun toSummary(): PostWriteFormSummary =
        PostWriteFormSummary(
            isSubjectNameBlank = subjectName.text.isBlank(),
            isReasonBlank = reason.text.isBlank(),
            starters = starters.map { starter -> starter.toSummary() },
            isNextStepBlank = nextStep.text.isBlank()
        )
}