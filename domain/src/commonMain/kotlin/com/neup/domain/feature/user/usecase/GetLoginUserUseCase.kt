package com.neup.domain.feature.user.usecase

import com.neup.domain.feature.user.model.LoginUserBoard
import com.neup.domain.feature.user.repository.UserRepository

class GetLoginUserUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(): Result<LoginUserBoard> = userRepository.getLoginUser()
}