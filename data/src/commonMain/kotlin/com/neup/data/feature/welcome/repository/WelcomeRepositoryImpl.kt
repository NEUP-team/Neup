package com.neup.data.feature.welcome.repository

import com.neup.data.common.local.getSavedRecord
import com.neup.data.common.local.saveRecord
import com.neup.data.feature.welcome.local.getLocalDate
import com.neup.domain.feature.welcome.repository.WelcomeRepository

internal const val WELCOME_RECORD_KEY = "neup.welcomeHiddenDate"

class WelcomeRepositoryImpl(
    private val getToday: () -> String = ::getLocalDate
) : WelcomeRepository {
    private var isClosed = false

    override fun isWelcomeHidden(): Boolean =
        isClosed || getSavedRecord(WELCOME_RECORD_KEY) == getToday()

    override fun closeWelcome() {
        isClosed = true
    }

    override fun hideWelcomeToday() {
        isClosed = true
        saveRecord(WELCOME_RECORD_KEY, getToday())
    }
}