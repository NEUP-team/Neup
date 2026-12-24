package com.neup.data.feature.auth.repository

import com.neup.data.feature.auth.local.hasSavedLoginRecord
import com.neup.domain.feature.auth.repository.AuthRepository

class AuthRepositoryImpl : AuthRepository {
    override fun hasLoginRecord(): Boolean = hasSavedLoginRecord()
}