package com.vasko.vastur.presentation.screens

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vasko.vastur.R
import com.vasko.vastur.presentation.state.AppliedFilters
import com.vasko.vastur.presentation.state.RouteCardUi
import com.vasko.vastur.presentation.state.RouteListItem
import com.vasko.vastur.presentation.state.RoutesContent
import com.vasko.vastur.presentation.state.RoutesUiState
import com.vasko.vastur.presentation.state.WalkCardUi
import com.vasko.vastur.presentation.state.buildAppliedFilters
import com.vasko.vastur.presentation.state.buildRoutesContent
import com.vasko.vastur.presentation.state.label
import com.vasko.vastur.presentation.ui.components.AppTextField
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.MessageState
import com.vasko.vastur.presentation.ui.components.routes.CatalogNotice
import com.vasko.vastur.presentation.ui.components.routes.FiltersNotice
import com.vasko.vastur.presentation.ui.components.routes.RouteCard
import com.vasko.vastur.presentation.ui.components.routes.WalkCard
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.viewmodel.FiltersViewModel
import com.vasko.vastur.presentation.viewmodel.RoutesViewModel

private enum class RoutesSection {
    HEADER,
    LOADING,
    ERROR,
    EMPTY,
    HEADING
}

@Composable
fun RoutesRoute(
    routesViewModel: RoutesViewModel,
    filtersViewModel: FiltersViewModel,
    onFiltersClick: () -> Unit,
    onRouteClick: (Int) -> Unit
) {
    val routesState by routesViewModel.searchSource.collectAsStateWithLifecycle()
    val filtersState by filtersViewModel.uiState.collectAsStateWithLifecycle()
    val search by routesViewModel.search.collectAsStateWithLifecycle()
    LaunchedEffect(routesViewModel, filtersState) {
        routesViewModel.updateSearchFilters(filtersState)
    }
    val (query, criteria) = search
    val content = remember(routesState, filtersState, criteria, query) {
        buildRoutesContent(routesState, filtersState, criteria, query)
    }
    val appliedFilters = remember(filtersState, criteria) {
        buildAppliedFilters(filtersState, criteria)
    }

    RoutesScreen(
        query = query,
        appliedFilters = appliedFilters,
        content = content,
        onQueryChange = routesViewModel::updateQuery,
        onFiltersClick = onFiltersClick,
        onRouteClick = onRouteClick,
        onRetry = routesViewModel::retrySearch,
        notices = {
            val catalog = routesState
            if (catalog is RoutesUiState.Success) {
                if (catalog.isStale) {
                    CatalogNotice(R.string.routes_stale, routesViewModel::retrySearch)
                }
                FiltersNotice(filtersState) { filtersViewModel.loadFilters(forceRefresh = true) }
            }
        }
    )
}

@Composable
fun RoutesScreen(
    query: String,
    appliedFilters: AppliedFilters,
    content: RoutesContent,
    onQueryChange: (String) -> Unit,
    onFiltersClick: () -> Unit,
    onRouteClick: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    notices: @Composable () -> Unit = {}
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(Dimens.CardMinWidth),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Dimens.SpacingMedium,
            top = Dimens.SpacingSmall,
            end = Dimens.SpacingMedium,
            bottom = Dimens.SpacingVerySmall
        ),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
    ) {
        fullWidthItem(RoutesSection.HEADER) {
            Column {
                RoutesHeader(
                    query = query,
                    appliedFilters = appliedFilters,
                    onQueryChange = onQueryChange,
                    onFiltersClick = onFiltersClick
                )
                notices()
            }
        }
        when (content) {
            RoutesContent.Loading -> fullWidthItem(RoutesSection.LOADING) { LoadingState() }

            RoutesContent.Error -> fullWidthItem(RoutesSection.ERROR) {
                MessageState(
                    title = stringResource(R.string.state_error_title),
                    description = stringResource(R.string.state_error_description),
                    onRetry = onRetry
                )
            }

            is RoutesContent.Empty -> fullWidthItem(RoutesSection.EMPTY) {
                MessageState(
                    title = stringResource(R.string.routes_empty_title),
                    description = stringResource(
                        if (content.isFiltered) {
                            R.string.routes_not_found_description
                        } else {
                            R.string.routes_empty_description
                        }
                    )
                )
            }

            is RoutesContent.Success -> {
                fullWidthItem(RoutesSection.HEADING) {
                    RoutesHeading(isFiltered = content.isFiltered)
                }
                items(items = content.items, key = RouteListItem::key) { item ->
                    when (item) {
                        is RouteCardUi -> RouteCard(
                            card = item,
                            isCompact = content.isFiltered,
                            onClick = { onRouteClick(item.routeId) },
                            modifier = Modifier.padding(bottom = Dimens.SpacingCompact)
                        )

                        is WalkCardUi -> WalkCard(
                            card = item,
                            isCompact = content.isFiltered,
                            onClick = { onRouteClick(item.routeId) },
                            modifier = Modifier.padding(bottom = Dimens.SpacingCompact)
                        )
                    }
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
    appliedFilters: AppliedFilters,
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
        FiltersRow(city = appliedFilters.city, onFiltersClick = onFiltersClick)
        if (appliedFilters.hasOptions) {
            AppliedFilterChips(
                filters = appliedFilters,
                modifier = Modifier.padding(top = Dimens.SpacingSmall)
            )
        }
    }
}

@Composable
private fun RoutesHeading(isFiltered: Boolean) {
    Text(
        text = stringResource(
            if (isFiltered) R.string.routes_matching else R.string.routes_recommended
        ),
        modifier = Modifier.padding(
            top = if (isFiltered) Dimens.SpacingCompact else Dimens.SpacingVerySmall,
            bottom = if (isFiltered) Dimens.SpacingSmall else Dimens.SpacingCompact
        ),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun FiltersRow(city: String, onFiltersClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (city.isNotEmpty()) {
                Icon(
                    painter = painterResource(R.drawable.ic_location),
                    contentDescription = stringResource(R.string.filters_city),
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = city,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        FiltersButton(onClick = onFiltersClick)
    }
}

@Composable
private fun FiltersButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
            .clickable(role = Role.Button, onClick = onClick),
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
private fun AppliedFilterChips(filters: AppliedFilters, modifier: Modifier = Modifier) {
    val labels = filters.themes +
            filters.durations.map { stringResource(it.label) } +
            filters.transports
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
    ) {
        labels.forEach { label ->
            Surface(
                shape = RoundedCornerShape(Dimens.CornerRadiusSmall),
                color = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(
                        horizontal = Dimens.AppliedChipPadding,
                        vertical = Dimens.SpacingTiny
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
