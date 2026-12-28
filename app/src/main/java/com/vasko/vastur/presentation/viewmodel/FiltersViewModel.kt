package com.vasko.vastur.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.domain.repository.FiltersRepository
import com.vasko.vastur.presentation.state.FiltersUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

class FiltersViewModel(
    private val repository: FiltersRepository,
    private val launchContext: CoroutineContext = EmptyCoroutineContext
) : ViewModel() {
    private val _uiState = MutableStateFlow<FiltersUiState>(FiltersUiState.Loading)
    val uiState: StateFlow<FiltersUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadFilters()
    }

    fun loadFilters(forceRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch(launchContext) {
            val previous = _uiState.value as? FiltersUiState.Success
            if (previous == null) _uiState.value = FiltersUiState.Loading
            try {
                val result = repository.getFilters(forceRefresh)
                _uiState.value = FiltersUiState.Success(result.filters, result.isStale)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = previous?.copy(isStale = true) ?: FiltersUiState.Error
            }
        }
    }
}
