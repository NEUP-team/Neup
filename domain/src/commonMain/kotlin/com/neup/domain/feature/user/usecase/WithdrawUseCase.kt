package com.neup.domain.feature.user.usecase

import com.neup.domain.feature.user.repository.UserRepository

class WithdrawUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(): Result<Unit> = userRepository.withdraw()
}