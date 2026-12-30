package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.presentation.state.METERS_IN_KILOMETER
import com.vasko.vastur.presentation.state.RouteDetailsUiState
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.MessageState
import com.vasko.vastur.presentation.ui.components.auth.CatWithMapIllustration
import com.vasko.vastur.presentation.ui.format.durationText
import com.vasko.vastur.presentation.ui.format.formattedString
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.viewmodel.RouteDetailsViewModel

@Composable
fun WalkCompletedRoute(details: RouteDetailsViewModel, onHome: () -> Unit) {
    val state by details.uiState.collectAsStateWithLifecycle()
    when (val current = state) {
        is RouteDetailsUiState.Success -> WalkCompletedScreen(current.route, onHome)
        RouteDetailsUiState.Loading -> LoadingState()
        else -> MessageState(
            title = stringResource(R.string.state_error_title),
            description = stringResource(R.string.state_error_description),
            onRetry = details::retry
        )
    }
}

@Composable
fun WalkCompletedScreen(route: Route, onHome: () -> Unit) {
    val isLandscape = isWalkLandscape()
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = Dimens.SpacingMedium, vertical = Dimens.SpacingSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
    ) {
        if (isLandscape) {
            CatWithMapIllustration(Modifier.weight(1f).size(204.dp))
        }
        WalkSummary(route, onHome, isLandscape, Modifier.weight(2f))
    }
}

@Composable
private fun WalkSummary(route: Route, onHome: () -> Unit, isLandscape: Boolean, modifier: Modifier) {
    val spacing = if (isLandscape) Dimens.SpacingSmall else Dimens.SpacingMedium
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = if (isLandscape) Dimens.SpacingSmall else Dimens.SpacingExtraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterVertically)
        ) {
            if (!isLandscape) CatWithMapIllustration(Modifier.size(204.dp))
            Text(
                text = stringResource(R.string.walk_completed),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.walk_completed_caption),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.walk_completed_name, route.name),
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(Dimens.CornerRadiusSmall))
                    .padding(horizontal = Dimens.SpacingSmall, vertical = Dimens.SpacingVerySmall),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(Dimens.CornerRadiusExtraLarge),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(Dimens.BorderWidth, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.SpacingSmall, vertical = if (isLandscape) Dimens.SpacingSmall else Dimens.SpacingExpanded),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall)
                ) {
                    WalkMetric(
                        formattedString(R.string.route_distance, route.metrics.distanceMeters / METERS_IN_KILOMETER),
                        stringResource(R.string.walk_distance),
                        Modifier.weight(1f)
                    )
                    WalkMetric(
                        durationText(route.metrics.durationMinutes),
                        stringResource(R.string.walk_duration),
                        Modifier.weight(1f)
                    )
                    WalkMetric(
                        route.stops.size.toString(),
                        stringResource(R.string.walk_stops),
                        Modifier.weight(1f)
                    )
                }
            }
        }
        RouteActionButton(
            text = stringResource(R.string.walk_return_home),
            outlined = true,
            onClick = onHome
        )
    }
}

@Composable
private fun WalkMetric(value: String, label: String, modifier: Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall)
    ) {
        Text(value, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
