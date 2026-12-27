package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.presentation.veiwmodel.FiltersUiState
import com.vasko.vastur.presentation.veiwmodel.RoutesUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class RoutesContentTest {
    private val filters = listOf(
        RouteFilter(1, "История", "theme"),
        RouteFilter(2, "Природа", "theme"),
        RouteFilter(6, "Пешком", "transport")
    )
    private val routesState = RoutesUiState.Success(listOf(createRoute(1), createRoute(2)))
    private val filtersState = FiltersUiState.Success(filters, isStale = false)

    @Test
    fun loading_whenOneOfRequestsIsNotFinished() {
        val content = buildRoutesContent(routesState, FiltersUiState.Loading, false)
        assertEquals(RoutesContent.Loading, content)
    }

    @Test
    fun error_whenOneOfRequestsFailed() {
        val content = buildRoutesContent(RoutesUiState.Error, filtersState, false)
        assertEquals(RoutesContent.Error, content)
    }

    @Test
    fun empty_whenServerHasNoRoutes() {
        val content = buildRoutesContent(RoutesUiState.Empty, filtersState, false)
        assertEquals(RoutesContent.Empty, content)
    }

    @Test
    fun notFound_whenNothingMatchesFilters() {
        val content = buildRoutesContent(RoutesUiState.Empty, filtersState, true)
        assertEquals(RoutesContent.NotFound, content)
    }

    @Test
    fun success_createsCards() {
        val content = buildRoutesContent(routesState, filtersState, false)
        val cards = (content as RoutesContent.Success).cards

        assertEquals(2, cards.size)
        assertEquals("Маршрут 1", cards[0].title)
        assertEquals(listOf("история"), cards[0].themes)
        assertEquals(4.5, cards[0].distanceKilometers, 0.0)
    }

    private fun createRoute(id: Int) = Route(
        id = id,
        name = "Маршрут $id",
        city = "Москва",
        imageUrl = "",
        description = "",
        categoryIds = listOf(1),
        transportTypeId = 6,
        metrics = RouteMetrics(durationMinutes = 120, distanceMeters = 4500),
        highlights = emptyList(),
        stops = emptyList()
    )
}
