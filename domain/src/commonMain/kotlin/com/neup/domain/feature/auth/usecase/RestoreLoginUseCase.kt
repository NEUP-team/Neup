package com.neup.domain.feature.auth.usecase

import com.neup.domain.feature.auth.repository.AuthRepository
import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.repository.UserRepository

class RestoreLoginUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Result<UserBoard?> =
        if (authRepository.hasLoginRecord()) {
            userRepository.getMyInfo()
        } else {
            Result.success(null)
        }
}