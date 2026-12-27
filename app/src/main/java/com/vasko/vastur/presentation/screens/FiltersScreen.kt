package com.vasko.vastur.presentation.screens

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteFilterType
import com.vasko.vastur.presentation.ui.components.AppTextField
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.MessageState
import com.vasko.vastur.presentation.ui.components.PrimaryButton
import com.vasko.vastur.presentation.ui.components.SecondaryButton
import com.vasko.vastur.presentation.ui.components.matchesText
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.ui.theme.White
import com.vasko.vastur.presentation.veiwmodel.FiltersUiState
import com.vasko.vastur.presentation.veiwmodel.FiltersViewModel
import com.vasko.vastur.presentation.veiwmodel.RoutesUiState
import com.vasko.vastur.presentation.veiwmodel.RoutesViewModel
import com.vasko.vastur.presentation.veiwmodel.SEARCH_DELAY_MILLIS
import kotlinx.coroutines.delay

@Composable
fun FiltersScreen(
    initialCriteria: RouteCriteria,
    filtersViewModel: FiltersViewModel,
    routesViewModel: RoutesViewModel,
    onBackClick: () -> Unit,
    onApplyClick: (RouteCriteria) -> Unit
) {
    val filtersState by filtersViewModel.state.collectAsStateWithLifecycle()
    val routesState by routesViewModel.uiState.collectAsStateWithLifecycle()

    var city by rememberSaveable { mutableStateOf(initialCriteria.city) }
    var themes by rememberSaveable { mutableStateOf(initialCriteria.themes) }
    var transport by rememberSaveable { mutableStateOf(initialCriteria.transport) }
    val criteria = RouteCriteria(city, themes, transport)

    LaunchedEffect(criteria) {
        delay(SEARCH_DELAY_MILLIS)
        routesViewModel.searchRoutes(city = criteria.city, tags = criteria.tags)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FiltersHeader(onBackClick = onBackClick)

        when (val state = filtersState) {
            FiltersUiState.Loading -> LoadingState()

            FiltersUiState.Error -> MessageState(
                title = stringResource(R.string.state_error_title),
                description = stringResource(R.string.state_error_description),
                onRetry = { filtersViewModel.loadFilters(forceRefresh = true) }
            )

            is FiltersUiState.Success -> {
                if (state.filters.isEmpty()) {
                    MessageState(
                        title = stringResource(R.string.filters_empty_title),
                        description = stringResource(R.string.filters_empty_description),
                        onRetry = { filtersViewModel.loadFilters(forceRefresh = true) }
                    )
                } else {
                    FiltersContent(
                        filters = state.filters,
                        criteria = criteria,
                        matchesCount = countMatches(routesState),
                        onCityChange = { city = it },
                        onThemeClick = { name ->
                            themes = if (name in themes) themes - name else themes + name
                        },
                        onTransportClick = { name ->
                            transport = if (name == transport) null else name
                        },
                        onResetClick = {
                            city = ""
                            themes = emptySet()
                            transport = null
                        },
                        onApplyClick = { onApplyClick(criteria) }
                    )
                }
            }
        }
    }
}

private fun countMatches(routesState: RoutesUiState): Int? =
    when (routesState) {
        is RoutesUiState.Success -> routesState.routes.size
        RoutesUiState.Empty -> 0
        else -> null
    }

@Composable
private fun FiltersHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.padding(
            start = Dimens.SpacingTiny,
            top = Dimens.SpacingVerySmall,
            bottom = Dimens.SpacingCompact
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.size(Dimens.IconSizeLarge)) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = stringResource(R.string.action_back)
            )
        }
        Text(
            text = stringResource(R.string.filters_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun FiltersContent(
    filters: List<RouteFilter>,
    criteria: RouteCriteria,
    matchesCount: Int?,
    onCityChange: (String) -> Unit,
    onThemeClick: (String) -> Unit,
    onTransportClick: (String) -> Unit,
    onResetClick: () -> Unit,
    onApplyClick: () -> Unit
) {
    val orientation = LocalConfiguration.current.orientation

    if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            FilterSections(filters, criteria, onCityChange, onThemeClick, onTransportClick)
            FilterActions(matchesCount, onResetClick, onApplyClick)
        }
    } else {
        Column {
            FilterSections(
                filters = filters,
                criteria = criteria,
                onCityChange = onCityChange,
                onThemeClick = onThemeClick,
                onTransportClick = onTransportClick,
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            )
            FilterActions(matchesCount, onResetClick, onApplyClick)
        }
    }
}

@Composable
private fun FilterSections(
    filters: List<RouteFilter>,
    criteria: RouteCriteria,
    onCityChange: (String) -> Unit,
    onThemeClick: (String) -> Unit,
    onTransportClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
    ) {
        SectionTitle(R.string.filters_city)
        AppTextField(
            value = criteria.city,
            onValueChange = onCityChange,
            placeholder = stringResource(R.string.filters_city_hint),
            modifier = Modifier.padding(bottom = Dimens.SpacingSmall)
        )

        SectionTitle(R.string.filters_theme)
        FilterChips(
            filters = filters.filter { it.type == RouteFilterType.THEME },
            selectedNames = criteria.themes,
            onClick = onThemeClick
        )

        SectionTitle(R.string.filters_transport)
        FilterChips(
            filters = filters.filter { it.type == RouteFilterType.TRANSPORT },
            selectedNames = setOfNotNull(criteria.transport),
            onClick = onTransportClick
        )
    }
}

@Composable
private fun SectionTitle(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterChips(
    filters: List<RouteFilter>,
    selectedNames: Set<String>,
    onClick: (String) -> Unit
) {
    FlowRow(
        modifier = Modifier.padding(bottom = Dimens.SpacingSmall),
        horizontalArrangement = Arrangement.spacedBy(Dimens.ChipSpacing),
        verticalArrangement = Arrangement.spacedBy(Dimens.ChipSpacing)
    ) {
        filters.forEach { filter ->
            FilterChip(
                text = filter.name,
                selected = filter.name in selectedNames,
                onClick = { onClick(filter.name) }
            )
        }
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    Text(
        text = text,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) colors.secondary else colors.surface)
            .border(Dimens.BorderWidthThick, colors.secondary, CircleShape)
            .clickable(onClick = onClick)
            .padding(
                horizontal = Dimens.ChipPaddingHorizontal,
                vertical = Dimens.ChipPaddingVertical
            ),
        style = MaterialTheme.typography.bodyMedium,
        color = if (selected) White else colors.onSurface
    )
}

@Composable
private fun FilterActions(
    matchesCount: Int?,
    onResetClick: () -> Unit,
    onApplyClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(
            horizontal = Dimens.SpacingMedium,
            vertical = Dimens.SpacingVerySmall
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact)
    ) {
        Text(
            text = if (matchesCount != null) matchesText(matchesCount) else "",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End
        )
        SecondaryButton(
            text = stringResource(R.string.filters_reset),
            onClick = onResetClick,
            modifier = Modifier.fillMaxWidth()
        )
        PrimaryButton(
            text = stringResource(R.string.filters_apply),
            onClick = onApplyClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
