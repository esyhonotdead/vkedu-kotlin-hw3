package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.presentation.veiwmodel.FiltersUiState
import com.vasko.vastur.presentation.veiwmodel.RoutesUiState

private const val METERS_IN_KILOMETER = 1000.0

data class RouteCardUi(
    val routeId: Int,
    val title: String,
    val imageUrl: String,
    val photo: Int?,
    val themes: List<String>,
    val stopsCount: Int,
    val durationMinutes: Int,
    val distanceKilometers: Double
)

sealed interface RoutesContent {
    data object Loading : RoutesContent
    data object Error : RoutesContent
    data object Empty : RoutesContent
    data object NotFound : RoutesContent
    data class Success(val cards: List<RouteCardUi>) : RoutesContent
}

fun buildRoutesContent(
    routesState: RoutesUiState,
    filtersState: FiltersUiState,
    isFiltered: Boolean
): RoutesContent {
    if (routesState is RoutesUiState.Error || filtersState is FiltersUiState.Error) {
        return RoutesContent.Error
    }
    if (routesState is RoutesUiState.Empty) {
        return if (isFiltered) RoutesContent.NotFound else RoutesContent.Empty
    }
    if (routesState is RoutesUiState.Success && filtersState is FiltersUiState.Success) {
        val cards = routesState.routes.map { createRouteCard(it, filtersState.filters) }
        return RoutesContent.Success(cards)
    }
    return RoutesContent.Loading
}

private fun createRouteCard(route: Route, filters: List<RouteFilter>): RouteCardUi {
    val themes = filters.filter { it.id in route.categoryIds }

    return RouteCardUi(
        routeId = route.id,
        title = route.name,
        imageUrl = route.imageUrl,
        photo = routePhotos[route.id],
        themes = themes.map { it.name.lowercase() },
        stopsCount = route.stops.size,
        durationMinutes = route.metrics.durationMinutes,
        distanceKilometers = route.metrics.distanceMeters / METERS_IN_KILOMETER
    )
}
