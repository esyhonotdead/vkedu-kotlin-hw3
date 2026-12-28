package com.vasko.vastur.domain.model

data class RouteMetrics(
    val durationMinutes: Int,
    val distanceMeters: Int
)

data class Stops(
    val id: Int,
    val name: String,
    val type: String,
    val description: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double
)

data class Route(
    val id: Int,
    val name: String,
    val city: String,
    val imageUrl: String,
    val description: String,
    val categoryIds: List<Int>,
    val transportTypeId: Int,
    val metrics: RouteMetrics,
    val highlights: List<String>,
    val stops: List<Stops>
)