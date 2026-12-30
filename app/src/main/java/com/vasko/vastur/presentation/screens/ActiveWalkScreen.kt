package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vasko.vastur.BuildConfig
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.RoutePoint
import com.vasko.vastur.presentation.state.RouteDetailsUiState
import com.vasko.vastur.presentation.state.RouteMapUiState
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.map.RouteMap
import com.vasko.vastur.presentation.ui.components.map.WalkLocation
import com.vasko.vastur.presentation.ui.components.map.rememberWalkLocation
import com.vasko.vastur.presentation.ui.components.routes.CatalogNotice
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.viewmodel.ActiveWalkViewModel
import com.vasko.vastur.presentation.viewmodel.RouteDetailsViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun ActiveWalkRoute(
    details: RouteDetailsViewModel,
    model: ActiveWalkViewModel,
    onBack: () -> Unit,
    onFinish: () -> Unit,
    onComplete: () -> Unit
) {
    val state by details.uiState.collectAsStateWithLifecycle()
    var camera by remember { mutableIntStateOf(0) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun save(afterFinish: (() -> Unit)? = null) {
        if (saving) return
        saving = true
        failed = false
        scope.launch {
            try {
                if (afterFinish != null) {
                    details.finishRoute()
                    afterFinish()
                } else {
                    details.advanceStop()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                failed = true
            } finally {
                saving = false
            }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.walk_confirm)) },
            text = { Text(stringResource(R.string.walk_confirm_message)) },
            confirmButton = {
                TextButton(onClick = { confirm = false; save(onFinish) }) {
                    Text(stringResource(R.string.walk_finish), color = MaterialTheme.colorScheme.onSurface)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) {
                    Text(stringResource(R.string.walk_continue), color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()
            .padding(horizontal = Dimens.SpacingMedium, vertical = Dimens.SpacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
    ) {
        WalkHeader(onBack) { camera = minOf(camera, 0) - 1 }
        val current = state as? RouteDetailsUiState.Success
        if (current == null) {
            if (state == RouteDetailsUiState.Loading) LoadingState()
            else CatalogNotice(R.string.state_error_title, details::retry)
            return@Column
        }

        val stops = current.route.stops
        val index = current.stopIndex
        val stop = stops.getOrNull(index)

        val targets = remember(stops, index) {
            stops.drop(index).map { RoutePoint(it.latitude, it.longitude) }
        }

        val valid = stop != null && stops.all { RoutePoint(it.latitude, it.longitude).isValid }
        val location = if (valid && BuildConfig.MAPKIT_API_KEY.isNotBlank()) rememberWalkLocation() else null
        val leg by model.leg.collectAsStateWithLifecycle()
        val rest by model.remaining.collectAsStateWithLifecycle()
        if (location != null) {
            LaunchedEffect(targets, location.position) {
                model.update(targets, location.position)
            }
        }

        WalkMapLayout(
            title = {
                Text(
                    current.route.name,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            map = {
                if (location != null) {
                    WalkMap(current, location, leg, rest, camera) { camera = maxOf(camera, 0) + 1 }
                } else {
                    Text(stringResource(if (valid) R.string.map_no_key else R.string.map_invalid_stops))
                }
            },
            actions = {
                if (location != null) {
                    WalkNotices(location, leg, rest) {
                        model.update(targets, location.position, retry = true)
                    }
                }
                WalkStopCard(
                    current = current,
                    saving = saving,
                    failed = failed,
                    onFinish = { confirm = true },
                    onArrive = { save(if (index == stops.lastIndex) onComplete else null) }
                )
            }
        )
    }
}

@Composable
private fun WalkStopCard(
    current: RouteDetailsUiState.Success,
    saving: Boolean,
    failed: Boolean,
    onFinish: () -> Unit,
    onArrive: () -> Unit
) {
    val stops = current.route.stops
    val index = current.stopIndex
    val stop = stops.getOrNull(index)
    Surface(shape = RoundedCornerShape(Dimens.CornerRadiusExtraLarge)) {
        Column(Modifier.padding(Dimens.SpacingMedium), verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
            if (stop != null) {
                Text(stringResource(R.string.walk_stop_number, index + 1, stops.size),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                Text(stop.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(stringResource(if (index == 0) R.string.walk_first else R.string.walk_next),
                    style = MaterialTheme.typography.bodySmall)
            }
            if (failed) Text(stringResource(R.string.walk_save_error), color = MaterialTheme.colorScheme.error)
            RouteActionButton(
                text = stringResource(R.string.walk_finish),
                outlined = true,
                onClick = if (saving) null else onFinish
            )
            if (stop != null) {
                RouteActionButton(
                    text = stringResource(R.string.walk_arrived),
                    outlined = false,
                    onClick = if (saving) null else onArrive
                )
            }
        }
    }
}

@Composable
private fun WalkHeader(onBack: () -> Unit, onOverview: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(Dimens.IconSizeLarge)) {
            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.action_back))
        }
        Text(stringResource(R.string.walk_title), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        Box {
            IconButton(onClick = { expanded = true }) {
                Icon(Icons.Default.MoreVert, stringResource(R.string.walk_menu))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(text = { Text(stringResource(R.string.walk_overview)) },
                    onClick = { expanded = false; onOverview() })
            }
        }
    }
}

@Composable
private fun WalkMap(
    current: RouteDetailsUiState.Success,
    location: WalkLocation,
    leg: RouteMapUiState?,
    rest: RouteMapUiState?,
    camera: Int,
    center: () -> Unit
) {
    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(Dimens.CornerRadiusExtraLarge))) {
        RouteMap(
            stops = current.route.stops,
            path = (leg as? RouteMapUiState.Ready)?.path.orEmpty(),
            activeIndex = current.stopIndex,
            remaining = (rest as? RouteMapUiState.Ready)?.path.orEmpty(),
            position = location.position,
            cameraAction = camera
        )
        Surface(Modifier.padding(Dimens.SpacingSmall), shape = CircleShape) {
            Text(stringResource(R.string.route_active), Modifier.padding(Dimens.SpacingSmall),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
        if (location.position != null) {
            IconButton(onClick = center, modifier = Modifier.align(Alignment.BottomEnd)
                .padding(end = Dimens.SpacingMedium, bottom = Dimens.SpacingExtraLarge)
                .background(MaterialTheme.colorScheme.surface, CircleShape)) {
                Icon(Icons.Default.MyLocation, stringResource(R.string.walk_center))
            }
        }
        if (leg == RouteMapUiState.Loading || rest == RouteMapUiState.Loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun WalkNotices(
    location: WalkLocation,
    leg: RouteMapUiState?,
    rest: RouteMapUiState?,
    onRetry: () -> Unit
) {
    if (!location.permitted || !location.enabled) {
        TextButton(onClick = location.settings) {
            Text(stringResource(if (!location.permitted) R.string.walk_permission else R.string.walk_location_settings),
                color = MaterialTheme.colorScheme.onSurface)
        }
    } else if (location.position == null) {
        Text(stringResource(R.string.walk_locating), style = MaterialTheme.typography.bodySmall)
    }
    if (leg == RouteMapUiState.Error || rest == RouteMapUiState.Error) {
        CatalogNotice(R.string.map_path_error, onRetry)
    }
}
