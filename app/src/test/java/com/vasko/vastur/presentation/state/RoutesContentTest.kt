package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.model.Walk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutesContentTest {
    private val routes = RoutesUiState.Success(List(500) { route(it + 1) })
    private val filters = FiltersUiState.Success(listOf(RouteFilter(1, "История", "theme")), false)
    private val walks = WalksUiState.Success(listOf(Walk(7, 1, 3, 6, "Парк", "2027-01-02T14:00")))

    @Test
    fun content_withoutWalksSourceShowsOnlyRoutes() {
        val content = buildRoutesContent(routes, filters, RouteCriteria(), "")
        val items = (content as RoutesContent.Success).items
        assertEquals(routes.routes.size, items.size)
        assertTrue(items.all { it is RouteCardUi })
    }

    @Test
    fun content_onlyRoutesBlockCatalog() {
        assertEquals(RoutesContent.Loading, build(routesState = RoutesUiState.Loading))
        assertEquals(RoutesContent.Error, build(routesState = RoutesUiState.Error))
        for (walksState in listOf(WalksUiState.Loading, WalksUiState.Error)) {
            val content = build(walksState = walksState) as RoutesContent.Success
            assertEquals(500, content.items.size)
            assertTrue(content.items.all { it is RouteCardUi })
        }
    }

    @Test
    fun content_missingFiltersStillShowsMatchingRoutesAndWalks() {
        for (state in listOf(FiltersUiState.Loading, FiltersUiState.Error)) {
            val content = build(
                filtersState = state,
                criteria = RouteCriteria(themeIds = setOf(1))
            ) as RoutesContent.Success
            assertEquals(501, content.items.size)
            assertTrue((content.items.first() as RouteCardUi).themes.isEmpty())
        }
    }

    @Test
    fun content_invalidWalkDateDoesNotHideOtherCards() {
        val invalid = walks.walks.single().copy(id = 99, startsAt = "invalid")
        val content = build(walksState = WalksUiState.Success(walks.walks + invalid))
        assertEquals(501, (content as RoutesContent.Success).items.size)
    }

    @Test
    fun countMatches_usesDraftAndQueryWithoutCountingWalks() {
        val catalog = RoutesUiState.Success(listOf(route(1), route(2)))
        val search = CatalogSearch(" маршрут 1 ", RouteCriteria(city = "моск"))
        val content = build(catalog, criteria = search.criteria, query = search.query)
        assertEquals(2, (content as RoutesContent.Success).items.size)
        assertEquals(1, search.countMatches(catalog))
        assertEquals(0, search.copy(criteria = RouteCriteria(city = "Омск")).countMatches(catalog))
        assertEquals(null, search.countMatches(RoutesUiState.Loading))
        assertEquals(null, search.countMatches(RoutesUiState.Error))
        assertEquals(0, search.countMatches(RoutesUiState.Empty))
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
    ) = buildRoutesContent(routesState, filtersState, criteria, query, walksState)

    private fun route(id: Int) = Route(
        id, "Маршрут $id", "Москва", "", "", listOf(1), 6,
        RouteMetrics(120, 4500), emptyList(), emptyList()
    )
}
