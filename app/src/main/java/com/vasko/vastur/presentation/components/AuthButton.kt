package com.vasko.vastur.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vasko.vastur.presentation.ui.theme.OnSurface
import com.vasko.vastur.presentation.ui.theme.Outline
import com.vasko.vastur.presentation.ui.theme.Primary
import com.vasko.vastur.presentation.ui.theme.Unbounded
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
        .height(48.dp)

    if (isPrimary) {
        Button(
            onClick = onClick,
            modifier = buttonModifier,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = OnSurface
            )
        ) {
            Text(
                text = text,
                fontFamily = Unbounded,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(2.dp, Primary),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = OnSurface,
                containerColor = White
            )
        ) {
            Text(
                text = text,
                fontFamily = Unbounded,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp
            )
        }
    }
}
