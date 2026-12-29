package com.neup.domain.feature.welcome.usecase

import com.neup.domain.feature.welcome.repository.WelcomeRepository

class IsWelcomeHiddenUseCase(private val welcomeRepository: WelcomeRepository) {
    suspend operator fun invoke(): Boolean = welcomeRepository.isWelcomeHidden()
}