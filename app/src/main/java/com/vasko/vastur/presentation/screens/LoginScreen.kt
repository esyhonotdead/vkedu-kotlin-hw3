package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vasko.vastur.R
import com.vasko.vastur.presentation.components.AuthButton
import com.vasko.vastur.presentation.components.AuthTextField
import com.vasko.vastur.presentation.navigation.AppRoutes
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.ui.theme.OnSurface
import com.vasko.vastur.presentation.ui.theme.Secondary

@Composable
fun LoginScreen(
    navController: NavController
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.SpacingLarge)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = stringResource(R.string.auth_back_with_arrow),
            style = MaterialTheme.typography.headlineMedium,
            color = OnSurface,
            modifier = Modifier.clickable {
                navController.popBackStack()
            }
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = stringResource(R.string.auth_login),
                    style = MaterialTheme.typography.headlineLarge,
                    color = OnSurface
                )

                Spacer(
                    modifier = Modifier.height(
                        Dimens.SpacingSmall + Dimens.SpacingVerySmall
                    )
                )

                Text(
                    text = stringResource(R.string.auth_welcome_back),
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurface
                )
            }

            Image(
                painter = painterResource(id = R.drawable.shine),
                contentDescription = null,
                modifier = Modifier
                    .size(
                        width = LoginIllustrationSize.Width,
                        height = LoginIllustrationSize.Height
                    )
                    .align(Alignment.TopEnd)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.SpacingExtraLarge))

        Text(
            text = stringResource(R.string.auth_email),
            style = MaterialTheme.typography.labelLarge,
            color = OnSurface
        )

        Spacer(
            modifier = Modifier.height(
                Dimens.SpacingSmall + Dimens.SpacingVerySmall
            )
        )

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = stringResource(R.string.auth_email_placeholder),
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        Text(
            text = stringResource(R.string.auth_password),
            style = MaterialTheme.typography.labelLarge,
            color = OnSurface
        )

        Spacer(
            modifier = Modifier.height(
                Dimens.SpacingSmall + Dimens.SpacingVerySmall
            )
        )

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingExtraLarge))

        AuthButton(
            text = stringResource(R.string.auth_login),
            onClick = {
                // Подключим авторизацию позже
            }
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.auth_no_account),
                style = MaterialTheme.typography.bodySmall,
                color = OnSurface
            )

            Spacer(modifier = Modifier.height(Dimens.SpacingVerySmall))

            Text(
                text = stringResource(R.string.auth_register_action),
                style = MaterialTheme.typography.bodySmall,
                color = Secondary,
                modifier = Modifier.clickable {
                    navController.navigate(AppRoutes.REGISTER)
                }
            )
        }
    }
}

private object LoginIllustrationSize {
    val Width = 58.dp
    val Height = 64.dp
}