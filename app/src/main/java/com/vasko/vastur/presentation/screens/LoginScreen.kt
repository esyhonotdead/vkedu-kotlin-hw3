package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.components.PrimaryButton
import com.vasko.vastur.presentation.ui.components.auth.AuthHeader
import com.vasko.vastur.presentation.ui.components.auth.AuthModifiers
import com.vasko.vastur.presentation.ui.components.auth.AuthTextField
import com.vasko.vastur.presentation.ui.theme.Dimens

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.SpacingLarge)
    ) {
        AuthHeader(
            title = stringResource(R.string.auth_login),
            description = stringResource(R.string.auth_welcome_back),
            illustrationModifier = AuthModifiers.loginIllustration,
            onBack = onBack
        )

        Text(
            text = stringResource(R.string.auth_email),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingCompact))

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
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingCompact))

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = stringResource(R.string.auth_password_placeholder),
            isPassword = true
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingExtraLarge))

        PrimaryButton(
            text = stringResource(R.string.auth_login),
            modifier = Modifier.fillMaxWidth(),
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
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimens.SpacingVerySmall))

            Text(
                text = stringResource(R.string.auth_register_action),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.clickable(onClick = onRegister)
            )
        }
    }
}
