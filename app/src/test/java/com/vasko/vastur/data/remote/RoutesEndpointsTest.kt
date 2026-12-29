package com.vasko.vastur.data.remote

import androidx.lifecycle.SavedStateHandle
import com.vasko.vastur.data.cache.CachedFilters
import com.vasko.vastur.data.cache.FilterCache
import com.vasko.vastur.data.repository.FiltersRepositoryImpl
import com.vasko.vastur.data.repository.RoutesRepositoryImpl
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteDuration
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.model.Stops
import com.vasko.vastur.presentation.state.FiltersUiState
import com.vasko.vastur.presentation.state.RoutesUiState
import com.vasko.vastur.presentation.viewmodel.RoutesViewModel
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
        val repo = FiltersRepositoryImpl(api, cache) { 1000L };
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
        val result = FiltersRepositoryImpl(api, cache) { 86400000L }.getFilters(); assertEquals(
        cached.items,
        result.filters
    ); assertTrue(result.isStale); assertEquals(
        cached,
        cache.value
    ); assertRequest("/api/v1/filters"); assertThrows(retrofit2.HttpException::class.java) {
        runBlocking {
            FiltersRepositoryImpl(
                api,
                MemoryFilterCache()
            ).getFilters()
        }
    }; assertRequest("/api/v1/filters")
    }

    @Test
    fun routesViewModel_restoresSavedQueryAndAppliedFilters() = runBlocking {
        val handle = SavedStateHandle()
        val vm = RoutesViewModel(repository, handle, Dispatchers.Unconfined)
        val criteria = RouteCriteria(
            city = "Москва",
            themeIds = setOf(2, 3),
            transportIds = setOf(4),
            durations = setOf(RouteDuration.UP_TO_HOUR, RouteDuration.TWO_HOURS)
        )
        vm.updateQuery("Прогулка")
        vm.applyFilters(criteria)
        val restored = RoutesViewModel(repository, handle, Dispatchers.Unconfined)
        assertEquals("Прогулка", restored.search.value.query)
        assertEquals(criteria, restored.search.value.criteria)
        withTimeout(5000) {
            vm.uiState.first { it is RoutesUiState.Success }
            restored.uiState.first { it is RoutesUiState.Success }
        }
        Unit
    }

    @Test
    fun routesViewModel_searchesByNameCityAndTagsWithoutReplacingCatalog() = runBlocking {
        val vm = loadedViewModel()
        val catalog = vm.uiState.value
        vm.updateSearchFilters(
            FiltersUiState.Success(
                listOf(RouteFilter(2, "История", "theme"), RouteFilter(4, "Пешком", "transport")),
                isStale = false
            )
        )
        vm.updateQuery(" прогул ")
        vm.applyFilters(
            RouteCriteria(
                city = " Москва ",
                themeIds = setOf(2),
                transportIds = setOf(4)
            )
        )
        vm.awaitSearch()
        val url = requests.remove().url
        assertEquals("/api/v1/routes/search", url.encodedPath)
        assertEquals("Москва", url.queryParameter("city"))
        assertEquals("прогул", url.queryParameter("name"))
        assertEquals(listOf("История", "Пешком"), url.queryParameterValues("tag"))
        assertEquals(catalog, vm.uiState.value)
        assertEquals(1, vm.search.value.countMatches(vm.uiState.value))

        vm.updateQuery("")
        vm.awaitSearch()
        requests.remove()
        vm.applyFilters(RouteCriteria(city = "Москва"))
        vm.awaitSearch()
        assertRequest("/api/v1/routes/city", mapOf("city" to "Москва"))
        vm.applyFilters(RouteCriteria())
        assertEquals(catalog, vm.searchSource.value)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun search_fallsBackOnServerErrorAndRetriesSameRequest() = runBlocking {
        val vm = loadedViewModel()
        responseCode = 503
        vm.applyFilters(RouteCriteria(city = "Москва"))
        assertTrue(vm.awaitSearch().isStale)
        assertRequest("/api/v1/routes/city", mapOf("city" to "Москва"))
        responseCode = 200
        vm.retrySearch()
        assertTrue(!vm.awaitSearch().isStale)
        assertRequest("/api/v1/routes/city", mapOf("city" to "Москва"))
        responseCode = 400
        vm.retrySearch()
        withTimeout(5000) { vm.searchSource.first { it == RoutesUiState.Error } }
        Unit
    }

    private suspend fun loadedViewModel(): RoutesViewModel {
        val vm = RoutesViewModel(repository, SavedStateHandle(), Dispatchers.Unconfined)
        vm.awaitSearch()
        assertRequest("/api/v1/routes")
        return vm
    }

    private suspend fun RoutesViewModel.awaitSearch(): RoutesUiState.Success = withTimeout(5000) {
        searchSource.first { it is RoutesUiState.Success } as RoutesUiState.Success
    }

    private class MemoryRoutesCache : com.vasko.vastur.data.cache.RoutesCache {
        var routes: List<Route>? = null
        var active: Route? = null
        var writeOk = true
        override suspend fun readRoutes(): List<Route>? = routes
        override suspend fun writeRoutes(routes: List<Route>): Boolean {
            if (writeOk) this.routes = routes
            return writeOk
        }

        override suspend fun readActiveRoute(): Route? = active
        override suspend fun currentStopId(): Int? = null
        override suspend fun saveStopId(id: Int) = Unit
        override suspend fun writeActiveRoute(route: Route?): Boolean {
            if (writeOk) active = route
            return writeOk
        }
    }

    @Test
    fun getRouteById_usesCachedRouteAndFetchesMissingIds() = runBlocking {
        val cache = MemoryRoutesCache()
        val repo = RoutesRepositoryImpl(api, cache)
        val route = checkNotNull(repo.getRouteById(1))
        assertRequest("/api/v1/routes")
        assertEquals(1, route.id)
        assertEquals(route, repo.getRouteById(1))
        assertTrue(requests.isEmpty())
        org.junit.Assert.assertNull(repo.getRouteById(2))
        assertRequest("/api/v1/routes")
    }

    @Test
    fun routesCache_returnsLastListOffline() = runBlocking {
        val cache = MemoryRoutesCache()
        val repo = RoutesRepositoryImpl(api, cache)
        val fresh = repo.getRoutes()
        assertEquals(fresh, cache.routes)
        failNetwork = true
        val cached = repo.getCatalog()
        assertTrue(cached.isStale)
        assertEquals(fresh, cached.routes)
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
