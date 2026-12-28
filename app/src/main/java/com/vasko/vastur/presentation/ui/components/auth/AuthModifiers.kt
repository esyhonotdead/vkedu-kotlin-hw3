package com.vasko.vastur.presentation.ui.components.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vasko.vastur.presentation.ui.theme.Dimens

internal class AuthModifiers private constructor() {
    companion object {
        val welcomeTopSpace = Modifier.height(112.dp)
        val welcomeIllustration = Modifier.requiredSize(width = 420.dp, height = 384.dp)
        val welcomeButtons = Modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth()
        val loginIllustration = Modifier.size(width = 58.dp, height = 64.dp)
        val registerIllustration = Modifier
            .size(width = 48.dp, height = 54.dp)
            .offset(y = (-18).dp)
        val termsSpacing = Modifier.height(64.dp)
        val authHeader = Modifier.padding(top = 40.dp, bottom = Dimens.SpacingExtraLarge)
    }
}
