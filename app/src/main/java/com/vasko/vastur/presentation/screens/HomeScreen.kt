package com.vasko.vastur.presentation.screens

import com.vasko.vastur.presentation.ui.components.PostCard
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.theme.AppTheme
import com.vasko.vastur.presentation.ui.theme.Dimens

@Composable
fun HomeScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                colorResource(R.color.home_screen_background)
            )
            .safeDrawingPadding(),
        contentPadding = PaddingValues(
            horizontal = Dimens.SpacingMedium,
            vertical = Dimens.SpacingSmall
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeHeader()
        }

        item {
            StoriesRow()
        }

        item {
            PhotoPost()
        }

        item {
            WalkPost()
        }

        item {
            RoutePost()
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
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Box(
            modifier = Modifier
                .size(Dimens.IconSizeLarge)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    MaterialTheme.colorScheme.secondary.copy(
                        alpha = 0.2f
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(
                    R.drawable.home_ic_header_add
                ),
                contentDescription = stringResource(
                    R.string.home_add_post
                ),
                modifier = Modifier.size(Dimens.IconSizeLarge)
            )
        }
    }
}

@Composable
private fun StoriesRow() {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AddStoryCard()
        }

        items(4) {
            StoryCard()
        }
    }
}

@Composable
private fun AddStoryCard() {
    Box(
        modifier = Modifier
            .width(65.5.dp)
            .height(83.5.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.outline),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                R.drawable.home_ic_story_add
            ),
            contentDescription = stringResource(
                R.string.home_add_story
            ),
            modifier = Modifier.size(Dimens.IconSizeMedium)
        )
    }
}

@Composable
private fun StoryCard() {
    Box(
        modifier = Modifier
            .width(65.5.dp)
            .height(83.5.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(
                R.drawable.home_story_kolya
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.72f)
                    )
                )
        )

        Text(
            text = stringResource(R.string.home_story_kolya),
            color = Color.White,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = Dimens.SpacingVerySmall)
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 892
)
@Composable
private fun PhotoPost() {
    PostCard(
        author = stringResource(R.string.home_author_darya),
        metadata = stringResource(R.string.home_meta_darya),
        avatarRes = R.drawable.home_avatar_darya,
        text = stringResource(R.string.home_post_darya),
        likes = 124,
        comments = 12,
        initiallyLiked = true
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PhotoCollage()

            Text(
                text = stringResource(R.string.home_old_moscow),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 8.sp,
                    lineHeight = 12.sp
                ),
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        MaterialTheme.colorScheme.secondary
                    )
                    .padding(
                        horizontal = 12.dp,
                        vertical = 4.dp
                    )
            )
        }
    }
}

@Composable
private fun PhotoCollage() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(
                R.drawable.home_post_moscow_main
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .weight(1.25f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(15.dp))
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(
                    R.drawable.home_post_moscow_top
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .graphicsLayer {
                        scaleY = -1f
                    }
            )

            Image(
                painter = painterResource(
                    R.drawable.home_post_moscow_bottom
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
            )
        }
    }
}
@Composable
private fun WalkPost() {
    PostCard(
        author = stringResource(R.string.home_author_katerina),
        metadata = stringResource(R.string.home_meta_katerina),
        avatarRes = R.drawable.home_avatar_katerina,
        text = stringResource(R.string.home_post_katerina),
        likes = 32,
        comments = 2
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(15.dp)
                )
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(
                        R.drawable.home_ic_group
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.home_walk_title
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = stringResource(
                            R.string.home_walk_details
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 8.sp,
                            lineHeight = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PostActionButton(
                text = stringResource(R.string.home_join_walk)
            )
        }
    }
}
@Composable
private fun RoutePost() {
    PostCard(
        author = stringResource(
            R.string.home_author_moscow_walks
        ),
        metadata = stringResource(
            R.string.home_meta_moscow_walks
        ),
        avatarRes = R.drawable.home_avatar_moscow_walks,
        text = stringResource(
            R.string.home_post_moscow_walks
        ),
        likes = 1000,
        comments = 202
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(86.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.home_route_title
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = stringResource(
                            R.string.home_route_details
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 8.sp,
                            lineHeight = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PostActionButton(
                    text = stringResource(
                        R.string.home_open_route
                    )
                )
            }

            Image(
                painter = painterResource(
                    R.drawable.home_route_moscow
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(0.95f)
                    .height(86.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}
@Composable
private fun PostActionButton(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(
                horizontal = 16.dp,
                vertical = 6.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 8.sp,
                lineHeight = 12.sp
            ),
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}
@Composable
private fun HomeScreenPreview() {
    AppTheme {
        HomeScreen()
    }
}