package com.neup.domain.feature.welcome.usecase

import com.neup.domain.feature.welcome.repository.WelcomeRepository

class HideWelcomeTodayUseCase(private val welcomeRepository: WelcomeRepository) {
    suspend operator fun invoke() = welcomeRepository.hideWelcomeToday()
}