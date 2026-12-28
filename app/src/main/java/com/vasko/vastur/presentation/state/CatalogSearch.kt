package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteFilterType
import com.vasko.vastur.domain.model.RouteSearchRequest
import com.vasko.vastur.domain.model.search

data class CatalogSearch(
    val query: String = "",
    val criteria: RouteCriteria = RouteCriteria()
) {
    val isFiltered: Boolean
        get() = query.isNotBlank() || !criteria.isEmpty

    fun serverRequest(catalog: List<Route>, filters: FiltersUiState): RouteSearchRequest? {
        val name = query.trim().ifEmpty { null }
        // A partial city must not exclude matches through the server's exact comparison.
        val city = criteria.city.trim().takeIf { text ->
            text.isNotEmpty() && catalog.none {
                it.city.contains(text, ignoreCase = true) && !it.city.equals(
                    text,
                    ignoreCase = true
                )
            }
        }
        val available =
            (filters as? FiltersUiState.Success)?.takeUnless { it.isStale }?.filters.orEmpty()

        fun tag(ids: Set<Int>, type: String): String? {
            val id = ids.singleOrNull() ?: return null
            return available.firstOrNull { it.id == id && it.type == type }
                ?.name?.trim()?.takeIf { it.isNotEmpty() }
        }

        // Repeated tags are AND on the server, but choices within one group are OR.
        val tags = listOfNotNull(
            tag(criteria.themeIds, RouteFilterType.THEME),
            tag(criteria.transportIds, RouteFilterType.TRANSPORT)
        )
        if (city == null && name == null && tags.isEmpty()) return null
        return RouteSearchRequest(city, name, tags)
    }

    fun matchingRoutes(routes: List<Route>): List<Route> = routes.search(criteria, query)

    fun countMatches(state: RoutesUiState): Int? = when (state) {
        is RoutesUiState.Success -> matchingRoutes(state.routes).size
        RoutesUiState.Empty -> 0
        RoutesUiState.Loading, RoutesUiState.Error -> null
    }
}
