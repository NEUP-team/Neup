package com.neup.domain.feature.user.usecase

import com.neup.domain.feature.user.model.SanctionBoard
import com.neup.domain.feature.user.repository.UserRepository

class GetMySanctionUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(): Result<SanctionBoard> = userRepository.getMySanction()
}