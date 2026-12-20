package com.neup.presentation.ui.postwrite.model

internal sealed interface PostWriteMutation {

    sealed interface RequestFinished : PostWriteMutation

    data object RequestFailed : RequestFinished

    data class FormEdited(val form: PostWriteFormSummary) : PostWriteMutation
}