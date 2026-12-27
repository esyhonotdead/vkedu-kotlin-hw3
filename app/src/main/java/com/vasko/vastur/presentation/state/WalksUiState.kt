package com.vasko.vastur.presentation.state

import com.vasko.vastur.domain.model.Walk

sealed interface WalksUiState {
    data object Loading : WalksUiState
    data class Success(val walks: List<Walk>) : WalksUiState
    data object Error : WalksUiState
}
