package com.neup.domain.feature.auth.usecase

import com.neup.domain.feature.auth.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): Result<Unit> = authRepository.logout()
}