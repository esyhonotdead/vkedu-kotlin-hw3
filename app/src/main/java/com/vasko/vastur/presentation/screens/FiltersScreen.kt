package com.vasko.vastur.presentation.screens

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteDuration
import com.vasko.vastur.domain.model.RouteFilter
import com.vasko.vastur.domain.model.RouteFilterType
import com.vasko.vastur.domain.model.search
import com.vasko.vastur.domain.model.toggle
import com.vasko.vastur.presentation.navigation.RouteCriteriaSaver
import com.vasko.vastur.presentation.state.label
import com.vasko.vastur.presentation.ui.components.AppTextField
import com.vasko.vastur.presentation.ui.components.CompactTouchLayout
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.MessageState
import com.vasko.vastur.presentation.ui.components.PrimaryButton
import com.vasko.vastur.presentation.ui.components.SecondaryButton
import com.vasko.vastur.presentation.ui.components.formattedString
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.ui.theme.White
import com.vasko.vastur.presentation.veiwmodel.FiltersUiState
import com.vasko.vastur.presentation.veiwmodel.FiltersViewModel
import com.vasko.vastur.presentation.veiwmodel.RoutesUiState
import com.vasko.vastur.presentation.veiwmodel.RoutesViewModel

@Composable
fun FiltersRoute(
    initialCriteria: RouteCriteria?,
    filtersViewModel: FiltersViewModel,
    routesViewModel: RoutesViewModel,
    onBackClick: () -> Unit,
    onApply: (RouteCriteria) -> Unit
) {
    val filtersState by filtersViewModel.state.collectAsStateWithLifecycle()
    val routesState by routesViewModel.uiState.collectAsStateWithLifecycle()
    var criteria by rememberSaveable(stateSaver = RouteCriteriaSaver) {
        mutableStateOf(initialCriteria ?: RouteCriteria())
    }
    val matchesCount = remember(routesState, criteria) {
        when (val state = routesState) {
            is RoutesUiState.Success -> state.routes.search(criteria).size
            RoutesUiState.Empty -> 0
            RoutesUiState.Loading, RoutesUiState.Error -> null
        }
    }

    FiltersScreen(
        state = filtersState,
        criteria = criteria,
        matchesCount = matchesCount,
        onCriteriaChange = { criteria = it },
        onBackClick = onBackClick,
        onResetClick = { criteria = RouteCriteria() },
        onApplyClick = { onApply(criteria) },
        onRetry = { filtersViewModel.loadFilters(forceRefresh = true) }
    )
}

@Composable
fun FiltersScreen(
    state: FiltersUiState,
    criteria: RouteCriteria,
    matchesCount: Int?,
    onCriteriaChange: (RouteCriteria) -> Unit,
    onBackClick: () -> Unit,
    onResetClick: () -> Unit,
    onApplyClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        FiltersHeader(onBackClick = onBackClick)
        when (state) {
            FiltersUiState.Loading -> CenteredState { LoadingState() }

            FiltersUiState.Error -> CenteredState {
                MessageState(
                    title = stringResource(R.string.state_error_title),
                    description = stringResource(R.string.state_error_description),
                    onRetry = onRetry
                )
            }

            is FiltersUiState.Success -> if (state.filters.isEmpty()) {
                CenteredState {
                    MessageState(
                        title = stringResource(R.string.filters_empty_title),
                        description = stringResource(R.string.filters_empty_description),
                        onRetry = onRetry
                    )
                }
            } else {
                FiltersContent(
                    filters = state.filters,
                    criteria = criteria,
                    matchesCount = matchesCount,
                    onCriteriaChange = onCriteriaChange,
                    onResetClick = onResetClick,
                    onApplyClick = onApplyClick
                )
            }
        }
    }
}

@Composable
private fun CenteredState(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun FiltersHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.padding(
            start = Dimens.SpacingTiny,
            top = Dimens.SpacingVerySmall,
            end = Dimens.SpacingMedium,
            bottom = Dimens.SpacingCompact
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompactTouchLayout {
            IconButton(onClick = onBackClick, modifier = Modifier.size(Dimens.IconSizeLarge)) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.action_back)
                )
            }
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
    onCriteriaChange: (RouteCriteria) -> Unit,
    onResetClick: () -> Unit,
    onApplyClick: () -> Unit
) {
    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    if (isLandscape) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            FilterSections(filters, criteria, onCriteriaChange)
            FilterActions(matchesCount, onResetClick, onApplyClick)
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            FilterSections(
                filters = filters,
                criteria = criteria,
                onCriteriaChange = onCriteriaChange,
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
    onCriteriaChange: (RouteCriteria) -> Unit,
    modifier: Modifier = Modifier
) {
    val themes = remember(filters) { filters.filter { it.type == RouteFilterType.THEME } }
    val transports = remember(filters) { filters.filter { it.type == RouteFilterType.TRANSPORT } }

    Column(
        modifier = modifier.padding(horizontal = Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
            SectionTitle(R.string.filters_city)
            AppTextField(
                value = criteria.city,
                onValueChange = { onCriteriaChange(criteria.copy(city = it)) },
                placeholder = stringResource(R.string.filters_city_hint)
            )
        }
        if (themes.isNotEmpty()) {
            ChipSection(
                title = R.string.filters_theme,
                items = themes,
                itemLabel = { it.name },
                isSelected = { it.id in criteria.themeIds },
                onItemClick = {
                    onCriteriaChange(criteria.copy(themeIds = criteria.themeIds.toggle(it.id)))
                }
            )
        }
        ChipSection(
            title = R.string.filters_duration,
            items = RouteDuration.entries,
            itemLabel = { stringResource(it.label) },
            isSelected = { it in criteria.durations },
            onItemClick = {
                onCriteriaChange(criteria.copy(durations = criteria.durations.toggle(it)))
            }
        )
        if (transports.isNotEmpty()) {
            ChipSection(
                title = R.string.filters_transport,
                items = transports,
                itemLabel = { it.name },
                isSelected = { it.id in criteria.transportIds },
                onItemClick = {
                    onCriteriaChange(
                        criteria.copy(transportIds = criteria.transportIds.toggle(it.id))
                    )
                }
            )
        }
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
private fun <T> ChipSection(
    @StringRes title: Int,
    items: List<T>,
    itemLabel: @Composable (T) -> String,
    isSelected: (T) -> Boolean,
    onItemClick: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
        SectionTitle(title)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.ChipSpacing),
            verticalArrangement = Arrangement.spacedBy(Dimens.ChipSpacing)
        ) {
            items.forEach { item ->
                FilterOption(
                    text = itemLabel(item),
                    selected = isSelected(item),
                    onClick = { onItemClick(item) }
                )
            }
        }
    }
}

@Composable
private fun FilterOption(text: String, selected: Boolean, onClick: () -> Unit) {
    CompactTouchLayout {
        Surface(
            checked = selected,
            onCheckedChange = { onClick() },
            shape = CircleShape,
            color = if (selected) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.surface
            },
            contentColor = if (selected) White else MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(Dimens.BorderWidthThick, MaterialTheme.colorScheme.secondary)
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(
                    horizontal = Dimens.ChipPaddingHorizontal,
                    vertical = Dimens.ChipPaddingVertical
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun FilterActions(
    matchesCount: Int?,
    onResetClick: () -> Unit,
    onApplyClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = Dimens.SpacingMedium,
                top = Dimens.SpacingSmall,
                end = Dimens.SpacingMedium,
                bottom = Dimens.SpacingVerySmall
            ),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact)
    ) {
        if (matchesCount != null) {
            Text(
                text = formattedString(R.string.filters_matches, matchesCount),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End
            )
        }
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
