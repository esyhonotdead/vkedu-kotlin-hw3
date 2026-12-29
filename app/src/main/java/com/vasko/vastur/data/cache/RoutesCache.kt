package com.vasko.vastur.data.cache

import com.vasko.vastur.domain.model.Route

interface RoutesCache {
    suspend fun readRoutes(): List<Route>?
    suspend fun writeRoutes(routes: List<Route>): Boolean
    suspend fun readActiveRoute(): Route?
    suspend fun currentStopId(): Int?
    suspend fun saveStopId(id: Int)
    suspend fun writeActiveRoute(route: Route?): Boolean
}
