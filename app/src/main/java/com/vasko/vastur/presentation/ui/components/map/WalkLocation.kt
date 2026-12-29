package com.vasko.vastur.presentation.ui.components.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.vasko.vastur.domain.model.RoutePoint

internal data class WalkLocation(
    val position: RoutePoint?,
    val permitted: Boolean,
    val enabled: Boolean,
    val settings: () -> Unit
)

private fun Context.hasLocation() =
    checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission") // hasLocation checks the foreground permission before subscribing.
@Composable
internal fun rememberWalkLocation(): WalkLocation {
    val context = LocalContext.current
    val manager = remember(context) { checkNotNull(context.getSystemService(LocationManager::class.java)) }
    var permitted by remember { mutableStateOf(context.hasLocation()) }
    var enabled by remember { mutableStateOf(manager.isLocationEnabled) }
    var position by remember { mutableStateOf<RoutePoint?>(null) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        permitted = context.hasLocation()
    }
    LaunchedEffect(Unit) {
        if (!asked && !permitted) {
            asked = true
            request.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
        }
    }
    LifecycleResumeEffect(manager, permitted) {
        permitted = context.hasLocation()
        enabled = manager.isLocationEnabled
        val listener = object : LocationListener {
            override fun onLocationChanged(location: android.location.Location) {
                position = RoutePoint(location.latitude, location.longitude)
            }

            override fun onProviderDisabled(provider: String) {
                enabled = manager.isLocationEnabled
                if (!enabled) position = null
            }

            override fun onProviderEnabled(provider: String) {
                enabled = manager.isLocationEnabled
            }
        }
        if (permitted) {
            try {
                val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                    .filter { it in manager.allProviders }
                if (enabled) {
                    providers.mapNotNull { manager.getLastKnownLocation(it) }
                        .maxByOrNull { it.elapsedRealtimeNanos }
                        ?.takeIf { SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos < MAX_AGE_NS }
                        ?.let(listener::onLocationChanged)
                }
                for (provider in providers) {
                    manager.requestLocationUpdates(provider, 3000L, 5f, listener)
                }
            } catch (_: SecurityException) {
                permitted = false
            }
        }
        onPauseOrDispose { manager.removeUpdates(listener) }
    }
    return WalkLocation(position.takeIf { permitted && enabled }, permitted, enabled) {
        val intent = if (!permitted) {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
        } else {
            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        }
        context.startActivity(intent)
    }
}

private const val MAX_AGE_NS = 120_000_000_000L
