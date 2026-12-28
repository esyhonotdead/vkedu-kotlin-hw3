package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.RouteFilter

sealed interface FiltersUiState {
    data object Loading : FiltersUiState
    data class Success(val filters: List<RouteFilter>, val isStale: Boolean) : FiltersUiState
    data object Error : FiltersUiState
}
