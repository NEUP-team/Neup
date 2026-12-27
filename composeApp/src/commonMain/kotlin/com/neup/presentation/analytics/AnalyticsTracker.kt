package com.neup.presentation.analytics

expect fun trackEvent(event: AnalyticsEvent)

expect fun identifyUser(userId: Long)

expect fun resetUser()