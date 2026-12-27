package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.theme.AppTheme
import com.vasko.vastur.presentation.ui.theme.Dimens

@Composable
fun RouteDetailsScreen(
    onBack: () -> Unit,
    onOpenMap: (() -> Unit)? = null,
    onStartRoute: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                colorResource(R.color.home_screen_background)
            )
            .safeDrawingPadding()
            .padding(horizontal = Dimens.SpacingMedium)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            RouteDetailsCard(onBack)
        }

        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            RouteActionButton(
                text = stringResource(R.string.route_open_map),
                outlined = true,
                onClick = onOpenMap
            )

            RouteActionButton(
                text = stringResource(R.string.route_start),
                outlined = false,
                onClick = onStartRoute
            )
        }
    }
}

@Composable
private fun RouteDetailsCard(onBack: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                colorResource(R.color.home_card_background)
            )
            .border(
                2.dp,
                MaterialTheme.colorScheme.outline,
                shape
            )
    ) {
        RouteHeader(onBack)

        Column(
            modifier = Modifier.padding(Dimens.SpacingMedium),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.route_title),
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = stringResource(R.string.route_category),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = stringResource(R.string.route_metrics),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            RouteBodyText(
                stringResource(R.string.route_description)
            )

            RouteHighlights()
            RouteStops()
        }
    }
}

@Composable
private fun RouteHeader(onBack: () -> Unit) {
    var isFavorite by rememberSaveable {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(380f / 268f)
    ) {
        Image(
            painter = painterResource(
                R.drawable.route_old_moscow_cover
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        RouteIconButton(
            icon = R.drawable.route_ic_back,
            description = stringResource(R.string.route_back),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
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
                .padding(14.dp),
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
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.94f))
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
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun RouteHighlights() {
    val highlights = listOf(
        R.string.route_highlight_1,
        R.string.route_highlight_2,
        R.string.route_highlight_3,
        R.string.route_highlight_4
    )

    Column {
        Text(
            text = stringResource(
                R.string.route_highlights_title
            ),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(4.dp))

        highlights.forEach { highlight ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                RouteBodyText("•")

                RouteBodyText(
                    stringResource(highlight)
                )
            }
        }
    }
}

@Composable
private fun RouteStops() {
    val stops = listOf(
        R.string.route_stop_1,
        R.string.route_stop_2,
        R.string.route_stop_3,
        R.string.route_stop_4,
        R.string.route_stop_5
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )

                RouteBodyText(
                    stringResource(stop)
                )
            }
        }
    }
}

@Composable
private fun RouteBodyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.Normal
        ),
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun RouteActionButton(
    text: String,
    outlined: Boolean,
    onClick: (() -> Unit)?
) {
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (outlined) 46.dp else 42.dp)
            .clip(shape)
            .background(
                if (outlined) {
                    Color.White
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
            .then(
                if (outlined) {
                    Modifier.border(
                        2.dp,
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
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 892
)
@Composable
private fun RouteDetailsPreview() {
    AppTheme {
        RouteDetailsScreen(onBack = {})
    }
}