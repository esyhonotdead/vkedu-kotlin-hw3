package com.vasko.vastur.presentation.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.vasko.vastur.R

private const val MINUTES_IN_HOUR = 60

@Composable
fun pluralText(
    count: Int,
    @StringRes one: Int,
    @StringRes few: Int,
    @StringRes many: Int
): String {
    val lastDigit = count % 10
    val lastTwoDigits = count % 100

    val textId = when {
        lastTwoDigits in 11..14 -> many
        lastDigit == 1 -> one
        lastDigit in 2..4 -> few
        else -> many
    }
    return stringResource(textId, count)
}

@Composable
fun stopsText(count: Int): String =
    pluralText(count, R.string.stops_one, R.string.stops_few, R.string.stops_many)

@Composable
fun matchesText(count: Int): String {
    if (count == 0) {
        return stringResource(R.string.matches_none)
    }
    return pluralText(count, R.string.matches_one, R.string.matches_few, R.string.matches_many)
}

@Composable
fun durationText(totalMinutes: Int): String {
    val hours = totalMinutes / MINUTES_IN_HOUR
    val minutes = totalMinutes % MINUTES_IN_HOUR

    if (hours == 0) {
        return stringResource(R.string.duration_minutes, minutes)
    }
    if (minutes == 0) {
        return pluralText(hours, R.string.hours_one, R.string.hours_few, R.string.hours_many)
    }
    return stringResource(R.string.duration_hours_minutes, hours, minutes)
}

@Composable
fun themesText(themes: List<String>): String {
    if (themes.size < 2) {
        return themes.joinToString()
    }
    val firstThemes = themes.dropLast(1).joinToString()
    return stringResource(R.string.themes_list, firstThemes, themes.last())
}
