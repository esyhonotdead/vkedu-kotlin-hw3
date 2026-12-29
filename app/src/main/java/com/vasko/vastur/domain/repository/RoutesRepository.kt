package com.vasko.vastur.domain.repository

import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteSearchRequest
import com.vasko.vastur.domain.model.RoutesResult

interface RoutesRepository {
    suspend fun getRoutes(): List<Route>
    suspend fun getCatalog(): RoutesResult = RoutesResult(getRoutes())
    suspend fun getRouteById(id: Int): Route? = getRoutes().firstOrNull { it.id == id }
    suspend fun getActiveRoute(): Route?
    suspend fun currentStopId(): Int?
    suspend fun saveStopId(id: Int)
    suspend fun setActiveRoute(route: Route?)

    suspend fun search(request: RouteSearchRequest): List<Route> =
        if (request.isCityOnly) {
            getRoutesByCity(requireNotNull(request.city))
        } else {
            getRoutesByFilter(request.city, request.name, request.tags)
        }

    suspend fun getRoutesByCity(city: String): List<Route>
    suspend fun getRoutesByFilter(
        city: String? = null,
        name: String? = null,
        tag: List<String>? = null
    ): List<Route>
}
