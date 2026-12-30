package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vasko.vastur.BuildConfig
import com.vasko.vastur.R
import com.vasko.vastur.presentation.state.METERS_IN_KILOMETER
import com.vasko.vastur.presentation.state.RouteDetailsUiState
import com.vasko.vastur.presentation.state.RouteMapUiState
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.MessageState
import com.vasko.vastur.presentation.ui.components.map.RouteMap
import com.vasko.vastur.presentation.ui.components.routes.CatalogNotice
import com.vasko.vastur.presentation.ui.format.routeMetricsText
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.viewmodel.AppViewModelFactory
import com.vasko.vastur.presentation.viewmodel.RouteDetailsViewModel
import com.vasko.vastur.presentation.viewmodel.RouteMapViewModel

const val ROUTE_NAME_MAX_LINES = 2

@Composable
fun RouteMapRoute(
    factory: AppViewModelFactory,
    detailsViewModel: RouteDetailsViewModel,
    onStarted: () -> Unit,
    onBack: () -> Unit
) {
    val state by detailsViewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(bottom = Dimens.SpacingSmall)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_back), stringResource(R.string.action_back))
            }
            Text(stringResource(R.string.map_title), style = MaterialTheme.typography.headlineMedium)
        }
        val details = state
        when {
            details is RouteDetailsUiState.Loading -> LoadingState()
            details !is RouteDetailsUiState.Success -> MessageState(
                title = stringResource(R.string.route_not_found_title),
                description = stringResource(R.string.route_not_found_description),
                onRetry = detailsViewModel::retry
            )
            BuildConfig.MAPKIT_API_KEY.isBlank() -> Text(
                stringResource(R.string.map_no_key), Modifier.padding(Dimens.SpacingMedium)
            )
            else -> {
                val model = viewModel<RouteMapViewModel> {
                    factory.createRouteMapViewModel(details.route.stops)
                }
                val mapState by model.uiState.collectAsStateWithLifecycle()
                RouteMapScreen(details, mapState, model::retry) { detailsViewModel.startRoute(onStarted) }
            }
        }
    }
}

@Composable
private fun RouteMapScreen(
    details: RouteDetailsUiState.Success,
    state: RouteMapUiState,
    onRetry: () -> Unit,
    onStart: () -> Unit
) {
    val route = details.route
    WalkMapLayout(
        modifier = Modifier.padding(horizontal = Dimens.SpacingMedium),
        title = {
            Text(
                text = route.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = ROUTE_NAME_MAX_LINES,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = routeMetricsText(
                    route.stops.size, route.metrics.durationMinutes,
                    route.metrics.distanceMeters / METERS_IN_KILOMETER
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        map = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = Dimens.SpacingSmall)
                    .clip(RoundedCornerShape(Dimens.CornerRadiusExtraLarge))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                if (state == RouteMapUiState.InvalidStops) {
                    Text(stringResource(R.string.map_invalid_stops), Modifier.padding(Dimens.SpacingMedium))
                } else {
                    RouteMap(route.stops, (state as? RouteMapUiState.Ready)?.path.orEmpty())
                    if (state == RouteMapUiState.Loading) LoadingState()
                }
            }
        },
        actions = {
            if (state == RouteMapUiState.Error) CatalogNotice(R.string.map_path_error, onRetry)
            if (state != RouteMapUiState.InvalidStops) RouteStartButton(details.startStatus, onStart)
        }
    )
}
