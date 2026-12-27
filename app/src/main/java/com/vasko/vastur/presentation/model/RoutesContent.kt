package com.vasko.vastur.presentation.model

import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.Walk
import com.vasko.vastur.domain.model.search
import com.vasko.vastur.presentation.veiwmodel.FiltersUiState
import com.vasko.vastur.presentation.veiwmodel.RoutesUiState
import com.vasko.vastur.presentation.veiwmodel.WalksUiState
import java.time.LocalDateTime

private const val METERS_IN_KILOMETER = 1000.0

sealed interface RouteListItem {
    val key: String
    val routeId: Int
    val title: String
}

data class RouteCardUi(
    override val routeId: Int,
    override val title: String,
    val imageUrl: String,
    val themes: List<String>,
    val stopsCount: Int,
    val durationMinutes: Int,
    val distanceKilometers: Double
) : RouteListItem {
    override val key: String = "route-$routeId"
}

data class WalkCardUi(
    val walkId: Int,
    override val routeId: Int,
    override val title: String,
    val participantsCount: Int,
    val participantsLimit: Int,
    val meetingPlace: String,
    val startsAt: LocalDateTime
) : RouteListItem {
    override val key: String = "walk-$walkId"
}

sealed interface RoutesContent {
    data object Loading : RoutesContent
    data object Error : RoutesContent
    data class Empty(val isFiltered: Boolean) : RoutesContent
    data class Success(
        val items: List<RouteListItem>,
        val isFiltered: Boolean
    ) : RoutesContent
}

fun buildRoutesContent(
    routesState: RoutesUiState,
    filtersState: FiltersUiState,
    walksState: WalksUiState,
    criteria: RouteCriteria,
    query: String
): RoutesContent {
    if (
        routesState is RoutesUiState.Error ||
        filtersState is FiltersUiState.Error ||
        walksState is WalksUiState.Error
    ) return RoutesContent.Error
    if (routesState is RoutesUiState.Empty) return RoutesContent.Empty(isFiltered = false)
    if (
        routesState !is RoutesUiState.Success ||
        filtersState !is FiltersUiState.Success ||
        walksState !is WalksUiState.Success
    ) return RoutesContent.Loading

    val routes = routesState.routes.search(criteria, query)
    if (routes.isEmpty()) return RoutesContent.Empty(isFiltered = true)

    val isFiltered = !criteria.isEmpty || query.isNotBlank()
    val filtersById = filtersState.filters.associateBy(RouteFilter::id)
    val walksByRoute = if (isFiltered) emptyMap() else walksState.walks.groupBy(Walk::routeId)
    return RoutesContent.Success(
        items = routes.flatMap { route ->
            listOf(route.toCard(filtersById)) +
                walksByRoute[route.id].orEmpty().map { it.toCard(route) }
        },
        isFiltered = isFiltered
    )
}

private fun Route.toCard(filtersById: Map<Int, RouteFilter>) = RouteCardUi(
    routeId = id,
    title = name,
    imageUrl = imageUrl,
    themes = categoryIds.mapNotNull { filtersById[it]?.name?.lowercase() },
    stopsCount = stops.size,
    durationMinutes = metrics.durationMinutes,
    distanceKilometers = metrics.distanceMeters / METERS_IN_KILOMETER
)

private fun Walk.toCard(route: Route) = WalkCardUi(
    walkId = id,
    routeId = route.id,
    title = route.name,
    participantsCount = participantsCount,
    participantsLimit = participantsLimit,
    meetingPlace = meetingPlace,
    startsAt = LocalDateTime.parse(startsAt)
)
