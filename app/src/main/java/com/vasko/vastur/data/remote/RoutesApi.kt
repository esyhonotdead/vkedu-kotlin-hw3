package com.vasko.vastur.data.remote

import com.vasko.vastur.domain.model.RouteFilter

import com.vasko.vastur.domain.model.Route
import retrofit2.http.GET
import retrofit2.http.Query

interface RoutesApi {
    @GET("api/v1/filters")
    suspend fun getFilters(): List<RouteFilter>

    @GET("api/v1/routes")
    suspend fun getRoutes(): List<Route>

    @GET("api/v1/routes/city")
    suspend fun getRoutesByCity(
        @Query("city") city: String
    ): List<Route>

    @GET("api/v1/routes/search")
    suspend fun getRoutesByFilter(
        @Query("city") city: String?,
        @Query("name") name: String?,
        @Query("tag") tag: List<String>?
    ): List<Route>
}
