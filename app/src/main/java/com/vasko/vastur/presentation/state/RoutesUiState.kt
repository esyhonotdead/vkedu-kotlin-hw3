package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route

sealed interface RoutesUiState {
    data object Loading : RoutesUiState
    data object Empty : RoutesUiState

    data class Success(val routes: List<Route>, val isStale: Boolean = false) : RoutesUiState
    data object Error : RoutesUiState
}
