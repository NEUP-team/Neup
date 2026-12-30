package com.neup.domain.feature.auth.usecase

import com.neup.domain.feature.auth.repository.AuthRepository
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import com.neup.domain.feature.user.model.LoginUserBoard
import com.neup.domain.feature.user.repository.UserRepository

class SignUpUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(consent: ConsentUpdateBoard): Result<LoginUserBoard> =
        authRepository.signUp(consent).fold(
            onSuccess = { userRepository.getLoginUser() },
            onFailure = { exception -> Result.failure(exception) }
        )
}