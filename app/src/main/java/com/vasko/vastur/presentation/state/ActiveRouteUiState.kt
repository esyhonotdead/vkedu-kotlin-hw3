package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Route

sealed interface ActiveRouteUiState {
    data object Loading : ActiveRouteUiState
    data class Ready(val route: Route?) : ActiveRouteUiState
    data object Error : ActiveRouteUiState
}
