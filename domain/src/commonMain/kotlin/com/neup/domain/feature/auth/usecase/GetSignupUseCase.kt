package com.neup.domain.feature.auth.usecase

import com.neup.domain.feature.auth.model.SignupBoard
import com.neup.domain.feature.auth.repository.AuthRepository

class GetSignupUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): Result<SignupBoard> = authRepository.getSignup()
}