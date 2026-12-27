package com.vasko.vastur.data.mock

import com.vasko.vastur.data.remote.RoutesApi
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteFilter

class MockRoutesApi(private val source: MockAssetSource) : RoutesApi {
    override suspend fun getFilters(): List<RouteFilter> =
        source.readList(FILTERS_PATH, Array<RouteFilter>::class.java)

    override suspend fun getRoutes(): List<Route> =
        source.readList(ROUTES_PATH, Array<Route>::class.java)

    override suspend fun getRoutesByCity(city: String): List<Route> =
        getRoutes().filter { it.city.equals(city, ignoreCase = true) }

    override suspend fun getRoutesByFilter(
        city: String?,
        name: String?,
        tag: List<String>?
    ): List<Route> {
        val filters = if (tag.isNullOrEmpty()) emptyList() else getFilters()
        return getRoutes().filter { route ->
            (city == null || route.city.equals(city, ignoreCase = true)) &&
                (name == null || route.name.contains(name, ignoreCase = true)) &&
                tag.orEmpty().all { tagName ->
                    filters.any {
                        it.name.equals(tagName, ignoreCase = true) &&
                            (it.id == route.transportTypeId || it.id in route.categoryIds)
                    }
                }
        }
    }

    private companion object {
        const val ROUTES_PATH = "mock/routes.json"
        const val FILTERS_PATH = "mock/filters.json"
    }
}
