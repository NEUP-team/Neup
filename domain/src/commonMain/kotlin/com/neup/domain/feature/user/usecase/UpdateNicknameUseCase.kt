package com.neup.domain.feature.user.usecase

import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.model.UserUpdateBoard
import com.neup.domain.feature.user.repository.UserRepository

class UpdateNicknameUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(nickname: String): Result<UserBoard> =
        userRepository.updateMyInfo(UserUpdateBoard(nickname))
}