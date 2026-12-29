package com.vasko.vastur.presentation.ui.components.map

import android.annotation.SuppressLint
import android.view.LayoutInflater
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleStartEffect
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.RoutePoint
import com.vasko.vastur.domain.model.Stops
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.yandex.mapkit.ScreenPoint
import com.yandex.mapkit.ScreenRect
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.geometry.Polyline
import com.yandex.mapkit.map.LineStyle
import com.yandex.mapkit.map.SizeChangedListener
import com.yandex.mapkit.mapview.MapView
import java.lang.ref.WeakReference

@Composable
internal fun RouteMap(stops: List<Stops>, path: List<RoutePoint>) {
    val context = LocalContext.current
    val padding = with(LocalDensity.current) { Dimens.SpacingHuge.toPx() }
    val view = remember(context) {
        // AndroidView supplies the layout constraints. The XML enables texture rendering for clipping.
        @SuppressLint("InflateParams")
        val mapView = LayoutInflater.from(context).inflate(R.layout.route_map, null) as MapView
        mapView.mapWindow.map.setPoiLimit(0)
        mapView
    }
    val description = stringResource(R.string.map_accessibility, stops.joinToString { it.name })
    AndroidView(
        factory = { view },
        modifier = Modifier.fillMaxSize(),
        update = { it.contentDescription = description }
    )
    LifecycleStartEffect(view) {
        view.onStart()
        onStopOrDispose { view.onStop() }
    }

    val colors = MaterialTheme.colorScheme
    DisposableEffect(view, stops, path, colors, padding) {
        val window = view.mapWindow
        val map = window.map
        val objects = map.mapObjects.addCollection()
        val points = stops.map { Point(it.latitude, it.longitude) }
        val line = path.map { Point(it.latitude, it.longitude) }
        if (line.isNotEmpty()) {
            objects.addPolyline(Polyline(line)).apply {
                setStrokeColor(colors.secondary.toArgb())
                style = LineStyle().setStrokeWidth(4f)
                    .setOutlineColor(colors.surface.toArgb())
                    .setOutlineWidth(1f)
            }
        }
        val center = (points.minOf { it.longitude } + points.maxOf { it.longitude }) / 2
        stops.forEachIndexed { index, stop ->
            objects.addPlacemark().apply {
                geometry = points[index]
                zIndex = 1f
                setStopMarker(context, colors, index + 1, stop.name, stop.longitude > center)
            }
        }

        // Include both the requested stops and any detours along the pedestrian path.
        val bounds = Geometry.fromPolyline(Polyline(points + line))
        fun fit(width: Int, height: Int) {
            if (width <= 0 || height <= 0) return
            val inset = minOf(padding, minOf(width, height) / 4f)
            val frame = ScreenRect(ScreenPoint(inset, inset), ScreenPoint(width - inset, height - inset))
            map.move(map.cameraPosition(bounds, frame))
        }
        val listener = SizeChangedListener { _, width, height -> fit(width, height) }
        val reference = WeakReference(listener)
        window.addSizeChangedListener(reference)
        fit(window.width(), window.height())
        onDispose {
            window.removeSizeChangedListener(reference)
            java.lang.ref.Reference.reachabilityFence(listener)
            map.mapObjects.remove(objects)
        }
    }
}
