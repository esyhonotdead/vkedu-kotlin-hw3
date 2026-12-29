package com.vasko.vastur.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vasko.vastur.domain.model.RoutePoint
import com.vasko.vastur.domain.repository.WalkingRouter
import com.vasko.vastur.presentation.state.RouteMapUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot

class ActiveWalkViewModel(private val router: WalkingRouter) : ViewModel() {
    private val _leg = MutableStateFlow<RouteMapUiState?>(null)
    val leg = _leg.asStateFlow()
    private val _remaining = MutableStateFlow<RouteMapUiState?>(null)
    val remaining = _remaining.asStateFlow()
    private var legJob: Job? = null
    private var restJob: Job? = null
    private var origin: RoutePoint? = null
    private var targets = emptyList<RoutePoint>()

    fun update(stops: List<RoutePoint>, position: RoutePoint?, retry: Boolean = false) {
        val changed = targets != stops
        if (changed || retry) {
            targets = stops
            restJob?.cancel()
            _remaining.value = null
            if (stops.size > 1) {
                _remaining.value = RouteMapUiState.Loading
                restJob = viewModelScope.launch { _remaining.value = router.buildWalkingPath(stops) }
            }
        }
        if (position == null || changed || retry) {
            legJob?.cancel()
            _leg.value = null
            origin = null
        }
        val target = stops.firstOrNull() ?: return
        if (position == null) return
        if (position.distanceTo(target) < ARRIVAL_METERS) {
            legJob?.cancel()
            origin = null
            _leg.value = RouteMapUiState.Ready(emptyList())
            return
        }
        if (origin?.let { it.distanceTo(position) < REROUTE_METERS } == true) return
        origin = position
        legJob?.cancel()
        _leg.value = RouteMapUiState.Loading
        legJob = viewModelScope.launch {
            _leg.value = router.buildWalkingPath(listOf(position, target))
        }
    }

    private fun RoutePoint.distanceTo(other: RoutePoint): Double {
        val dx = (longitude - other.longitude) * cos(latitude * PI / 180)
        return hypot(dx, latitude - other.latitude) * METERS_PER_DEGREE
    }

    private companion object {
        const val METERS_PER_DEGREE = 111_195
        const val ARRIVAL_METERS = 10
        const val REROUTE_METERS = 35
    }
}
