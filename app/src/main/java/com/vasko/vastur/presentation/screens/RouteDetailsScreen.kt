package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.model.Stops
import com.vasko.vastur.presentation.state.METERS_IN_KILOMETER
import com.vasko.vastur.presentation.state.RouteDetailsUiState
import com.vasko.vastur.presentation.state.RouteStartStatus
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.MessageState
import com.vasko.vastur.presentation.ui.components.routes.RoutePhoto
import com.vasko.vastur.presentation.ui.components.routes.usablePhotoUrl
import com.vasko.vastur.presentation.ui.format.listText
import com.vasko.vastur.presentation.ui.format.routeMetricsText
import com.vasko.vastur.presentation.ui.theme.AppTheme
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.ui.theme.bodyRegular
import com.vasko.vastur.presentation.ui.theme.labelRegular
import com.vasko.vastur.presentation.viewmodel.AppViewModelFactory
import com.vasko.vastur.presentation.viewmodel.RouteDetailsViewModel

@Composable
fun RouteDetailsRoute(
    factory: AppViewModelFactory,
    routeId: Int,
    onBack: () -> Unit,
    onOpenMap: (() -> Unit)? = null
) {
    val detailsViewModel = viewModel<RouteDetailsViewModel>(key = "route-details-$routeId") {
        factory.createRouteDetailsViewModel(routeId)
    }
    val state by detailsViewModel.uiState.collectAsStateWithLifecycle()

    RouteDetailsScreen(
        state = state,
        onBack = onBack,
        onRetry = detailsViewModel::retry,
        onStartRoute = detailsViewModel::startRoute,
        onOpenMap = onOpenMap
    )
}

@Composable
fun RouteDetailsScreen(
    state: RouteDetailsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onStartRoute: () -> Unit,
    onOpenMap: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = Dimens.SpacingMedium)
    ) {
        if (state !is RouteDetailsUiState.Success) {
            RouteIconButton(
                icon = R.drawable.route_ic_back,
                description = stringResource(R.string.action_back),
                onClick = onBack
            )
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                when (state) {
                    RouteDetailsUiState.Loading -> LoadingState()
                    RouteDetailsUiState.NotFound -> MessageState(
                        title = stringResource(R.string.route_not_found_title),
                        description = stringResource(R.string.route_not_found_description),
                        onRetry = onRetry
                    )

                    else -> MessageState(
                        title = stringResource(R.string.state_error_title),
                        description = stringResource(R.string.state_error_description),
                        onRetry = onRetry
                    )
                }
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            RouteDetailsCard(state, onBack)
        }

        Column(
            modifier = Modifier.padding(vertical = Dimens.SpacingSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingTiny)
        ) {
            if (onOpenMap != null) {
                RouteActionButton(
                    text = stringResource(R.string.route_open_map),
                    outlined = true,
                    onClick = onOpenMap
                )
            }
            if (state.startStatus == RouteStartStatus.Error) {
                Text(
                    text = stringResource(R.string.route_start_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            val startLabel = when (state.startStatus) {
                RouteStartStatus.Idle -> R.string.route_start
                RouteStartStatus.Saving -> R.string.route_start_saving
                RouteStartStatus.Active -> R.string.route_active
                RouteStartStatus.Error -> R.string.action_retry
            }
            val canStart = state.startStatus == RouteStartStatus.Idle ||
                    state.startStatus == RouteStartStatus.Error
            RouteActionButton(
                text = stringResource(startLabel),
                outlined = false,
                onClick = if (canStart) onStartRoute else null
            )
        }
    }
}

@Composable
private fun RouteDetailsCard(state: RouteDetailsUiState.Success, onBack: () -> Unit) {
    val route = state.route
    val shape = RoundedCornerShape(Dimens.CornerRadiusCard)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                Dimens.BorderWidthThick,
                MaterialTheme.colorScheme.outline,
                shape
            )
    ) {
        RouteHeader(route, onBack)

        Column(
            modifier = Modifier.padding(Dimens.SpacingMedium),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingExpanded)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall)
            ) {
                Text(
                    text = route.name,
                    style = MaterialTheme.typography.headlineMedium
                )

                if (state.themes.isNotEmpty()) {
                    Text(
                        text = listText(state.themes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = routeMetricsText(
                        stopsCount = route.stops.size,
                        durationMinutes = route.metrics.durationMinutes,
                        distanceKilometers = route.metrics.distanceMeters / METERS_IN_KILOMETER
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (route.description.isNotBlank()) {
                RouteBodyText(route.description)
            }
            if (route.highlights.isNotEmpty()) {
                RouteHighlights(route.highlights)
            }
            if (route.stops.isNotEmpty()) {
                RouteStops(route.stops)
            }
        }
    }
}

@Composable
private fun RouteHeader(route: Route, onBack: () -> Unit) {
    var isFavorite by rememberSaveable(route.id) {
        mutableStateOf(false)
    }

    Box(modifier = RouteDetailsModifiers.routeCover) {
        RoutePhoto(route.imageUrl, Modifier.fillMaxSize())

        RouteIconButton(
            icon = R.drawable.route_ic_back,
            description = stringResource(R.string.action_back),
            modifier = Modifier
                .align(Alignment.TopStart)
                .then(RouteDetailsModifiers.headerButtonInset),
            onClick = onBack
        )

        RouteIconButton(
            icon = R.drawable.nav_ic_favorites,
            description = stringResource(
                if (isFavorite) {
                    R.string.route_remove_favorite
                } else {
                    R.string.route_add_favorite
                }
            ),
            tint = if (isFavorite) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .then(RouteDetailsModifiers.headerButtonInset),
            onClick = {
                isFavorite = !isFavorite
            }
        )
    }
}

@Composable
private fun RouteIconButton(
    icon: Int,
    description: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(Dimens.IconButtonSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = HEADER_BUTTON_ALPHA))
            .border(
                Dimens.BorderWidth,
                MaterialTheme.colorScheme.outline,
                CircleShape
            )
            .clickable(
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = description,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(Dimens.IconSizeMedium)
        )
    }
}

@Composable
private fun RouteHighlights(highlights: List<String>) {
    Column {
        Text(
            text = stringResource(R.string.route_highlights_title),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(Dimens.SpacingVerySmall))

        highlights.forEach { highlight ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingTiny),
                modifier = Modifier.padding(start = Dimens.SpacingSmall)
            ) {
                RouteBodyText(stringResource(R.string.route_bullet))

                RouteBodyText(highlight)
            }
        }
    }
}

@Composable
private fun RouteStops(stops: List<Stops>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall)
    ) {
        Text(
            text = stringResource(R.string.route_stops_title),
            style = MaterialTheme.typography.titleMedium
        )

        stops.forEachIndexed { index, stop ->
            val icon = when (index) {
                0 -> R.drawable.route_ic_start
                stops.lastIndex -> R.drawable.route_ic_end
                else -> R.drawable.route_ic_stop
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall)
            ) {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.IconSizeMedium)
                )

                RouteBodyText(stop.name, Modifier.weight(1f))
                usablePhotoUrl(stop.imageUrl)?.let { url ->
                    RoutePhoto(
                        imageUrl = url,
                        modifier = Modifier
                            .size(Dimens.IconButtonSize)
                            .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteBodyText(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = text,
        style = MaterialTheme.typography.bodyRegular,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun RouteActionButton(
    text: String,
    outlined: Boolean,
    onClick: (() -> Unit)?
) {
    val shape = RoundedCornerShape(Dimens.CornerRadiusMedium)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.ButtonHeight)
            .clip(shape)
            .background(
                if (outlined) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
            .then(
                if (outlined) {
                    Modifier.border(
                        Dimens.BorderWidthThick,
                        MaterialTheme.colorScheme.primary,
                        shape
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = onClick != null,
                role = Role.Button,
                onClick = { onClick?.invoke() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelRegular,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private const val HEADER_BUTTON_ALPHA = 0.94f

private class RouteDetailsModifiers private constructor() {
    companion object {
        val routeCover = Modifier
            .fillMaxWidth()
            .aspectRatio(380f / 268f)
        val headerButtonInset = Modifier.padding(14.dp)
    }
}

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 892,
)
@Composable
private fun RouteDetailsPreview() {
    val route = Route(
        id = 1,
        name = "Прогулка по центру",
        city = "Москва",
        imageUrl = "",
        description = "Пешая прогулка по историческому центру Москвы.",
        categoryIds = emptyList(),
        transportTypeId = 6,
        metrics = RouteMetrics(durationMinutes = 45, distanceMeters = 2400),
        highlights = listOf("Историческая архитектура", "Места для фотографий"),
        stops = listOf(
            Stops(1, "Театральная площадь", "start", "", "", 0.0, 0.0),
            Stops(2, "Красная площадь", "end", "", "", 0.0, 0.0)
        )
    )
    AppTheme {
        RouteDetailsScreen(
            state = RouteDetailsUiState.Success(route, listOf("История", "Архитектура")),
            onBack = {},
            onRetry = {},
            onStartRoute = {}
        )
    }
}
