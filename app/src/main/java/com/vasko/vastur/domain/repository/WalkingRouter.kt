package com.vasko.vastur.domain.repository

import com.vasko.vastur.domain.model.RoutePoint

fun interface WalkingRouter {
    suspend fun pathThrough(points: List<RoutePoint>): List<RoutePoint>
}
