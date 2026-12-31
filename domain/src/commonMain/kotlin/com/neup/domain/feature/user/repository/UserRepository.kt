package com.neup.domain.feature.user.repository

import com.neup.domain.feature.user.model.AnalyticsConsentUpdateBoard
import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import com.neup.domain.feature.user.model.LoginUserBoard
import com.neup.domain.feature.user.model.SanctionBoard
import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.model.UserUpdateBoard

interface UserRepository {
    suspend fun getLoginUser(): Result<LoginUserBoard>

    suspend fun updateMyInfo(user: UserUpdateBoard): Result<UserBoard>

    suspend fun updateMyConsent(consent: ConsentUpdateBoard): Result<ConsentBoard>

    suspend fun updateAnalyticsConsent(consent: AnalyticsConsentUpdateBoard): Result<ConsentBoard>

    suspend fun getMySanction(): Result<SanctionBoard>

    suspend fun withdraw(): Result<Unit>
}