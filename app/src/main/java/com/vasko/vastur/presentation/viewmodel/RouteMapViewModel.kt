package com.vasko.vastur.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.domain.model.RoutePoint
import com.vasko.vastur.domain.model.Stops
import com.vasko.vastur.domain.repository.WalkingRouter
import com.vasko.vastur.presentation.state.RouteMapUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException

class RouteMapViewModel(
    stops: List<Stops>,
    private val router: WalkingRouter
) : ViewModel() {
    private val points = stops.map { RoutePoint(it.latitude, it.longitude) }
    private val _uiState = MutableStateFlow<RouteMapUiState>(RouteMapUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        if (points.any { !it.isValid } || points.distinct().size < 2) {
            _uiState.value = RouteMapUiState.InvalidStops
        } else {
            buildPath()
        }
    }

    fun retry() {
        if (uiState.value == RouteMapUiState.Error) buildPath()
    }

    private fun buildPath() {
        _uiState.value = RouteMapUiState.Loading
        viewModelScope.launch {
            val path = try {
                withTimeoutOrNull(TIMEOUT_MS) {
                    try {
                        router.pathThrough(points)
                    } catch (_: IOException) {
                        // MapKit can reset its network connection during the first map load.
                        delay(RETRY_DELAY_MS)
                        router.pathThrough(points)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
            _uiState.value = if (path != null && path.size >= 2 && path.all { it.isValid }) {
                RouteMapUiState.Ready(path)
            } else {
                RouteMapUiState.Error
            }
        }
    }

    private companion object {
        const val RETRY_DELAY_MS = 1_000L
        const val TIMEOUT_MS = 35_000L
    }
}
