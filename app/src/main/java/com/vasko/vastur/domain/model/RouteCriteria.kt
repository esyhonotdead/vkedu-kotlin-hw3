package com.vasko.vastur.domain.model

enum class RouteDuration(val minutes: IntRange) {
    UP_TO_HOUR(0..59),
    ONE_HOUR(60..89),
    TWO_HOURS(120..179),
    ONE_TO_TWO_HOURS(60..120),
    THREE_HOURS_AND_MORE(180..Int.MAX_VALUE)
}

data class RouteCriteria(
    val city: String = "",
    val themeIds: Set<Int> = emptySet(),
    val durations: Set<RouteDuration> = emptySet(),
    val transportIds: Set<Int> = emptySet()
) {
    val isEmpty: Boolean
        get() = city.isBlank() && themeIds.isEmpty() && durations.isEmpty() && transportIds.isEmpty()

    fun matches(route: Route): Boolean =
        route.city.contains(city.trim(), ignoreCase = true) &&
                (themeIds.isEmpty() || route.categoryIds.any { it in themeIds }) &&
                (durations.isEmpty() || durations.any { route.metrics.durationMinutes in it.minutes }) &&
                (transportIds.isEmpty() || route.transportTypeId in transportIds)
}

fun List<Route>.search(criteria: RouteCriteria, query: String = ""): List<Route> =
    filter { it.name.contains(query.trim(), ignoreCase = true) && criteria.matches(it) }

fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item
