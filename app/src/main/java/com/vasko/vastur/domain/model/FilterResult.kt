package com.vasko.vastur.domain.model

data class FilterResult(
    val filters: List<RouteFilter>,
    val isStale: Boolean
)
