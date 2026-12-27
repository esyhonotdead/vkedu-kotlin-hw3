package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vasko.vastur.R
import com.vasko.vastur.presentation.components.AuthButton
import com.vasko.vastur.presentation.components.CatWithMapIllustration
import com.vasko.vastur.presentation.navigation.AppRoutes
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.ui.theme.OnSurface
import com.vasko.vastur.presentation.ui.theme.Outline
import com.vasko.vastur.presentation.ui.theme.Secondary

@Composable
fun AuthWelcomeScreen(
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.SpacingLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(Dimens.WelcomeTopSpacing))

        Text(
            text = stringResource(R.string.auth_app_name),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 36.sp
            ),
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        CatWithMapIllustration(
            modifier = Modifier.requiredSize(
                width = CatWithMapIllustrationSize.Width,
                height = CatWithMapIllustrationSize.Height
            )
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingHuge))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = Dimens.WelcomeButtonsMaxWidth),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
        ) {
            AuthButton(
                text = stringResource(R.string.auth_login),
                onClick = {
                    navController.navigate(AppRoutes.LOGIN)
                }
            )

            AuthButton(
                text = stringResource(R.string.auth_register),
                onClick = {
                    navController.navigate(AppRoutes.REGISTER)
                },
                isPrimary = false
            )
        }

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        Text(
            text = stringResource(R.string.auth_continue_guest),
            style = MaterialTheme.typography.labelLarge,
            textDecoration = TextDecoration.Underline,
            color = Secondary,
            modifier = Modifier.clickable {
                navController.navigate(AppRoutes.HOME)
            }
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        Text(
            text = stringResource(R.string.auth_login_problems),
            style = MaterialTheme.typography.labelLarge,
            color = Outline
        )
    }
}

private object CatWithMapIllustrationSize {
    val Width = 420.dp
    val Height = 384.dp
}