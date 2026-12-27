package com.vasko.vastur.data.repository

import com.vasko.vastur.data.remote.RoutesApi
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.repository.RoutesRepository

class RoutesRepositoryImpl(
    private val api: RoutesApi
) : RoutesRepository {
    override suspend fun getRoutes(): List<Route> {
        return api.getRoutes()
    }

    override suspend fun getRoutesByCity(
        city: String
    ): List<Route> {
        require(city.isNotBlank()) { "City must not be blank" }
        return api.getRoutesByCity(city = city)
    }

    override suspend fun getRoutesByFilter(
        city: String?, name: String?, tag: List<String>?
    ): List<Route> {
        val cityFilter = city?.takeUnless { it.isBlank() }
        val nameFilter = name?.takeUnless { it.isBlank() }
        val tagFilter = tag?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }
        require(cityFilter != null || nameFilter != null || tagFilter != null) {
            "At least one search filter (city, name, or tag) must not be blank"
        }
        return api.getRoutesByFilter(city = cityFilter, name = nameFilter, tag = tagFilter)
    }
}
