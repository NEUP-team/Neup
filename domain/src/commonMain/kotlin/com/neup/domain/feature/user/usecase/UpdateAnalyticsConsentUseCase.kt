package com.neup.domain.feature.user.usecase

import com.neup.domain.feature.user.model.AnalyticsConsentUpdateBoard
import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.repository.UserRepository

class UpdateAnalyticsConsentUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(isAgreed: Boolean): Result<ConsentBoard> =
        userRepository.updateAnalyticsConsent(AnalyticsConsentUpdateBoard(isAgreed))
}