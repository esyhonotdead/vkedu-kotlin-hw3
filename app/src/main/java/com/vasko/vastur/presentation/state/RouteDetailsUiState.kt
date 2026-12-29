package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route

sealed interface RouteDetailsUiState {
    data object Loading : RouteDetailsUiState
    data object NotFound : RouteDetailsUiState
    data object Error : RouteDetailsUiState

    data class Success(
        val route: Route,
        val themes: List<String>,
        val startStatus: RouteStartStatus = RouteStartStatus.Idle,
        val stopIndex: Int = 0
    ) : RouteDetailsUiState
}

enum class RouteStartStatus {
    Idle, Saving, Active, Error
}
