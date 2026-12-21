package com.neup.presentation.util

import androidx.compose.runtime.Composable
import com.neup.resources.Res
import com.neup.resources.relative_time_days
import com.neup.resources.relative_time_hours
import com.neup.resources.relative_time_minutes
import com.neup.resources.relative_time_months
import com.neup.resources.relative_time_now
import com.neup.resources.relative_time_weeks
import com.neup.resources.relative_time_years
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Instant

private const val DIGIT_GROUP_SIZE = 3
private const val DIGIT_GROUP_SEPARATOR = ","
private const val MINUTES_PER_HOUR = 60
private const val HOURS_PER_DAY = 24
private const val DAYS_PER_WEEK = 7
private const val DAYS_PER_MONTH = 30
private const val DAYS_PER_YEAR = 365

fun formatCount(count: Int): String =
    count.toString()
        .reversed()
        .chunked(DIGIT_GROUP_SIZE)
        .joinToString(separator = DIGIT_GROUP_SEPARATOR)
        .reversed()

@Composable
fun formatRelativeTime(time: Instant): String {
    val elapsed = Clock.System.now() - time
    val minutes = elapsed.inWholeMinutes
    val hours = elapsed.inWholeHours
    val days = elapsed.inWholeDays

    return when {
        minutes < 1 -> stringResource(Res.string.relative_time_now)

        minutes < MINUTES_PER_HOUR -> stringResource(Res.string.relative_time_minutes, minutes)

        hours < HOURS_PER_DAY -> stringResource(Res.string.relative_time_hours, hours)

        days < DAYS_PER_WEEK -> stringResource(Res.string.relative_time_days, days)

        days < DAYS_PER_MONTH -> {
            val weeks = days / DAYS_PER_WEEK
            stringResource(Res.string.relative_time_weeks, weeks)
        }

        days < DAYS_PER_YEAR -> {
            val months = days / DAYS_PER_MONTH
            stringResource(Res.string.relative_time_months, months)
        }

        else -> {
            val years = days / DAYS_PER_YEAR
            stringResource(Res.string.relative_time_years, years)
        }
    }
}