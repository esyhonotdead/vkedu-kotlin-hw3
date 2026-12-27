package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.model.Walk
import com.vasko.vastur.presentation.veiwmodel.FiltersUiState
import com.vasko.vastur.presentation.veiwmodel.RoutesUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class RoutesContentTest {
    private val routes = RoutesUiState.Success(List(500) { route(it + 1) })
    private val filters = FiltersUiState.Success(listOf(RouteFilter(1, "История", "theme")), false)
    private val walks = WalksUiState.Success(listOf(Walk(7, 1, 3, 6, "Парк", "2027-01-02T14:00")))

    @Test
    fun content_waitsForEverySource() {
        assertEquals(RoutesContent.Loading, build(routesState = RoutesUiState.Loading))
        assertEquals(RoutesContent.Loading, build(walksState = WalksUiState.Loading))
    }

    @Test
    fun content_showsErrorWhenAnySourceFails() {
        assertEquals(RoutesContent.Error, build(filtersState = FiltersUiState.Error))
        assertEquals(RoutesContent.Error, build(routesState = RoutesUiState.Error))
    }

    @Test
    fun content_distinguishesEmptyCatalogFromEmptySearch() {
        assertEquals(RoutesContent.Empty(false), build(routesState = RoutesUiState.Empty))
        assertEquals(RoutesContent.Empty(true), build(query = "нет такого"))
    }

    @Test
    fun content_mapsLargeListAndPlacesWalkAfterItsRoute() {
        val items = (build() as RoutesContent.Success).items
        assertEquals(501, items.size)
        assertEquals(listOf("route-1", "walk-7", "route-2"), items.take(3).map { it.key })
        val card = items.first() as RouteCardUi
        assertEquals(listOf("история"), card.themes)
        assertEquals(4.5, card.distanceKilometers, 0.0)
    }

    @Test
    fun content_keepsWalksOfMatchingRoutesWhenFiltered() {
        val content = build(criteria = RouteCriteria(themeIds = setOf(1))) as RoutesContent.Success
        assertEquals(true, content.isFiltered)
        assertEquals(501, content.items.size)
        assertEquals("walk-7", content.items[1].key)
        val withoutWalk = build(query = "Маршрут 2") as RoutesContent.Success
        assertEquals(true, withoutWalk.items.none { it is WalkCardUi })
        assertEquals(false, (build() as RoutesContent.Success).isFiltered)
    }

    @Test
    fun appliedFilters_containOnlySelectedOptions() {
        val state = FiltersUiState.Success(
            listOf(
                RouteFilter(1, "История", "theme"),
                RouteFilter(2, "Природа", "theme"),
                RouteFilter(6, "Пешком", "transport")
            ),
            false
        )
        val criteria = RouteCriteria(
            city = " москва ",
            themeIds = setOf(1),
            transportIds = setOf(6)
        )
        val applied = buildAppliedFilters(state, criteria)
        assertEquals(
            AppliedFilters("Москва", listOf("История"), emptyList(), listOf("Пешком")),
            applied
        )
        assertEquals(true, applied.hasOptions)
        assertEquals(false, buildAppliedFilters(state, RouteCriteria()).hasOptions)
    }

    @Test
    fun content_mapsSingleRoute() {
        val state = RoutesUiState.Success(listOf(route(2)))
        assertEquals(1, (build(routesState = state) as RoutesContent.Success).items.size)
    }

    private fun build(
        routesState: RoutesUiState = routes,
        filtersState: FiltersUiState = filters,
        walksState: WalksUiState = walks,
        criteria: RouteCriteria = RouteCriteria(),
        query: String = ""
    ) = buildRoutesContent(routesState, filtersState, walksState, criteria, query)

    private fun route(id: Int) = Route(
        id, "Маршрут $id", "Москва", "", "", listOf(1), 6,
        RouteMetrics(120, 4500), emptyList(), emptyList()
    )
}
