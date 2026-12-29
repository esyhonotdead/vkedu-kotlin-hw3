package com.vasko.vastur.data.repository

import com.vasko.vastur.data.cache.RoutesCache
import com.vasko.vastur.data.remote.RoutesApi
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteSearchRequest
import com.vasko.vastur.domain.model.RoutesResult
import com.vasko.vastur.domain.repository.RoutesRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection

class RoutesRepositoryImpl(
    private val api: RoutesApi,
    private val cache: RoutesCache? = null
) : RoutesRepository {
    override suspend fun getRoutes(): List<Route> = getCatalog().routes

    override suspend fun getCatalog(): RoutesResult {
        val routes = try {
            api.getRoutes()
        } catch (e: IOException) {
            return RoutesResult(cache?.readRoutes() ?: throw e, isStale = true)
        } catch (e: HttpException) {
            if (e.code() < HttpURLConnection.HTTP_INTERNAL_ERROR) throw e
            return RoutesResult(cache?.readRoutes() ?: throw e, isStale = true)
        }
        try {
            cache?.writeRoutes(routes)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // A cache write failure must not hide a successful network response.
        }
        return RoutesResult(routes)
    }

    override suspend fun getRouteById(id: Int): Route? {
        val cached = try {
            cache?.readRoutes()?.firstOrNull { it.id == id }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        return cached ?: super.getRouteById(id)
    }

    override suspend fun getActiveRoute(): Route? = cache?.readActiveRoute()
    override suspend fun currentStopId() = cache?.currentStopId()
    override suspend fun saveStopId(id: Int) = checkNotNull(cache).saveStopId(id)

    override suspend fun setActiveRoute(route: Route?) {
        val store = checkNotNull(cache) { "Routes cache is not configured" }
        check(store.writeActiveRoute(route)) { "Could not save active route" }
    }

    override suspend fun search(request: RouteSearchRequest): List<Route> = try {
        super.search(request)
    } catch (e: HttpException) {
        if (e.code() < HttpURLConnection.HTTP_INTERNAL_ERROR) throw e
        throw IOException("Route search unavailable", e)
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
