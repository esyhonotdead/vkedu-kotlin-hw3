package com.vasko.vastur.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.vasko.vastur.R
import com.vasko.vastur.presentation.state.RouteCardUi
import com.vasko.vastur.presentation.state.WalkCardUi
import com.vasko.vastur.presentation.ui.theme.Dimens

@Composable
fun RouteCard(
    card: RouteCardUi,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CardContainer(modifier) {
        if (card.imageUrl.isNotBlank()) {
            AsyncImage(
                model = card.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.CardImageHeight)
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentScale = ContentScale.Crop
            )
        }
        CardBody(
            title = card.title,
            onClick = onClick,
            titleStyle = cardTitleStyle(isCompact),
            topPadding = if (isCompact) Dimens.CardPadding else Dimens.SpacingCompact
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall)) {
                if (!isCompact && card.themes.isNotEmpty()) {
                    CardText(
                        text = listText(card.themes),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                CardText(
                    stringResource(
                        R.string.route_metrics,
                        formattedString(R.string.route_stops, card.stopsCount),
                        durationText(card.durationMinutes),
                        formattedString(R.string.route_distance, card.distanceKilometers)
                    )
                )
            }
        }
    }
}

@Composable
fun WalkCard(
    card: WalkCardUi,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CardContainer(modifier) {
        CardBody(
            title = card.title,
            onClick = onClick,
            titleStyle = cardTitleStyle(isCompact),
            titleSpacing = Dimens.SpacingSmall
        ) {
            Text(
                text = stringResource(R.string.walk_badge),
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = WavyShape(Dimens.BadgeWaveAmplitude, Dimens.BadgeWaveStep)
                    )
                    .padding(
                        horizontal = Dimens.SpacingSmall,
                        vertical = Dimens.BadgePaddingVertical
                    ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier.padding(top = Dimens.SpacingSmall),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingVerySmall)
            ) {
                CardText(
                    stringResource(
                        R.string.walk_participants,
                        card.participantsCount,
                        card.participantsLimit
                    )
                )
                CardText(card.meetingPlace)
                CardText(walkDateText(card.startsAt))
            }
        }
    }
}

@Composable
private fun cardTitleStyle(isCompact: Boolean): TextStyle = if (isCompact) {
    MaterialTheme.typography.titleMedium
} else {
    MaterialTheme.typography.headlineMedium
}

@Composable
private fun CardContainer(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CornerRadiusCard),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(Dimens.BorderWidthThick, MaterialTheme.colorScheme.outline)
    ) {
        Column(content = content)
    }
}

@Composable
private fun CardBody(
    title: String,
    onClick: () -> Unit,
    titleStyle: TextStyle,
    topPadding: Dp = Dimens.CardPadding,
    titleSpacing: Dp = Dimens.SpacingCompact,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.padding(
            start = Dimens.CardPadding,
            top = topPadding,
            end = Dimens.CardPadding,
            bottom = Dimens.CardPadding
        )
    ) {
        Text(
            text = title,
            style = titleStyle,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(titleSpacing))
        content()
        Spacer(modifier = Modifier.height(Dimens.SpacingCompact))
        PrimaryButton(
            text = stringResource(R.string.action_open_route),
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            minHeight = Dimens.CardButtonHeight
        )
    }
}

@Composable
private fun CardText(
    text: String,
    style: TextStyle = MaterialTheme.typography.bodyMedium
) {
    Text(
        text = text,
        style = style,
        color = MaterialTheme.colorScheme.onSurface
    )
}
