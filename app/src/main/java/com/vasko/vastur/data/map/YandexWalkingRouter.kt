package com.vasko.vastur.data.map

import com.vasko.vastur.domain.model.RoutePoint
import com.vasko.vastur.domain.repository.WalkingRouter
import com.yandex.mapkit.RequestPoint
import com.yandex.mapkit.RequestPointType
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.transport.TransportFactory
import com.yandex.mapkit.transport.masstransit.FitnessOptions
import com.yandex.mapkit.transport.masstransit.Route
import com.yandex.mapkit.transport.masstransit.RouteOptions
import com.yandex.mapkit.transport.masstransit.Session
import com.yandex.mapkit.transport.masstransit.TimeOptions
import com.yandex.runtime.Error
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class YandexWalkingRouter : WalkingRouter {
    private val router by lazy { TransportFactory.getInstance().createPedestrianRouter() }

    override suspend fun pathThrough(points: List<RoutePoint>): List<RoutePoint> =
        suspendCancellableCoroutine { continuation ->
            val waypoints = points.map {
                RequestPoint(Point(it.latitude, it.longitude), RequestPointType.WAYPOINT, null, null, null)
            }
            val listener = object : Session.RouteListener {
                override fun onMasstransitRoutes(routes: List<Route>) {
                    if (!continuation.isActive) return
                    val path = routes.firstOrNull()?.geometry?.points.orEmpty()
                    continuation.resume(path.map { RoutePoint(it.latitude, it.longitude) })
                }

                override fun onMasstransitRoutesError(error: Error) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(IOException(error.javaClass.simpleName))
                    }
                }
            }
            // The empty RouteOptions constructor leaves a required JNI field null.
            val options = RouteOptions(FitnessOptions())
            val session = router.requestRoutes(waypoints, TimeOptions(), options, listener)
            continuation.invokeOnCancellation { session.cancel() }
        }
}
