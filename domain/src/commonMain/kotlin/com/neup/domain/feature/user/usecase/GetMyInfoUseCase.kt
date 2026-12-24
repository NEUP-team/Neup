package com.neup.domain.feature.user.usecase

import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.repository.UserRepository

class GetMyInfoUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(): Result<UserBoard> = userRepository.getMyInfo()
}