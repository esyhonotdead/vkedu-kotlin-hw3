package com.vasko.vastur.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteDuration
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.repository.RoutesRepository
import com.vasko.vastur.presentation.state.FiltersUiState
import com.vasko.vastur.presentation.state.RoutesUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@OptIn(ExperimentalCoroutinesApi::class)
class RoutesViewModelTest {
    private val route = Route(
        1, "Старый город", "Москва", "", "", listOf(1), 6,
        RouteMetrics(45, 2000), emptyList(), emptyList()
    )
    private val requests = mutableListOf<String?>()
    private lateinit var pending: Continuation<List<Route>>
    private val repository = object : RoutesRepository {
        override suspend fun getRoutes() = listOf(route)
        override suspend fun getActiveRoute(): Route? = null
        override suspend fun currentStopId(): Int? = null
        override suspend fun saveStopId(id: Int) = Unit
        override suspend fun setActiveRoute(route: Route?) = Unit
        override suspend fun getRoutesByCity(city: String) = error("Unexpected city request")

        override suspend fun getRoutesByFilter(
            city: String?, name: String?, tag: List<String>?
        ): List<Route> {
            requests += name
            return if (name == "Старый") suspendCoroutine { pending = it } else emptyList()
        }
    }

    @Test
    fun search_debouncesAndIgnoresLateResultsAfterQueryChanges() = runTest {
        val vm =
            RoutesViewModel(repository, SavedStateHandle(), StandardTestDispatcher(testScheduler))
        advanceUntilIdle()
        vm.updateQuery("Стар")
        advanceTimeBy(300)
        vm.updateQuery(" Старый ")
        advanceTimeBy(349)
        assertTrue(requests.isEmpty())
        advanceTimeBy(2)
        assertEquals(listOf("Старый"), requests)
        vm.updateQuery("Новый")
        advanceUntilIdle()
        pending.resume(listOf(route))
        advanceUntilIdle()
        assertEquals(listOf("Старый", "Новый"), requests)
        assertEquals(RoutesUiState.Success(emptyList()), vm.searchSource.value)
        assertEquals(RoutesUiState.Success(listOf(route)), vm.uiState.value)
        vm.updateQuery(" ")
        assertEquals(vm.uiState.value, vm.searchSource.value)
    }

    @Test
    fun localCriteria_doNotSendPartialCityOrMutuallyExclusiveTags() = runTest {
        val vm =
            RoutesViewModel(repository, SavedStateHandle(), StandardTestDispatcher(testScheduler))
        advanceUntilIdle()
        vm.updateSearchFilters(
            FiltersUiState.Success(
                listOf(RouteFilter(1, "История", "theme"), RouteFilter(6, "Пешком", "transport")),
                isStale = false
            )
        )
        vm.applyFilters(
            RouteCriteria(
                city = "моск",
                themeIds = setOf(1, 2),
                transportIds = setOf(6, 7),
                durations = setOf(RouteDuration.UP_TO_HOUR)
            )
        )
        advanceUntilIdle()
        assertTrue(requests.isEmpty())
        assertEquals(1, vm.search.value.countMatches(vm.searchSource.value))
    }
}
