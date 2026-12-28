package com.vasko.vastur.presentation.ui.components.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.theme.Dimens

@Composable
internal fun AuthHeader(
    title: String,
    description: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    illustrationModifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.then(AuthModifiers.authHeader),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
    ) {
        Text(
            text = stringResource(R.string.auth_back_with_arrow),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.clickable(onClick = onBack)
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingCompact)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Image(
                painter = painterResource(R.drawable.auth_shine),
                contentDescription = null,
                modifier = illustrationModifier.align(Alignment.TopEnd)
            )
        }
    }
}
