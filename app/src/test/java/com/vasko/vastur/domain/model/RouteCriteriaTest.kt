package com.vasko.vastur.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteCriteriaTest {
    private val walking = route(1, "Старая Москва", "Москва", listOf(1, 4), 6, 120)
    private val cycling = route(2, "Вдоль реки", "Казань", listOf(2), 7, 45)
    private val routes = listOf(walking, cycling)

    @Test
    fun search_withoutCriteriaReturnsAllRoutes() {
        assertEquals(routes, routes.search(RouteCriteria()))
    }

    @Test
    fun search_ignoresCaseAndSpacesInTextFields() {
        assertEquals(listOf(walking), routes.search(RouteCriteria(city = " моск ")))
        assertEquals(listOf(cycling), routes.search(RouteCriteria(), " РЕКИ "))
    }

    @Test
    fun search_matchesAnyValueInsideGroup() {
        assertEquals(routes, routes.search(RouteCriteria(themeIds = setOf(1, 2))))
        assertEquals(routes, routes.search(RouteCriteria(transportIds = setOf(6, 7))))
    }

    @Test
    fun search_requiresEveryGroupToMatch() {
        val criteria = RouteCriteria(themeIds = setOf(1), transportIds = setOf(7))
        assertEquals(emptyList<Route>(), routes.search(criteria))
    }

    @Test
    fun search_filtersByDuration() {
        assertEquals(
            listOf(walking),
            routes.search(RouteCriteria(durations = setOf(RouteDuration.TWO_HOURS)))
        )
        assertEquals(
            listOf(cycling),
            routes.search(RouteCriteria(durations = setOf(RouteDuration.UP_TO_HOUR)))
        )
    }

    @Test
    fun durations_coverEveryLength() {
        assertTrue((0..600).all { minutes -> RouteDuration.entries.any { minutes in it.minutes } })
    }

    @Test
    fun toggle_addsAndRemovesItem() {
        assertEquals(setOf(1, 2), setOf(1).toggle(2))
        assertEquals(setOf(1), setOf(1, 2).toggle(2))
    }

    private fun route(
        id: Int,
        name: String,
        city: String,
        categoryIds: List<Int>,
        transportTypeId: Int,
        durationMinutes: Int
    ) = Route(
        id, name, city, "", "", categoryIds, transportTypeId,
        RouteMetrics(durationMinutes, 1000), emptyList(), emptyList()
    )
}
