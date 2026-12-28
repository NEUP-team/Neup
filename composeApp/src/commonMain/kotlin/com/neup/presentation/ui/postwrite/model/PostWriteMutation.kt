package com.neup.presentation.ui.postwrite.model

import com.neup.presentation.model.LoginState

internal sealed interface PostWriteMutation {

    sealed interface RequestFinished : PostWriteMutation

    data object RequestFailed : RequestFinished

    data class PostLoaded(
        val input: PostWriteInputUiModel,
        val form: PostWriteFormSummary
    ) : PostWriteMutation

    data object PostNotFound : RequestFinished

    data object PostLoadFailed : PostWriteMutation

    data class FormEdited(val form: PostWriteFormSummary) : PostWriteMutation

    data class LoginStateChanged(val loginState: LoginState) : PostWriteMutation
}