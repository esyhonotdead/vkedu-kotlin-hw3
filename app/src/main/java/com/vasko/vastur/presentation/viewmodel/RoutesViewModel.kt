package com.vasko.vastur.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteDuration
import com.vasko.vastur.domain.model.RouteSearchRequest
import com.vasko.vastur.domain.repository.RoutesRepository
import com.vasko.vastur.presentation.state.ActiveRouteUiState
import com.vasko.vastur.presentation.state.CatalogSearch
import com.vasko.vastur.presentation.state.FiltersUiState
import com.vasko.vastur.presentation.state.RoutesUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

class RoutesViewModel(
    private val repository: RoutesRepository,
    private val savedStateHandle: SavedStateHandle,
    private val launchContext: CoroutineContext = EmptyCoroutineContext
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
    private val _search = MutableStateFlow(
        CatalogSearch(
            query = savedStateHandle[QUERY_KEY] ?: "",
            criteria = RouteCriteria(
                city = savedStateHandle[CITY_KEY] ?: "",
                themeIds = savedStateHandle.get<IntArray>(THEMES_KEY)?.toSet().orEmpty(),
                transportIds = savedStateHandle.get<IntArray>(TRANSPORTS_KEY)?.toSet().orEmpty(),
                durations = savedStateHandle.get<Array<String>>(DURATIONS_KEY)?.let { names ->
                    RouteDuration.entries.filter { it.name in names }.toSet()
                }.orEmpty()
            )
        )
    )
    val search = _search.asStateFlow()

    // Home and the filter draft always use the full catalog in uiState.
    private val _searchSource = MutableStateFlow<RoutesUiState>(RoutesUiState.Loading)
    val searchSource = _searchSource.asStateFlow()
    private var filters: FiltersUiState = FiltersUiState.Loading
    private var request: RouteSearchRequest? = null
    private var searchJob: Job? = null

    init {
        loadRoutes()
    }

    fun loadRoutes() {
        loadJob?.cancel()
        searchJob?.cancel()
        _uiState.value = RoutesUiState.Loading
        _searchSource.value = RoutesUiState.Loading
        loadJob = viewModelScope.launch(launchContext) {
            try {
                val result = repository.getCatalog()
                ensureActive()
                _uiState.value = if (result.routes.isEmpty() && !result.isStale) {
                    RoutesUiState.Empty
                } else {
                    RoutesUiState.Success(result.routes, result.isStale)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                _uiState.value = RoutesUiState.Error
            }
            refreshSearch(force = true)
        }
    }

    fun updateSearchFilters(state: FiltersUiState) {
        filters = state
        refreshSearch()
    }

    fun retrySearch() {
        val catalog = uiState.value
        if (request == null || catalog !is RoutesUiState.Success || catalog.isStale) {
            loadRoutes()
        } else {
            refreshSearch(force = true)
        }
    }

    private fun refreshSearch(debounce: Boolean = false, force: Boolean = false) {
        val catalog = uiState.value
        if (catalog == RoutesUiState.Loading) return
        val routes = (catalog as? RoutesUiState.Success)?.routes.orEmpty()
        val next = search.value.serverRequest(routes, filters)
        if (!force && request == next) return
        request = next
        searchJob?.cancel()
        if (next == null || catalog is RoutesUiState.Success && catalog.isStale) {
            _searchSource.value = catalog
            return
        }

        _searchSource.value = RoutesUiState.Loading
        searchJob = viewModelScope.launch(launchContext) {
            if (debounce) delay(SEARCH_DELAY_MS)
            val result = try {
                RoutesUiState.Success(repository.search(next))
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                when (catalog) {
                    is RoutesUiState.Success -> catalog.copy(isStale = true)
                    RoutesUiState.Empty -> RoutesUiState.Success(emptyList(), isStale = true)
                    else -> RoutesUiState.Error
                }
            } catch (_: Exception) {
                RoutesUiState.Error
            }
            ensureActive()
            _searchSource.value = result
        }
    }

    fun updateQuery(query: String) {
        savedStateHandle[QUERY_KEY] = query
        _search.value = search.value.copy(query = query)
        refreshSearch(debounce = query.isNotBlank())
    }

    fun applyFilters(criteria: RouteCriteria) {
        val applied = criteria.copy(city = criteria.city.trim())
        savedStateHandle[CITY_KEY] = applied.city
        savedStateHandle[THEMES_KEY] = applied.themeIds.toIntArray()
        savedStateHandle[TRANSPORTS_KEY] = applied.transportIds.toIntArray()
        savedStateHandle[DURATIONS_KEY] = applied.durations.map { it.name }.toTypedArray()
        _search.value = search.value.copy(criteria = applied)
        refreshSearch()
    }

    private companion object {
        const val SEARCH_DELAY_MS = 350L
        const val QUERY_KEY = "catalog_query"
        const val CITY_KEY = "catalog_city"
        const val THEMES_KEY = "catalog_themes"
        const val TRANSPORTS_KEY = "catalog_transports"
        const val DURATIONS_KEY = "catalog_durations"
    }
}
