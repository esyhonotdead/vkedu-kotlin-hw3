package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.presentation.state.RoutesContent
import com.vasko.vastur.presentation.state.buildRoutesContent
import com.vasko.vastur.presentation.ui.components.AppTextField
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.MessageState
import com.vasko.vastur.presentation.ui.components.RouteCard
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.ui.theme.White
import com.vasko.vastur.presentation.veiwmodel.FiltersViewModel
import com.vasko.vastur.presentation.veiwmodel.RoutesViewModel
import com.vasko.vastur.presentation.veiwmodel.SEARCH_DELAY_MILLIS
import kotlinx.coroutines.delay

private enum class RoutesSection {
    HEADER,
    LOADING,
    ERROR,
    EMPTY,
    HEADING
}

@Composable
fun RoutesScreen(
    criteria: RouteCriteria,
    routesViewModel: RoutesViewModel,
    filtersViewModel: FiltersViewModel,
    onFiltersClick: () -> Unit,
    onRouteClick: (Int) -> Unit
) {
    val routesState by routesViewModel.uiState.collectAsStateWithLifecycle()
    val filtersState by filtersViewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    val isFiltered = !criteria.isEmpty() || query.isNotBlank()
    val content = buildRoutesContent(routesState, filtersState, isFiltered)

    LaunchedEffect(criteria, query) {
        delay(SEARCH_DELAY_MILLIS)
        routesViewModel.searchRoutes(city = criteria.city, name = query, tags = criteria.tags)
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(Dimens.CardMinWidth),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = Dimens.SpacingMedium,
            vertical = Dimens.SpacingSmall
        ),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
    ) {
        fullWidthItem(RoutesSection.HEADER) {
            RoutesHeader(
                query = query,
                criteria = criteria,
                onQueryChange = { query = it },
                onFiltersClick = onFiltersClick
            )
        }

        when (content) {
            RoutesContent.Loading -> fullWidthItem(RoutesSection.LOADING) { LoadingState() }

            RoutesContent.Error -> fullWidthItem(RoutesSection.ERROR) {
                MessageState(
                    title = stringResource(R.string.state_error_title),
                    description = stringResource(R.string.state_error_description),
                    onRetry = {
                        routesViewModel.loadRoutes()
                        filtersViewModel.loadFilters(forceRefresh = true)
                    }
                )
            }

            RoutesContent.Empty -> fullWidthItem(RoutesSection.EMPTY) {
                MessageState(
                    title = stringResource(R.string.routes_empty_title),
                    description = stringResource(R.string.routes_empty_description)
                )
            }

            RoutesContent.NotFound -> fullWidthItem(RoutesSection.EMPTY) {
                MessageState(
                    title = stringResource(R.string.routes_empty_title),
                    description = stringResource(R.string.routes_not_found_description)
                )
            }

            is RoutesContent.Success -> {
                fullWidthItem(RoutesSection.HEADING) {
                    RoutesHeading(isFiltered = isFiltered)
                }

                items(content.cards, key = { it.routeId }) { card ->
                    RouteCard(
                        card = card,
                        isFiltered = isFiltered,
                        onClick = { onRouteClick(card.routeId) },
                        modifier = Modifier.padding(bottom = Dimens.SpacingCompact)
                    )
                }
            }
        }
    }
}

private fun LazyGridScope.fullWidthItem(
    section: RoutesSection,
    content: @Composable () -> Unit
) {
    item(key = section, span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun RoutesHeader(
    query: String,
    criteria: RouteCriteria,
    onQueryChange: (String) -> Unit,
    onFiltersClick: () -> Unit
) {
    Column {
        Text(
            text = stringResource(R.string.routes_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        AppTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.routes_search_hint),
            modifier = Modifier.padding(top = Dimens.SpacingMedium, bottom = Dimens.SpacingSmall),
            trailingIcon = R.drawable.ic_search
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            SelectedCity(city = criteria.city, modifier = Modifier.weight(1f))
            FiltersButton(onClick = onFiltersClick)
        }
        SelectedFilters(names = criteria.tags)
    }
}

@Composable
private fun SelectedCity(city: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (city.isNotBlank()) {
            Icon(
                painter = painterResource(R.drawable.ic_location),
                contentDescription = stringResource(R.string.filters_city),
                tint = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = city.trim(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun FiltersButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_filter),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.filters_title),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedFilters(names: List<String>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
        names.forEach { name ->
            Text(
                text = name,
                modifier = Modifier
                    .padding(top = Dimens.SpacingSmall)
                    .background(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(Dimens.CornerRadiusSmall)
                    )
                    .padding(
                        horizontal = Dimens.AppliedChipPadding,
                        vertical = Dimens.SpacingTiny
                    ),
                style = MaterialTheme.typography.bodySmall,
                color = White
            )
        }
    }
}

@Composable
private fun RoutesHeading(isFiltered: Boolean) {
    val title = if (isFiltered) R.string.routes_matching else R.string.routes_recommended

    Text(
        text = stringResource(title),
        modifier = Modifier.padding(vertical = Dimens.SpacingSmall),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
}
