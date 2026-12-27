package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavController
import com.vasko.vastur.R
import com.vasko.vastur.presentation.components.AuthButton
import com.vasko.vastur.presentation.components.AuthTextField
import com.vasko.vastur.presentation.navigation.AppRoutes
import com.vasko.vastur.presentation.ui.theme.*

@Composable
fun LoginScreen(
    navController: NavController
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = stringResource(R.string.auth_back_with_arrow),
            fontFamily = Unbounded,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            color = OnSurface,
            modifier = Modifier.clickable {
                navController.popBackStack()
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = stringResource(R.string.auth_login),
                    fontFamily = Unbounded,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = OnSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.auth_welcome_back),
                    fontFamily = Unbounded,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    color = OnSurface
                )
            }

            Image(
                painter = painterResource(id = R.drawable.shine),
                contentDescription = null,
                modifier = Modifier
                    .size(width = 58.dp, height = 64.dp)
                    .align(Alignment.TopEnd)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.auth_email),
            fontFamily = Unbounded,
            fontSize = 15.sp,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = stringResource(R.string.auth_email_placeholder),
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.auth_password),
            fontFamily = Unbounded,
            fontSize = 15.sp,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        AuthButton(
            text = stringResource(R.string.auth_login),
            onClick = {
                // Подключим авторизацию позже
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.auth_no_account),
                fontFamily = Unbounded,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = OnSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.auth_register_action),
                fontFamily = Unbounded,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = Secondary,
                modifier = Modifier.clickable {
                    navController.navigate(AppRoutes.REGISTER)
                }
            )
        }
    }
}
