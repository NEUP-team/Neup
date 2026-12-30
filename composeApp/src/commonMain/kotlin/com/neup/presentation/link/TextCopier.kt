package com.neup.presentation.link

interface TextCopier {
    suspend fun copy(text: String): Boolean
}