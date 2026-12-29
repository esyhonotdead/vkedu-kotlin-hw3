package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.Walk
import java.time.LocalDateTime
import java.time.format.DateTimeParseException

internal const val METERS_IN_KILOMETER = 1000.0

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
    criteria: RouteCriteria,
    query: String,
    walksState: WalksUiState? = null
): RoutesContent {
    val search = CatalogSearch(query, criteria)
    val catalog = when (routesState) {
        RoutesUiState.Loading -> return RoutesContent.Loading
        RoutesUiState.Error -> return RoutesContent.Error
        RoutesUiState.Empty -> return RoutesContent.Empty(isFiltered = search.isFiltered)
        is RoutesUiState.Success -> routesState.routes
    }
    if (catalog.isEmpty()) return RoutesContent.Empty(isFiltered = search.isFiltered)
    val routes = search.matchingRoutes(catalog)
    if (routes.isEmpty()) return RoutesContent.Empty(isFiltered = true)

    val filtersById = (filtersState as? FiltersUiState.Success)?.filters.orEmpty()
        .associateBy(RouteFilter::id)
    val walksByRoute = (walksState as? WalksUiState.Success)?.walks.orEmpty()
        .groupBy(Walk::routeId)
    return RoutesContent.Success(
        items = routes.flatMap { route ->
            listOf(route.toCard(filtersById)) +
                    walksByRoute[route.id].orEmpty().mapNotNull { it.toCard(route) }
        },
        isFiltered = search.isFiltered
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

private fun Walk.toCard(route: Route): WalkCardUi? {
    val date = try {
        LocalDateTime.parse(startsAt)
    } catch (_: DateTimeParseException) {
        return null
    }
    return WalkCardUi(
        walkId = id,
        routeId = route.id,
        title = route.name,
        participantsCount = participantsCount,
        participantsLimit = participantsLimit,
        meetingPlace = meetingPlace,
        startsAt = date
    )
}
