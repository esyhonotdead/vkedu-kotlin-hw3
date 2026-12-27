package com.vasko.vastur.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.ui.theme.OnSurface
import com.vasko.vastur.presentation.ui.theme.Primary
import com.vasko.vastur.presentation.ui.theme.White

@Composable
fun AuthButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true
) {
    val buttonModifier = modifier
        .fillMaxWidth()
        .height(Dimens.ButtonHeight)

    if (isPrimary) {
        Button(
            onClick = onClick,
            modifier = buttonModifier,
            shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = OnSurface
            )
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
            border = BorderStroke(
                Dimens.BorderWidthMedium,
                Primary
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = OnSurface,
                containerColor = White
            )
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}