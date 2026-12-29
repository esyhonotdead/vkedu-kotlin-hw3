package com.vasko.vastur.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteFilterType
import com.vasko.vastur.domain.repository.FiltersRepository
import com.vasko.vastur.domain.repository.RoutesRepository
import com.vasko.vastur.presentation.state.RouteDetailsUiState
import com.vasko.vastur.presentation.state.RouteStartStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

class RouteDetailsViewModel(
    private val routeId: Int,
    private val routesRepository: RoutesRepository,
    private val filtersRepository: FiltersRepository,
    private val launchContext: CoroutineContext = EmptyCoroutineContext
) : ViewModel() {
    private val _uiState = MutableStateFlow<RouteDetailsUiState>(RouteDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadRoute()
    }

    fun retry() {
        if (_uiState.value == RouteDetailsUiState.Error ||
            _uiState.value == RouteDetailsUiState.NotFound
        ) {
            loadRoute()
        }
    }

    private fun loadRoute() {
        _uiState.value = RouteDetailsUiState.Loading
        viewModelScope.launch(launchContext) {
            val themes = async { loadThemes() }
            val details = try {
                loadDetails()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                RouteDetailsUiState.Error
            }
            _uiState.value = details
            if (details !is RouteDetailsUiState.Success) {
                themes.cancel()
                return@launch
            }

            val themesById = themes.await()
            val names = details.route.categoryIds.mapNotNull { themesById[it]?.name }
            _uiState.update { state ->
                if (state is RouteDetailsUiState.Success) state.copy(themes = names) else state
            }
        }
    }

    private suspend fun loadDetails(): RouteDetailsUiState {
        val route = routesRepository.getRouteById(routeId) ?: return RouteDetailsUiState.NotFound
        val active = routesRepository.getActiveRoute()?.id == route.id
        val current = if (active) routesRepository.currentStopId() else null
        return RouteDetailsUiState.Success(
            stopIndex = route.stops.indexOfFirst { it.id == current }.coerceAtLeast(0),
            route = route,
            themes = emptyList(),
            startStatus = if (active) RouteStartStatus.Active else RouteStartStatus.Idle
        )
    }

    private suspend fun loadThemes(): Map<Int, RouteFilter> = try {
        filtersRepository.getFilters().filters
            .filter { it.type == RouteFilterType.THEME }
            .associateBy(RouteFilter::id)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        emptyMap()
    }

    fun startRoute(onStarted: () -> Unit = {}) {
        val details = _uiState.value as? RouteDetailsUiState.Success ?: return
        if (details.startStatus == RouteStartStatus.Saving) return
        if (details.startStatus == RouteStartStatus.Active) {
            onStarted()
            return
        }

        _uiState.value = details.copy(startStatus = RouteStartStatus.Saving)
        viewModelScope.launch(launchContext) {
            val status = try {
                routesRepository.setActiveRoute(details.route)
                RouteStartStatus.Active
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                RouteStartStatus.Error
            }
            _uiState.update { state ->
                if (state is RouteDetailsUiState.Success) state.copy(startStatus = status) else state
            }
            if (status == RouteStartStatus.Active) onStarted()
        }
    }

    suspend fun advanceStop() {
        val details = uiState.value as? RouteDetailsUiState.Success ?: return
        check(details.startStatus == RouteStartStatus.Active)
        val next = details.stopIndex + 1
        routesRepository.saveStopId(details.route.stops[next].id)
        _uiState.update { if (it is RouteDetailsUiState.Success) it.copy(stopIndex = next) else it }
    }

    suspend fun finishRoute() {
        routesRepository.setActiveRoute(null)
        _uiState.update { state ->
            if (state is RouteDetailsUiState.Success) state.copy(startStatus = RouteStartStatus.Idle, stopIndex = 0)
            else state
        }
    }
}
