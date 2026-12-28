package com.vasko.vastur.presentation.ui.format

import android.icu.text.ListFormatter
import android.icu.text.MessageFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.vasko.vastur.R
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MINUTES_IN_HOUR = 60

@Composable
private fun contentLocale(): Locale = Locale.forLanguageTag(stringResource(R.string.content_locale))

@Composable
fun formattedString(@StringRes id: Int, vararg arguments: Any): String =
    MessageFormat(stringResource(id), contentLocale()).format(arguments)

@Composable
fun durationText(minutes: Int): String {
    val hours = minutes / MINUTES_IN_HOUR
    val rest = minutes % MINUTES_IN_HOUR
    return when {
        hours == 0 -> formattedString(R.string.duration_minutes, rest)
        rest == 0 -> formattedString(R.string.duration_hours, hours)
        else -> formattedString(R.string.duration_hours_minutes, hours, rest)
    }
}

@Composable
fun listText(items: List<String>): String =
    ListFormatter.getInstance(contentLocale()).format(items)

@Composable
fun walkDateText(date: LocalDateTime): String {
    val locale = contentLocale()
    val pattern = stringResource(R.string.walk_date_pattern)
    return DateTimeFormatter.ofPattern(pattern, locale)
        .format(date)
        .replaceFirstChar { it.titlecase(locale) }
}

@Composable
fun routeMetricsText(stopsCount: Int, durationMinutes: Int, distanceKilometers: Double): String =
    stringResource(
        R.string.route_metrics,
        formattedString(R.string.route_stops, stopsCount),
        durationText(durationMinutes),
        formattedString(R.string.route_distance, distanceKilometers)
    )
