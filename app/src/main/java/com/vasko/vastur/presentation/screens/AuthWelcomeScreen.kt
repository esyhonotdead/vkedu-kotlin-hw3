package com.vasko.vastur.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.components.PrimaryButton
import com.vasko.vastur.presentation.ui.components.SecondaryButton
import com.vasko.vastur.presentation.ui.components.auth.AuthModifiers
import com.vasko.vastur.presentation.ui.components.auth.CatWithMapIllustration
import com.vasko.vastur.presentation.ui.theme.Dimens

@Composable
fun AuthWelcomeScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.SpacingLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = AuthModifiers.welcomeTopSpace)

        Text(
            text = stringResource(R.string.brand_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        CatWithMapIllustration(
            modifier = AuthModifiers.welcomeIllustration
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingHuge))

        Column(
            modifier = AuthModifiers.welcomeButtons,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
        ) {
            PrimaryButton(
                text = stringResource(R.string.auth_login),
                modifier = Modifier.fillMaxWidth(),
                onClick = onLogin
            )

            SecondaryButton(
                text = stringResource(R.string.auth_register),
                onClick = onRegister,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(Dimens.SpacingLarge))

        Text(
            text = stringResource(R.string.auth_continue_guest),
            style = MaterialTheme.typography.labelLarge,
            textDecoration = TextDecoration.Underline,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.clickable(onClick = onContinueAsGuest)
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSmall))

        Text(
            text = stringResource(R.string.auth_login_problems),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.outline
        )
    }
}
