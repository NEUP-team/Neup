package com.neup.domain.feature.user.usecase

import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import com.neup.domain.feature.user.repository.UserRepository

class UpdateMyConsentUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(consent: ConsentUpdateBoard): Result<ConsentBoard> =
        userRepository.updateMyConsent(consent)
}