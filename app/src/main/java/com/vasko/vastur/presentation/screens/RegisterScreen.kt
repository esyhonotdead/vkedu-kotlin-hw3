package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vasko.vastur.R
import com.vasko.vastur.presentation.components.AuthTextField
import com.vasko.vastur.presentation.ui.theme.*

@Composable
fun RegisterScreen(
    navController: NavController
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeatPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Кнопка «Назад» — оформление как на экране входа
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
                    text = stringResource(R.string.auth_register),
                    fontFamily = Unbounded,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = OnSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.auth_register_description),
                    fontFamily = Unbounded,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = OnSurface
                )
            }

            Image(
                painter = painterResource(id = R.drawable.shine),
                contentDescription = null,
                modifier = Modifier
                    .size(width = 48.dp, height = 54.dp)
                    .align(Alignment.TopEnd)
                    .offset(y = (-18).dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.auth_name),
            fontFamily = Unbounded,
            fontSize = 15.sp,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        AuthTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = stringResource(R.string.auth_name_placeholder)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.auth_email),
            fontFamily = Unbounded,
            fontSize = 15.sp,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = stringResource(R.string.auth_email_placeholder),
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.auth_password),
            fontFamily = Unbounded,
            fontSize = 15.sp,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = stringResource(R.string.auth_password_placeholder),
            isPassword = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.auth_repeat_password),
            fontFamily = Unbounded,
            fontSize = 15.sp,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        AuthTextField(
            value = repeatPassword,
            onValueChange = { repeatPassword = it },
            placeholder = stringResource(R.string.auth_repeat_password_placeholder),
            isPassword = true
        )

        Spacer(modifier = Modifier.height(64.dp))


        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.auth_terms_prefix))
                append("\n")

                withStyle(
                    SpanStyle(
                        color = Secondary,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                    )
                ) {
                    append(stringResource(R.string.auth_terms))
                }

                append(" ")
                append(stringResource(R.string.auth_privacy_middle))
                append("\n")

                withStyle(
                    SpanStyle(
                        color = Secondary,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                    )
                ) {
                    append(stringResource(R.string.auth_privacy))
                }
            },
            fontFamily = Unbounded,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 24.sp,
            color = OnSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )


        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                // Подключим регистрацию позже
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Outline,
                contentColor = OnSurface
            )
        ) {
            Text(
                text = stringResource(R.string.auth_create_account),
                fontFamily = Unbounded,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
