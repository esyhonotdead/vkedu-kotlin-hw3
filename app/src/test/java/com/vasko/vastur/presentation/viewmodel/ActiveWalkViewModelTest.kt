package com.vasko.vastur.presentation.viewmodel

import com.vasko.vastur.domain.model.RoutePoint
import com.vasko.vastur.presentation.state.RouteMapUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ActiveWalkViewModelTest {
    private val start = RoutePoint(55.750, 37.60)
    private val end = RoutePoint(55.751, 37.61)
    private val user = RoutePoint(55.750, 37.59)
    private val requests = mutableListOf<List<RoutePoint>>()

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun routesToCurrentTargetAndIgnoresSmallGpsChanges() = runTest {
        val model = ActiveWalkViewModel { requests.add(it); it }
        val stops = listOf(start, end)
        model.update(stops, null)
        advanceUntilIdle()
        assertNull(model.leg.value)
        assertEquals(RouteMapUiState.Ready(stops), model.remaining.value)
        model.update(stops, user)
        advanceUntilIdle()
        model.update(stops, user.copy(latitude = 55.75001))
        advanceUntilIdle()
        assertEquals(listOf(stops, listOf(user, start)), requests)
        val moved = user.copy(latitude = 55.752)
        model.update(stops, moved)
        advanceUntilIdle()
        assertEquals(listOf(moved, start), requests.last())
        model.update(listOf(end), moved)
        advanceUntilIdle()
        assertNull(model.remaining.value)
        assertEquals(listOf(moved, end), requests.last())
        model.update(listOf(end), null)
        assertNull(model.leg.value)
    }

    @Test
    fun atDestinationDoesNotRouteToSamePoint() = runTest {
        val model = ActiveWalkViewModel { error("Unexpected request") }
        model.update(listOf(end), end)
        advanceUntilIdle()
        assertEquals(RouteMapUiState.Ready(emptyList()), model.leg.value)
    }
}
