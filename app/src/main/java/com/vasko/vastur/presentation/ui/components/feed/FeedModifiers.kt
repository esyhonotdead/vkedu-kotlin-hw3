package com.vasko.vastur.presentation.ui.components.feed

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.vasko.vastur.presentation.ui.theme.Dimens

internal class FeedModifiers private constructor() {
    companion object {
        val storyCard = Modifier
            .size(width = 65.5.dp, height = 83.5.dp)
            .clip(RoundedCornerShape(Dimens.CornerRadiusExtraLarge))
        val photoCollage = Modifier
            .fillMaxWidth()
            .height(126.dp)
        val routePreview = Modifier.height(86.dp)
        val postAvatar = Modifier
            .size(40.dp)
            .clip(CircleShape)
    }
}
