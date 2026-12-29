package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.presentation.state.METERS_IN_KILOMETER
import com.vasko.vastur.presentation.state.RoutesUiState
import com.vasko.vastur.presentation.ui.components.LoadingState
import com.vasko.vastur.presentation.ui.components.feed.FeedModifiers
import com.vasko.vastur.presentation.ui.components.feed.PostCard
import com.vasko.vastur.presentation.ui.components.routes.CatalogNotice
import com.vasko.vastur.presentation.ui.components.routes.RoutePhoto
import com.vasko.vastur.presentation.ui.format.routeMetricsText
import com.vasko.vastur.presentation.ui.theme.AppTheme
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.viewmodel.RoutesViewModel

@Composable
fun HomeRoute(routesViewModel: RoutesViewModel, onRouteClick: (Int) -> Unit) {
    val state by routesViewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(state, onRouteClick, routesViewModel::loadRoutes)
}

@Composable
fun HomeScreen(
    state: RoutesUiState,
    onRouteClick: (Int) -> Unit,
    onRetry: () -> Unit
) {
    val routes = (state as? RoutesUiState.Success)?.routes.orEmpty()
    val photoRouteId = integerResource(R.integer.home_photo_route_id)
    val featuredRouteId = integerResource(R.integer.home_featured_route_id)
    val photoRoute = routes.firstOrNull { it.id == photoRouteId }
    val featuredRoute = routes.firstOrNull { it.id == featuredRouteId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentPadding = PaddingValues(
            horizontal = Dimens.SpacingMedium,
            vertical = Dimens.SpacingSmall
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact)
    ) {
        item {
            HomeHeader()
        }

        item {
            StoriesRow()
        }

        item {
            PhotoPost(photoRoute, onRouteClick)
        }

        when (state) {
            RoutesUiState.Loading -> item { LoadingState() }
            RoutesUiState.Error -> item { CatalogNotice(R.string.home_routes_error, onRetry) }
            RoutesUiState.Empty -> Unit
            is RoutesUiState.Success -> {
                if (state.isStale) {
                    item { CatalogNotice(R.string.routes_stale, onRetry) }
                }
                if (featuredRoute != null) {
                    item { RoutePost(featuredRoute) { onRouteClick(featuredRoute.id) } }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.brand_name),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Box(
            modifier = Modifier
                .size(Dimens.IconSizeLarge)
                .clip(RoundedCornerShape(Dimens.CornerRadiusExtraLarge))
                .background(
                    MaterialTheme.colorScheme.secondary.copy(
                        alpha = ADD_POST_BACKGROUND_ALPHA
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.home_ic_header_add),
                contentDescription = stringResource(R.string.home_add_post),
                modifier = Modifier.size(Dimens.IconSizeLarge)
            )
        }
    }
}

@Composable
private fun StoriesRow() {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact)
    ) {
        item {
            AddStoryCard()
        }

        items(STORY_COUNT) {
            StoryCard()
        }
    }
}

@Composable
private fun AddStoryCard() {
    Box(
        modifier = FeedModifiers.storyCard
            .background(MaterialTheme.colorScheme.outline),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.home_ic_story_add),
            contentDescription = stringResource(R.string.home_add_story),
            modifier = Modifier.size(Dimens.IconSizeMedium)
        )
    }
}

@Composable
private fun StoryCard() {
    Box(
        modifier = FeedModifiers.storyCard
    ) {
        Image(
            painter = painterResource(R.drawable.home_story_kolya),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        STORY_GRADIENT_START to Color.Transparent,
                        1f to MaterialTheme.colorScheme.scrim.copy(alpha = STORY_SCRIM_ALPHA)
                    )
                )
        )

        Text(
            text = stringResource(R.string.home_story_kolya),
            color = MaterialTheme.colorScheme.inverseOnSurface,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = Dimens.SpacingVerySmall)
        )
    }
}

@Composable
private fun PhotoPost(route: Route?, onRouteClick: (Int) -> Unit) {
    PostCard(
        author = stringResource(R.string.home_author_darya),
        metadata = stringResource(R.string.home_meta_darya),
        avatarRes = R.drawable.home_avatar_darya,
        text = stringResource(R.string.home_post_darya),
        likes = integerResource(R.integer.home_photo_likes),
        comments = integerResource(R.integer.home_photo_comments),
        initiallyLiked = true
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact)
        ) {
            PhotoCollage()

            if (route != null) {
                Text(
                    text = route.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
                        .background(MaterialTheme.colorScheme.secondary)
                        .clickable(role = Role.Button) { onRouteClick(route.id) }
                        .padding(
                            horizontal = Dimens.SpacingCompact,
                            vertical = Dimens.SpacingVerySmall
                        )
                )
            }
        }
    }
}

@Composable
private fun PhotoCollage() {
    Row(
        modifier = FeedModifiers.photoCollage,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
    ) {
        Image(
            painter = painterResource(R.drawable.home_post_moscow_main),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .weight(MAIN_PHOTO_WEIGHT)
                .fillMaxHeight()
                .clip(RoundedCornerShape(Dimens.CornerRadiusLarge))
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
        ) {
            Image(
                painter = painterResource(R.drawable.home_post_moscow_top),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.CornerRadiusLarge))
            )

            Image(
                painter = painterResource(R.drawable.home_post_moscow_bottom),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.CornerRadiusLarge))
            )
        }
    }
}

@Composable
private fun WalkPost(onOpenRoute: () -> Unit) {
    PostCard(
        author = stringResource(R.string.home_author_katerina),
        metadata = stringResource(R.string.home_meta_katerina),
        avatarRes = R.drawable.home_avatar_katerina,
        text = stringResource(R.string.home_post_katerina),
        likes = integerResource(R.integer.home_walk_likes),
        comments = integerResource(R.integer.home_walk_comments)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = Dimens.BorderWidthThick,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(Dimens.CornerRadiusLarge)
                )
                .padding(Dimens.SpacingSmall),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingRegular),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.home_ic_group),
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.IconSizeMedium)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMinimal)
                ) {
                    Text(
                        text = stringResource(R.string.walk_badge),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = stringResource(R.string.home_walk_details),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PostActionButton(
                text = stringResource(R.string.home_walk_route),
                onClick = onOpenRoute
            )
        }
    }
}

@Composable
private fun RoutePost(route: Route, onOpenRoute: () -> Unit) {
    PostCard(
        author = stringResource(R.string.home_author_moscow_walks),
        metadata = stringResource(R.string.home_meta_moscow_walks),
        avatarRes = R.drawable.home_avatar_moscow_walks,
        text = stringResource(R.string.home_post_moscow_walks),
        likes = integerResource(R.integer.home_route_likes),
        comments = integerResource(R.integer.home_route_comments)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = Dimens.BorderWidthThick,
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(Dimens.CornerRadiusExtraLarge)
                )
                .padding(Dimens.SpacingCompact),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(FeedModifiers.routePreview),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMinimal)
                ) {
                    Text(
                        text = route.name,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = routeMetricsText(
                            stopsCount = route.stops.size,
                            durationMinutes = route.metrics.durationMinutes,
                            distanceKilometers = route.metrics.distanceMeters / METERS_IN_KILOMETER
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PostActionButton(
                    text = stringResource(R.string.home_open_route),
                    onClick = onOpenRoute
                )
            }

            RoutePhoto(
                imageUrl = route.imageUrl,
                modifier = Modifier
                    .weight(ROUTE_PHOTO_WEIGHT)
                    .then(FeedModifiers.routePreview)
                    .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
            )
        }
    }
}

@Composable
private fun PostActionButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(Dimens.CornerRadiusMedium))
            .background(MaterialTheme.colorScheme.primary)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = Dimens.SpacingMedium,
                vertical = Dimens.SpacingTiny
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

private const val STORY_COUNT = 4
private const val STORY_GRADIENT_START = 0.45f
private const val STORY_SCRIM_ALPHA = 0.72f
private const val ADD_POST_BACKGROUND_ALPHA = 0.2f
private const val MAIN_PHOTO_WEIGHT = 1.25f
private const val ROUTE_PHOTO_WEIGHT = 0.95f

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 892
)
@Composable
private fun HomeScreenPreview() {
    AppTheme {
        HomeScreen(state = RoutesUiState.Empty, onRouteClick = {}, onRetry = {})
    }
}
