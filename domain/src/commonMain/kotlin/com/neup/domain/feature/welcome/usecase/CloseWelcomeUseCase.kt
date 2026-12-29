package com.neup.domain.feature.welcome.usecase

import com.neup.domain.feature.welcome.repository.WelcomeRepository

class CloseWelcomeUseCase(private val welcomeRepository: WelcomeRepository) {
    suspend operator fun invoke() = welcomeRepository.closeWelcome()
}