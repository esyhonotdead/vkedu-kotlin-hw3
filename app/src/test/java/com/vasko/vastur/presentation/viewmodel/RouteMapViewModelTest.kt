package com.vasko.vastur.presentation.viewmodel

import com.vasko.vastur.domain.model.RoutePoint
import com.vasko.vastur.domain.model.Stops
import com.vasko.vastur.domain.repository.WalkingRouter
import com.vasko.vastur.presentation.state.RouteMapUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RouteMapViewModelTest {
    private val stops = listOf(9, 3, 7).map {
        Stops(it, "Stop $it", "", "", "", 55.0 + it / 100.0, 37.0)
    }

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun usesServerOrderAndKeepsRouterGeometry() = runTest {
        val points = stops.map { RoutePoint(it.latitude, it.longitude) }
        val path = points.take(1) + RoutePoint(55.08, 37.02) + points.drop(1)
        val vm = RouteMapViewModel(stops) { input ->
            assertEquals(points, input)
            path
        }
        advanceUntilIdle()
        assertEquals(RouteMapUiState.Ready(path), vm.uiState.value)
    }

    @Test
    fun networkResetIsRetriedOnce() = runTest {
        var calls = 0
        val vm = RouteMapViewModel(stops) { points ->
            if (++calls == 1) throw IOException()
            points
        }
        advanceUntilIdle()
        assertEquals(2, calls)
        assertEquals(RouteMapUiState.Ready(stops.map { RoutePoint(it.latitude, it.longitude) }), vm.uiState.value)

        var failures = 0
        val offline = RouteMapViewModel(stops) {
            failures++
            throw IOException()
        }
        advanceUntilIdle()
        assertEquals(2, failures)
        assertEquals(RouteMapUiState.Error, offline.uiState.value)
    }

    @Test
    fun invalidOrMissingStopsDoNotRequestRouting() = runTest {
        val router = WalkingRouter { throw AssertionError("Unexpected request") }
        for (list in listOf(
            emptyList(), stops.take(1), listOf(stops.first(), stops.first()),
            stops + stops.first().copy(latitude = Double.NaN),
            stops + stops.first().copy(longitude = 181.0)
        )) {
            assertEquals(RouteMapUiState.InvalidStops, RouteMapViewModel(list, router).uiState.value)
        }
    }

    @Test
    fun retriesEmptyResponseAndTimeoutWithoutParallelRequests() = runTest {
        var calls = 0
        val vm = RouteMapViewModel(stops) { points ->
            when (++calls) {
                1 -> emptyList()
                2 -> awaitCancellation()
                else -> points
            }
        }
        advanceUntilIdle()
        assertEquals(RouteMapUiState.Error, vm.uiState.value)
        vm.retry()
        vm.retry()
        advanceUntilIdle()
        assertEquals(RouteMapUiState.Error, vm.uiState.value)
        vm.retry()
        advanceUntilIdle()
        assertEquals(3, calls)
        assertEquals(RouteMapUiState.Ready(stops.map { RoutePoint(it.latitude, it.longitude) }), vm.uiState.value)
    }
}
