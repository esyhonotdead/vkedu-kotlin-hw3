package com.vasko.vastur.data.repository

import com.vasko.vastur.data.remote.RoutesApi
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.repository.RoutesRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection

class RoutesRepositoryImpl(
    private val api: RoutesApi, private val cache: RoutesCache? = null
) : RoutesRepository {
    override suspend fun getRoutes(): List<Route> {
        val routes = try {
            api.getRoutes()
        } catch (e: IOException) {
            return cache?.readRoutes() ?: throw e
        } catch (e: HttpException) {
            if (e.code() < HttpURLConnection.HTTP_INTERNAL_ERROR) throw e
            return cache?.readRoutes() ?: throw e
        }
        try {
            cache?.writeRoutes(routes)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // A cache write failure must not hide a successful network response.
        }
        return routes
    }

    override suspend fun getActiveRoute(): Route? = cache?.readActiveRoute()
    override suspend fun setActiveRoute(route: Route?) {
        val store = checkNotNull(cache) { "Routes cache is not configured" }
        check(store.writeActiveRoute(route)) { "Could not save active route" }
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
