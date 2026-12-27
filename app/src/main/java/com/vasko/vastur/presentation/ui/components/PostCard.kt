package com.vasko.vastur.presentation.ui.components
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.theme.Dimens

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

    val shape = RoundedCornerShape(28.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                colorResource(R.color.home_card_background)
            )
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .padding(Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Шапка публикации
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(avatarRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )

                Column {
                    Text(
                        text = author,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = metadata,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 8.sp,
                            lineHeight = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Image(
                painter = painterResource(
                    R.drawable.home_ic_more
                ),
                contentDescription = stringResource(
                    R.string.home_post_menu
                ),
                modifier = Modifier.size(Dimens.IconSizeMedium)
            )
        }

        // Текст публикации
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Normal
            )
        )

        // Индивидуальное содержимое публикации
        content()

        // Лайки и комментарии
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable {
                    isLiked = !isLiked
                    likeCount += if (isLiked) 1 else -1
                },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                    text = if (likeCount == 1000) {
                        stringResource(R.string.home_likes_thousand)
                    } else {
                        likeCount.toString()
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(
                        R.drawable.home_ic_comment
                    ),
                    contentDescription = stringResource(
                        R.string.home_comments
                    ),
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
