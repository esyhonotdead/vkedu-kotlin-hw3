package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vasko.vastur.R
import com.vasko.vastur.presentation.components.AuthButton
import com.vasko.vastur.presentation.components.CatIllustration
import com.vasko.vastur.presentation.navigation.AppRoutes
import com.vasko.vastur.presentation.ui.theme.*

@Composable
fun AuthWelcomeScreen(
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(112.dp))

        Text(
            text = stringResource(R.string.auth_app_name),
            fontFamily = Unbounded,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(28.dp))

        CatIllustration(
            modifier = Modifier.requiredSize(
                width = 420.dp,
                height = 384.dp
            )
        )

        Spacer(modifier = Modifier.height(48.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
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

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.auth_continue_guest),
            textDecoration = TextDecoration.Underline,
            fontFamily = Unbounded,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            color = Secondary,
            modifier = Modifier.clickable {
                navController.navigate(AppRoutes.HOME)
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.auth_login_problems),
            fontFamily = Unbounded,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            color = Outline
        )
    }
}
