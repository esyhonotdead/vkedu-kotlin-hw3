package com.vasko.vastur.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import com.vasko.vastur.R
import com.vasko.vastur.presentation.state.RouteCardUi
import com.vasko.vastur.presentation.ui.theme.Dimens

@Composable
fun RouteCard(
    card: RouteCardUi,
    isFiltered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photo = if (card.photo != null) painterResource(card.photo) else null
    val titleStyle = if (isFiltered) {
        MaterialTheme.typography.titleMedium
    } else {
        MaterialTheme.typography.headlineMedium
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CornerRadiusCard),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(Dimens.BorderWidthThick, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            AsyncImage(
                model = card.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.CardImageHeight),
                placeholder = photo,
                error = photo,
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(Dimens.CardPadding)) {
                Text(
                    text = card.title,
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
                RouteInfo(
                    card = card,
                    showThemes = !isFiltered,
                    modifier = Modifier.padding(vertical = Dimens.SpacingCompact)
                )
                PrimaryButton(
                    text = stringResource(R.string.action_open_route),
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.CardButtonHeight)
                )
            }
        }
    }
}

@Composable
private fun RouteInfo(card: RouteCardUi, showThemes: Boolean, modifier: Modifier = Modifier) {
    val stops = stopsText(card.stopsCount)
    val duration = durationText(card.durationMinutes)
    val distance = stringResource(R.string.route_distance, card.distanceKilometers)

    Column(modifier = modifier) {
        if (showThemes && card.themes.isNotEmpty()) {
            Text(
                text = themesText(card.themes),
                modifier = Modifier.padding(bottom = Dimens.SpacingVerySmall),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = stringResource(R.string.route_card_metrics, stops, duration, distance),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
