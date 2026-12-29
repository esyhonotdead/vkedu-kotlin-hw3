package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.RoutePoint

sealed interface RouteMapUiState {
    data object Loading : RouteMapUiState
    data object InvalidStops : RouteMapUiState
    data object Error : RouteMapUiState
    data class Ready(val path: List<RoutePoint>) : RouteMapUiState
}
