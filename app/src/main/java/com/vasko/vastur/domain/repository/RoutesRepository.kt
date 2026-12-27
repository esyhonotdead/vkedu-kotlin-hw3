package com.vasko.vastur.domain.repository

import com.vasko.vastur.domain.model.Route

interface RoutesRepository {
    suspend fun getRoutes(): List<Route>
    suspend fun getActiveRoute(): Route?
    suspend fun setActiveRoute(route: Route?)
    suspend fun getRoutesByCity(city: String): List<Route>
    suspend fun getRoutesByFilter(
        city: String? = null,
        name: String? = null,
        tag: List<String>? = null
    ): List<Route>
}
