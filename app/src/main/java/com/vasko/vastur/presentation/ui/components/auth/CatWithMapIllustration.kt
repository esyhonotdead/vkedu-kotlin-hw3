package com.vasko.vastur.presentation.ui.components.auth

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.vasko.vastur.R

@Composable
fun CatWithMapIllustration(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.auth_cat_with_map),
        contentDescription = stringResource(R.string.auth_cat_description),
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}
