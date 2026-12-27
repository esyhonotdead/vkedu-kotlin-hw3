package com.vasko.vastur.presentation.veiwmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.repository.RoutesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

const val SEARCH_DELAY_MILLIS = 300L

sealed interface RoutesUiState {
    data object Loading : RoutesUiState
    data object Empty : RoutesUiState

    data class Success(val routes: List<Route>) : RoutesUiState
    data object Error : RoutesUiState
}

sealed interface ActiveRouteUiState {
    data object Loading : ActiveRouteUiState
    data class Ready(val route: Route?) : ActiveRouteUiState
    data object Error : ActiveRouteUiState
}

class RoutesViewModel(
    private val repository: RoutesRepository,
    private val launchContext: kotlin.coroutines.CoroutineContext = kotlin.coroutines.EmptyCoroutineContext
) : ViewModel() {
    private val _uiState = MutableStateFlow<RoutesUiState>(RoutesUiState.Loading)

    val uiState: StateFlow<RoutesUiState> = _uiState.asStateFlow()

    private val _activeRouteState = MutableStateFlow<ActiveRouteUiState>(ActiveRouteUiState.Loading)
    val activeRouteState: StateFlow<ActiveRouteUiState> = _activeRouteState.asStateFlow()
    private var activeRouteJob: Job? = viewModelScope.launch(launchContext) {
        try {
            _activeRouteState.value = ActiveRouteUiState.Ready(repository.getActiveRoute())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _activeRouteState.value = ActiveRouteUiState.Error
        }
    }

    fun setActiveRoute(route: Route?) {
        val previous = activeRouteJob
        activeRouteJob = viewModelScope.launch(launchContext) {
            previous?.join()
            try {
                repository.setActiveRoute(route)
                _activeRouteState.value = ActiveRouteUiState.Ready(route)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _activeRouteState.value = ActiveRouteUiState.Error
            }
        }
    }

    private var loadJob: Job? = null
    private var city: String? = null
    private var name: String? = null
    private var tags: List<String>? = null

    init {
        loadRoutes()
    }

    fun loadRoutes() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch(launchContext) {
            _uiState.value = RoutesUiState.Loading

            try {
                val routes =
                    if (city == null && name == null && tags == null) repository.getRoutes() else repository.getRoutesByFilter(
                        city,
                        name,
                        tags
                    )
                _uiState.value =
                    if (routes.isEmpty()) RoutesUiState.Empty else RoutesUiState.Success(routes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = RoutesUiState.Error
            }
        }
    }

    fun searchRoutes(city: String? = null, name: String? = null, tags: List<String>? = null) {
        val newCity = city?.trim()?.takeIf { it.isNotEmpty() }
        val newName = name?.trim()?.takeIf { it.isNotEmpty() }
        val newTags = tags?.map { it.trim() }?.filter { it.isNotEmpty() }?.takeIf { it.isNotEmpty() }
        if (newCity == this.city && newName == this.name && newTags == this.tags) return

        this.city = newCity
        this.name = newName
        this.tags = newTags
        loadRoutes()
    }
}