package com.vasko.vastur.presentation.ui.components.feed

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.ui.theme.bodyRegular

@Composable
fun PostCard(
    author: String,
    metadata: String,
    avatarRes: Int,
    text: String,
    likes: Int,
    comments: Int,
    initiallyLiked: Boolean = false,
    content: @Composable () -> Unit
) {
    var isLiked by rememberSaveable {
        mutableStateOf(initiallyLiked)
    }

    var likeCount by rememberSaveable {
        mutableIntStateOf(likes)
    }

    val shape = RoundedCornerShape(Dimens.CornerRadiusCard)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                width = Dimens.BorderWidthThick,
                color = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .padding(Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact)
    ) {

        // Шапка публикации
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(avatarRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = FeedModifiers.postAvatar
                )

                Column {
                    Text(
                        text = author,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = metadata,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Image(
                painter = painterResource(R.drawable.home_ic_more),
                contentDescription = stringResource(R.string.home_post_menu),
                modifier = Modifier.size(Dimens.IconSizeMedium)
            )
        }

        // Текст публикации
        Text(
            text = text,
            style = MaterialTheme.typography.bodyRegular
        )

        // Индивидуальное содержимое публикации
        content()

        // Лайки и комментарии
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable {
                    isLiked = !isLiked
                    likeCount += if (isLiked) 1 else -1
                },
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(
                        if (isLiked) {
                            R.drawable.home_ic_heart_filled
                        } else {
                            R.drawable.home_ic_heart_outline
                        }
                    ),
                    contentDescription = stringResource(
                        if (isLiked) {
                            R.string.home_unlike
                        } else {
                            R.string.home_like
                        }
                    ),
                    modifier = Modifier.size(Dimens.IconSizeMedium)
                )

                Text(
                    text = if (likeCount == LIKES_PER_THOUSAND) {
                        stringResource(R.string.home_likes_thousand)
                    } else {
                        likeCount.toString()
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.home_ic_comment),
                    contentDescription = stringResource(R.string.home_comments),
                    modifier = Modifier.size(Dimens.IconSizeMedium)
                )

                Text(
                    text = comments.toString(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private const val LIKES_PER_THOUSAND = 1_000
