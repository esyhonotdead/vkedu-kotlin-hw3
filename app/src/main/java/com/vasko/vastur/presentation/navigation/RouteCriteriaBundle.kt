package com.vasko.vastur.presentation.navigation

import android.os.Bundle
import androidx.compose.runtime.saveable.Saver
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteDuration

private const val KEY_CITY = "city"
private const val KEY_THEMES = "themes"
private const val KEY_DURATIONS = "durations"
private const val KEY_TRANSPORTS = "transports"

fun RouteCriteria.toBundle(): Bundle {
    val bundle = Bundle()
    bundle.putString(KEY_CITY, city)
    bundle.putIntArray(KEY_THEMES, themeIds.toIntArray())
    bundle.putStringArrayList(KEY_DURATIONS, ArrayList(durations.map { it.name }))
    bundle.putIntArray(KEY_TRANSPORTS, transportIds.toIntArray())
    return bundle
}

fun Bundle.toRouteCriteria(): RouteCriteria {
    val durationNames = getStringArrayList(KEY_DURATIONS).orEmpty()
    return RouteCriteria(
        city = getString(KEY_CITY).orEmpty(),
        themeIds = getIntArray(KEY_THEMES)?.toSet().orEmpty(),
        durations = RouteDuration.entries.filter { it.name in durationNames }.toSet(),
        transportIds = getIntArray(KEY_TRANSPORTS)?.toSet().orEmpty()
    )
}

val RouteCriteriaSaver: Saver<RouteCriteria, Bundle> = Saver(
    save = { it.toBundle() },
    restore = { it.toRouteCriteria() }
)
