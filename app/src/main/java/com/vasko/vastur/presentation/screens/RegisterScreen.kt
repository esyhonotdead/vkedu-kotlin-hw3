package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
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
            .padding(horizontal = Dimens.SpacingLarge)
    ) {
        Spacer(
            modifier = Modifier.height(
                Dimens.SpacingExtraLarge + Dimens.SpacingSmall
            )
        )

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
                    text = stringResource(R.string.auth_register),
                    style = MaterialTheme.typography.headlineLarge,
                    color = OnSurface
                )

                Spacer(
                    modifier = Modifier.height(
                        Dimens.SpacingSmall + Dimens.SpacingVerySmall
                    )
                )

                Text(
                    text = stringResource(R.string.auth_register_description),
                    style = MaterialTheme.typography.labelLarge.copy(
                        lineHeight = 19.sp
                    ),
                    color = OnSurface
                )
            }

            Image(
                painter = painterResource(id = R.drawable.shine),
                contentDescription = null,
                modifier = Modifier
                    .size(
                        width = RegisterIllustrationSize.Width,
                        height = RegisterIllustrationSize.Height
                    )
                    .align(Alignment.TopEnd)
                    .offset(y = RegisterIllustrationSize.OffsetY)
            )
        }

        Spacer(
            modifier = Modifier.height(
                Dimens.SpacingExtraLarge
            )
        )

        Text(
            text = stringResource(R.string.auth_name),
            style = MaterialTheme.typography.labelLarge,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        AuthTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = stringResource(R.string.auth_name_placeholder)
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        Text(
            text = stringResource(R.string.auth_email),
            style = MaterialTheme.typography.labelLarge,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = stringResource(R.string.auth_email_placeholder),
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        Text(
            text = stringResource(R.string.auth_password),
            style = MaterialTheme.typography.labelLarge,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = stringResource(R.string.auth_password_placeholder),
            isPassword = true
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        Text(
            text = stringResource(R.string.auth_repeat_password),
            style = MaterialTheme.typography.labelLarge,
            color = OnSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        AuthTextField(
            value = repeatPassword,
            onValueChange = { repeatPassword = it },
            placeholder = stringResource(R.string.auth_repeat_password_placeholder),
            isPassword = true
        )

        Spacer(
            modifier = Modifier.height(
                Dimens.SpacingHuge + Dimens.SpacingMedium
            )
        )

        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.auth_terms_prefix))
                append("\n")

                withStyle(
                    SpanStyle(
                        color = Secondary,
                        textDecoration = TextDecoration.Underline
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
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    append(stringResource(R.string.auth_privacy))
                }
            },
            style = MaterialTheme.typography.bodySmall.copy(
                lineHeight = 24.sp
            ),
            color = OnSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        Button(
            onClick = {
                // Подключим регистрацию позже
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.ButtonHeight),
            shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
            colors = ButtonDefaults.buttonColors(
                containerColor = Outline,
                contentColor = OnSurface
            )
        ) {
            Text(
                text = stringResource(R.string.auth_create_account),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))
    }
}

private object RegisterIllustrationSize {
    val Width = 48.dp
    val Height = 54.dp
    val OffsetY = (-18).dp
}