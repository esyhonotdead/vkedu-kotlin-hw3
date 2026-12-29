package com.vasko.vastur.presentation.ui.components.routes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vasko.vastur.R
import com.vasko.vastur.presentation.state.FiltersUiState

@Composable
internal fun FiltersNotice(state: FiltersUiState, onRetry: () -> Unit) {
    val message = when (state) {
        FiltersUiState.Loading -> return
        FiltersUiState.Error -> R.string.filters_unavailable
        is FiltersUiState.Success -> when {
            state.filters.isEmpty() -> R.string.filters_empty_title
            state.isStale -> R.string.filters_stale
            else -> return
        }
    }
    CatalogNotice(message, onRetry)
}

@Composable
internal fun CatalogNotice(@StringRes message: Int, onRetry: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onRetry) {
            Text(
                text = stringResource(R.string.action_retry),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
