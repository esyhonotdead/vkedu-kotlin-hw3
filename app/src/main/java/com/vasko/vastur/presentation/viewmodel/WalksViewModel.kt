package com.vasko.vastur.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.domain.repository.WalksRepository
import com.vasko.vastur.presentation.state.WalksUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WalksViewModel(private val repository: WalksRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<WalksUiState>(WalksUiState.Loading)
    val uiState: StateFlow<WalksUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadWalks()
    }

    fun loadWalks() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = WalksUiState.Loading
            try {
                _uiState.value = WalksUiState.Success(repository.getWalks())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = WalksUiState.Error
            }
        }
    }
}
