package com.vasko.vastur.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.vasko.vastur.R

@Composable
fun CatIllustration(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.cat_with_map),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}
