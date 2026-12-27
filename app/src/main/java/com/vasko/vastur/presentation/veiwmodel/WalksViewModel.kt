package com.vasko.vastur.presentation.veiwmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.domain.model.Walk
import com.vasko.vastur.domain.repository.WalksRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WalksUiState {
    data object Loading : WalksUiState
    data class Success(val walks: List<Walk>) : WalksUiState
    data object Error : WalksUiState
}

class WalksViewModel(private val repository: WalksRepository) : ViewModel() {
    private val _state = MutableStateFlow<WalksUiState>(WalksUiState.Loading)
    val state: StateFlow<WalksUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadWalks()
    }

    fun loadWalks() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = WalksUiState.Loading
            try {
                _state.value = WalksUiState.Success(repository.getWalks())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.value = WalksUiState.Error
            }
        }
    }
}
