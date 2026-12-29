package com.vasko.vastur.presentation.ui.components.map

import android.annotation.SuppressLint
import android.view.LayoutInflater
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.LineStyle
import com.yandex.mapkit.map.SizeChangedListener
import com.yandex.mapkit.map.TextStyle
import com.yandex.mapkit.mapview.MapView
import java.lang.ref.WeakReference

@Composable
internal fun RouteMap(
    stops: List<Stops>,
    path: List<RoutePoint>,
    activeIndex: Int? = null,
    remaining: List<RoutePoint> = emptyList(),
    position: RoutePoint? = null,
    cameraAction: Int = 0
) {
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
    val userLabel = stringResource(R.string.walk_location)
    DisposableEffect(view, position, colors, userLabel) {
        val objects = view.mapWindow.map.mapObjects
        val user = position?.let {
            objects.addPlacemark().apply {
                geometry = Point(it.latitude, it.longitude)
                zIndex = 3f
                setRoundMarker(context, colors, null)
                setText(
                    userLabel,
                    TextStyle().setPlacement(TextStyle.Placement.BOTTOM)
                        .setOffsetFromIcon(true).setOffset(3f)
                        .setColor(colors.onSurface.toArgb())
                        .setOutlineColor(colors.surface.toArgb()).setOutlineWidth(2f)
                )
            }
        }
        onDispose { if (user != null) objects.remove(user) }
    }
    LaunchedEffect(cameraAction) {
        if (cameraAction > 0 && position != null) {
            view.mapWindow.map.move(CameraPosition(Point(position.latitude, position.longitude), 16f, 0f, 0f))
        }
    }
    val overview = cameraAction.coerceAtMost(0)
    DisposableEffect(view, stops, path, colors, padding, activeIndex, remaining, overview) {
        val window = view.mapWindow
        val map = window.map
        val objects = map.mapObjects.addCollection()
        val points = stops.map { Point(it.latitude, it.longitude) }
        val line = path.map { Point(it.latitude, it.longitude) }
        val rest = remaining.map { Point(it.latitude, it.longitude) }
        if (rest.size > 1) {
            objects.addPolyline(Polyline(rest)).apply {
                setStrokeColor(colors.secondary.toArgb())
                style = LineStyle().setStrokeWidth(3f).setDashLength(6f).setGapLength(4f)
            }
        }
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
                if (activeIndex == null || activeIndex == index) {
                    setStopMarker(context, colors, index + 1, stop.name, stop.longitude > center)
                } else {
                    setRoundMarker(context, colors, index + 1)
                    opacity = if (index < activeIndex) 0.55f else 1f
                }
            }
        }

        // Include both the requested stops and any detours along the pedestrian path.
        val bounds = Geometry.fromPolyline(Polyline(points + line + rest))
        fun fit(width: Int, height: Int) {
            if (width <= 0 || height <= 0) return
            val inset = minOf(padding, minOf(width, height) / 4f)
            val vertical = if (activeIndex == null) inset else minOf(inset * 1.9f, height / 3f)
            val frame = ScreenRect(
                ScreenPoint(inset, vertical),
                ScreenPoint(width - inset, height - vertical)
            )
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
