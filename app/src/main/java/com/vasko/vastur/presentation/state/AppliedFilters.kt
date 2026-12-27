package com.vasko.vastur.presentation.state

import androidx.annotation.StringRes
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteDuration
import com.vasko.vastur.domain.model.RouteFilterType
import com.vasko.vastur.presentation.veiwmodel.FiltersUiState

data class AppliedFilters(
    val city: String,
    val themes: List<String>,
    val durations: List<RouteDuration>,
    val transports: List<String>
) {
    val hasOptions: Boolean
        get() = themes.isNotEmpty() || durations.isNotEmpty() || transports.isNotEmpty()
}

fun buildAppliedFilters(state: FiltersUiState, criteria: RouteCriteria): AppliedFilters {
    val filters = (state as? FiltersUiState.Success)?.filters.orEmpty()
    return AppliedFilters(
        city = criteria.city.trim().replaceFirstChar { it.titlecase() },
        themes = filters
            .filter { it.type == RouteFilterType.THEME && it.id in criteria.themeIds }
            .map { it.name },
        durations = RouteDuration.entries.filter { it in criteria.durations },
        transports = filters
            .filter { it.type == RouteFilterType.TRANSPORT && it.id in criteria.transportIds }
            .map { it.name }
    )
}

@get:StringRes
val RouteDuration.label: Int
    get() = when (this) {
        RouteDuration.UP_TO_HOUR -> R.string.duration_up_to_hour
        RouteDuration.ONE_HOUR -> R.string.duration_one_hour
        RouteDuration.TWO_HOURS -> R.string.duration_two_hours
        RouteDuration.ONE_TO_TWO_HOURS -> R.string.duration_one_to_two_hours
        RouteDuration.THREE_HOURS_AND_MORE -> R.string.duration_three_hours_and_more
    }
