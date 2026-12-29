package com.vasko.vastur.domain.model

data class RoutesResult(val routes: List<Route>, val isStale: Boolean = false)
