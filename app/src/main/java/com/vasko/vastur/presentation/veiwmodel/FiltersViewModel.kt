package com.vasko.vastur.presentation.veiwmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.data.repository.FiltersRepository
import com.vasko.vastur.domain.model.RouteFilter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface FiltersUiState {
    data object Loading : FiltersUiState
    data class Success(val filters: List<RouteFilter>, val isStale: Boolean) : FiltersUiState
    data object Error : FiltersUiState
}

class FiltersViewModel(
    private val repository: FiltersRepository,
    private val launchContext: kotlin.coroutines.CoroutineContext = kotlin.coroutines.EmptyCoroutineContext
) : ViewModel() {
    private val _state = MutableStateFlow<FiltersUiState>(FiltersUiState.Loading)
    val state = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadFilters()
    }

    fun loadFilters(forceRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch(launchContext) {
            _state.value = FiltersUiState.Loading
            try {
                val result = repository.getFilters(forceRefresh)
                _state.value = FiltersUiState.Success(result.filters, result.isStale)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = FiltersUiState.Error
            }
        }
    }
}
