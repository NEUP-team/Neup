package com.neup.domain.feature.welcome.repository

interface WelcomeRepository {
    fun isWelcomeHidden(): Boolean

    fun closeWelcome()

    fun hideWelcomeToday()
}