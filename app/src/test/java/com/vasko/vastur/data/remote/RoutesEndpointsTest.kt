package com.vasko.vastur.data.remote


import com.vasko.vastur.data.repository.CachedFilters
import com.vasko.vastur.data.repository.FilterCache
import com.vasko.vastur.data.repository.FiltersRepository
import com.vasko.vastur.data.repository.RoutesRepositoryImpl
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.model.Stops
import com.vasko.vastur.presentation.veiwmodel.RoutesUiState
import com.vasko.vastur.presentation.veiwmodel.RoutesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.ConcurrentLinkedQueue

class RoutesEndpointsTest {
    private val requests = ConcurrentLinkedQueue<Request>()
    private var responseCode = 200
    private var failNetwork = false

    private val api = Retrofit.Builder()
        .baseUrl("https://routes.test/")
        .client(
            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    if (failNetwork) throw java.io.IOException("offline")
                    val request = chain.request()
                    requests.add(request)
                    Response.Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(responseCode)
                        .message("OK")
                        .body(
                            (if (request.url.encodedPath == "/api/v1/filters") """[{"id":1,"name":"Walk","type":"transport"}]""" else routeResponse).toResponseBody(
                                "application/json".toMediaType()
                            )
                        )
                        .build()
                }
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RoutesApi::class.java)

    private val repository = RoutesRepositoryImpl(api)

    @Test
    fun getRoutes_sendsGetWithoutFiltersAndDecodesResponse() = runBlocking {
        val routes = repository.getRoutes()

        assertRequest("/api/v1/routes")
        val expectedRoute = Route(
            1,
            "Прогулка",
            "Москва",
            "route.jpg",
            "Маршрут по центру",
            listOf(2, 3),
            4,
            RouteMetrics(30, 1500),
            listOf("пешком"),
            listOf(Stops(10, "Парк", "park", "Остановка", "stop.jpg", 55.75, 37.62))
        )
        assertEquals(listOf(expectedRoute), routes)
    }

    @Test
    fun getRoutesByCity_sendsCityQuery() = runBlocking {
        repository.getRoutesByCity("Нижний Новгород")

        assertRequest("/api/v1/routes/city", mapOf("city" to "Нижний Новгород"))
    }

    @Test
    fun search_sendsAllFiltersUsingSingularTag() = runBlocking {
        repository.getRoutesByFilter(city = "Москва", name = "прогулка", tag = listOf("пешком"))

        assertRequest(
            "/api/v1/routes/search",
            mapOf("city" to "Москва", "name" to "прогулка", "tag" to "пешком"),
        )
    }

    @Test
    fun search_acceptsEachFilterOnItsOwn() = runBlocking {
        repository.getRoutesByFilter(city = "Москва")
        assertRequest("/api/v1/routes/search", mapOf("city" to "Москва"))

        repository.getRoutesByFilter(name = "прогулка")
        assertRequest("/api/v1/routes/search", mapOf("name" to "прогулка"))

        repository.getRoutesByFilter(tag = listOf("пешком"))
        assertRequest("/api/v1/routes/search", mapOf("tag" to "пешком"))
    }

    @Test
    fun search_omitsBlankFilters() = runBlocking {
        repository.getRoutesByFilter(city = "", name = " \t", tag = listOf("пешком"))

        assertRequest("/api/v1/routes/search", mapOf("tag" to "пешком"))
    }

    @Test
    fun getRoutesByCity_rejectsEmptyOrBlankCityBeforeMakingRequest() {
        for (city in listOf("", " \t")) {
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { repository.getRoutesByCity(city) }
            }
        }

        assertTrue(requests.isEmpty())
    }

    @Test
    fun search_rejectsMissingOrBlankFiltersBeforeMakingRequest() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.getRoutesByFilter() }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.getRoutesByFilter(city = " ", name = "", tag = listOf("\t")) }
        }

        assertTrue(requests.isEmpty())
    }

    @Test
    fun search_sendsMultipleTags() = runBlocking {
        repository.getRoutesByFilter(tag = listOf("пешком", "парк"));
        val request = requests.single(); assertEquals(
        "/api/v1/routes/search",
        request.url.encodedPath
    ); assertEquals(listOf("пешком", "парк"), request.url.queryParameterValues("tag"))
    }

    private fun assertRequest(path: String, query: Map<String, String> = emptyMap()) {
        val request = requests.single()
        requests.remove()
        assertEquals("GET", request.method)
        assertEquals(path, request.url.encodedPath)
        assertEquals(query.keys, request.url.queryParameterNames)
        for ((name, value) in query) {
            assertEquals(listOf(value), request.url.queryParameterValues(name))
        }
    }

    private val routeResponse = """
        [{"id":1,"name":"Прогулка","city":"Москва","imageUrl":"route.jpg","description":"Маршрут по центру","categoryIds":[2,3],"transportTypeId":4,"metrics":{"durationMinutes":30,"distanceMeters":1500},"highlights":["пешком"],"stops":[{"id":10,"name":"Парк","type":"park","description":"Остановка","imageUrl":"stop.jpg","latitude":55.75,"longitude":37.62}]}]
    """.trimIndent()

    private class MemoryFilterCache(var value: CachedFilters? = null) : FilterCache {
        override fun read(): CachedFilters? = value;
        override fun write(value: CachedFilters) {
            this.value = value
        }
    }

    @Test
    fun filters_decodeCacheAndForceRefresh() = runBlocking {
        val cache = MemoryFilterCache();
        val repo = FiltersRepository(api, cache) { 1000L };
        val first = repo.getFilters(); assertEquals(
        listOf(RouteFilter(1, "Walk", "transport")),
        first.filters
    ); assertEquals(false, first.isStale); assertEquals(
        1000L,
        cache.value?.savedAtMillis
    ); assertRequest("/api/v1/filters"); assertEquals(first, repo.getFilters()); assertTrue(
        requests.isEmpty()
    ); repo.getFilters(true); assertRequest("/api/v1/filters")
    }

    @Test
    fun filters_staleFallbackAndNoCacheError() = runBlocking {
        responseCode = 500;
        val cached = CachedFilters(listOf(RouteFilter(1, "old", "theme")), 0L);
        val cache = MemoryFilterCache(cached);
        val result = FiltersRepository(api, cache) { 86400000L }.getFilters(); assertEquals(
        cached.items,
        result.filters
    ); assertTrue(result.isStale); assertEquals(
        cached,
        cache.value
    ); assertRequest("/api/v1/filters"); assertThrows(retrofit2.HttpException::class.java) {
        runBlocking {
            FiltersRepository(
                api,
                MemoryFilterCache()
            ).getFilters()
        }
    }; assertRequest("/api/v1/filters")
    }

    @Test
    fun routesViewModel_searchRetry() = runBlocking {
        val vm = RoutesViewModel(RoutesRepositoryImpl(api), Dispatchers.Unconfined)
        withTimeout(5000) { vm.uiState.first { it is RoutesUiState.Success } }
        assertRequest("/api/v1/routes")
        vm.searchRoutes(city = " Moscow ", tags = listOf(" history ", " walk "))
        withTimeout(5000) { vm.uiState.first { it is RoutesUiState.Success } }
        val request = requests.poll()
        assertEquals("/api/v1/routes/search", request.url.encodedPath)
        assertEquals("Moscow", request.url.queryParameter("city"))
        assertEquals(listOf("history", "walk"), request.url.queryParameterValues("tag"))
        responseCode = 500
        vm.loadRoutes()
        withTimeout(5000) { vm.uiState.first { it is RoutesUiState.Error } }
        responseCode = 200
        vm.loadRoutes()
        withTimeout(5000) { vm.uiState.first { it is RoutesUiState.Success } }
        Unit
    }

    private class MemoryRoutesCache : com.vasko.vastur.data.repository.RoutesCache {
        var routes: List<Route>? = null
        var active: Route? = null
        var writeOk = true
        override suspend fun readRoutes(): List<Route>? = routes
        override suspend fun writeRoutes(routes: List<Route>): Boolean {
            if (writeOk) this.routes = routes
            return writeOk
        }

        override suspend fun readActiveRoute(): Route? = active
        override suspend fun writeActiveRoute(route: Route?): Boolean {
            if (writeOk) active = route
            return writeOk
        }
    }

    @Test
    fun routesCache_returnsLastListOffline() = runBlocking {
        val cache = MemoryRoutesCache()
        val repo = RoutesRepositoryImpl(api, cache)
        val fresh = repo.getRoutes()
        assertEquals(fresh, cache.routes)
        failNetwork = true
        assertEquals(fresh, repo.getRoutes())
        assertThrows(java.io.IOException::class.java) {
            runBlocking { RoutesRepositoryImpl(api, MemoryRoutesCache()).getRoutes() }
        }
        Unit
    }

    @Test
    fun activeRoute_isRestoredAndCleared() = runBlocking {
        val cache = MemoryRoutesCache()
        val repo = RoutesRepositoryImpl(api, cache)
        val selected = repo.getRoutes().first()
        repo.setActiveRoute(selected)
        assertEquals(selected, RoutesRepositoryImpl(api, cache).getActiveRoute())
        repo.setActiveRoute(null)
        org.junit.Assert.assertNull(repo.getActiveRoute())
    }

    @Test
    fun routesCache_fallsBackForServerErrorsButNotClientErrors() = runBlocking {
        val cache = MemoryRoutesCache()
        val repo = RoutesRepositoryImpl(api, cache)
        val fresh = repo.getRoutes()
        responseCode = 503
        assertEquals(fresh, repo.getRoutes())
        responseCode = 403
        assertThrows(retrofit2.HttpException::class.java) {
            runBlocking { repo.getRoutes() }
        }
        Unit
    }
}

