package com.vasko.vastur.presentation.viewmodel

import com.vasko.vastur.domain.model.FilterResult
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.model.Stops
import com.vasko.vastur.domain.repository.FiltersRepository
import com.vasko.vastur.domain.repository.RoutesRepository
import com.vasko.vastur.presentation.state.RouteDetailsUiState
import com.vasko.vastur.presentation.state.RouteStartStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

class RouteDetailsViewModelTest {
    private val selected = Route(
        id = 8,
        name = "Москва",
        city = "Москва",
        imageUrl = "cover.jpg",
        description = "Центр",
        categoryIds = listOf(3, 2, 1, 99),
        transportTypeId = 2,
        metrics = RouteMetrics(90, 3200),
        highlights = listOf("Парк"),
        stops = emptyList()
    )
    private val other = selected.copy(id = 1, name = "Другой маршрут")
    private val routes = TestRoutes()
    private var failFilters = false
    private var pendingFilters: CompletableDeferred<Unit>? = null

    private fun viewModel() = RouteDetailsViewModel(
        routeId = selected.id,
        routesRepository = routes,
        filtersRepository = object : FiltersRepository {
            override suspend fun getFilters(forceRefresh: Boolean): FilterResult {
                pendingFilters?.await()
                if (failFilters) throw IOException()
                return FilterResult(
                    listOf(
                        RouteFilter(1, "История", "theme"),
                        RouteFilter(2, "Пешком", "transport"),
                        RouteFilter(3, "Природа", "theme")
                    ),
                    isStale = false
                )
            }
        },
        launchContext = Dispatchers.Unconfined
    )

    private fun RouteDetailsViewModel.details() = uiState.value as RouteDetailsUiState.Success

    @Test
    fun load_selectsByIdAndPreservesThemeOrder() {
        val state = viewModel().details()
        assertEquals(selected, state.route)
        assertEquals(listOf("Природа", "История"), state.themes)
        assertNull(routes.active)
    }

    @Test
    fun load_missingIdDoesNotShowAnotherRoute() {
        routes.items = listOf(other)
        val vm = viewModel()
        assertEquals(RouteDetailsUiState.NotFound, vm.uiState.value)
        vm.startRoute()
        assertEquals(0, routes.writes)
        routes.items = listOf(selected)
        vm.retry()
        assertEquals(selected, vm.details().route)
    }

    @Test
    fun load_retriesAfterFailureAndToleratesMissingFilters() {
        routes.failRead = true
        val vm = viewModel()
        assertEquals(RouteDetailsUiState.Error, vm.uiState.value)
        routes.failRead = false
        failFilters = true
        vm.retry()
        assertEquals(selected, vm.details().route)
        assertEquals(emptyList<String>(), vm.details().themes)
    }

    @Test
    fun load_lateThemesDoNotBlockDetailsOrResetStartStatus() {
        val pending = CompletableDeferred<Unit>()
        pendingFilters = pending
        val vm = viewModel()
        assertEquals(selected, vm.details().route)
        vm.startRoute()
        pending.complete(Unit)
        assertEquals(listOf("Природа", "История"), vm.details().themes)
        assertEquals(RouteStartStatus.Active, vm.details().startStatus)
    }

    @Test
    fun start_savesOnlyOnceAndRestoresActiveRoute() {
        routes.active = other
        val vm = viewModel()
        assertEquals(RouteStartStatus.Idle, vm.details().startStatus)
        val pending = CompletableDeferred<Unit>()
        routes.pendingWrite = pending
        vm.startRoute()
        vm.startRoute()
        assertEquals(RouteStartStatus.Saving, vm.details().startStatus)
        pending.complete(Unit)
        assertEquals(selected, routes.active)
        assertEquals(RouteStartStatus.Active, vm.details().startStatus)
        val restored = viewModel()
        assertEquals(RouteStartStatus.Active, restored.details().startStatus)
        restored.startRoute()
        assertEquals(1, routes.writes)
    }

    @Test
    fun start_failedWriteKeepsDetailsAndAllowsRetry() {
        routes.failWrite = true
        val vm = viewModel()
        vm.startRoute()
        assertEquals(RouteStartStatus.Error, vm.details().startStatus)
        assertEquals(selected, vm.details().route)
        assertNull(routes.active)
        routes.failWrite = false
        vm.startRoute()
        assertEquals(RouteStartStatus.Active, vm.details().startStatus)
        assertEquals(selected, routes.active)
    }

    @Test
    fun progress_restoresByStopIdAndClearsOnFinish() = runBlocking {
        val stops = listOf(9, 2, 5).map { Stops(it, "Stop", "", "", "", 55.0, 37.0) }
        routes.items = listOf(selected.copy(stops = stops))
        val vm = viewModel()
        vm.startRoute()
        vm.advanceStop()
        assertEquals(2, routes.stopId)
        val restored = viewModel()
        assertEquals(1, restored.details().stopIndex)
        restored.finishRoute()
        assertNull(routes.active)
        assertEquals(0, restored.details().stopIndex)
        assertEquals(RouteStartStatus.Idle, restored.details().startStatus)
    }

    private inner class TestRoutes : RoutesRepository {
        var items = listOf(other, selected)
        var active: Route? = null
        var failRead = false
        var failWrite = false
        var writes = 0
        var pendingWrite: CompletableDeferred<Unit>? = null

        override suspend fun getRoutes(): List<Route> {
            if (failRead) throw IOException()
            return items
        }

        override suspend fun getActiveRoute(): Route? = active

        var stopId: Int? = null
        override suspend fun currentStopId() = stopId
        override suspend fun saveStopId(id: Int) { stopId = id }
        override suspend fun setActiveRoute(route: Route?) {
            writes++
            pendingWrite?.await()
            if (failWrite) throw IOException()
            active = route
        }

        override suspend fun getRoutesByCity(city: String): List<Route> = error("Unexpected query")

        override suspend fun getRoutesByFilter(
            city: String?,
            name: String?,
            tag: List<String>?
        ): List<Route> = error("Unexpected query")
    }
}
