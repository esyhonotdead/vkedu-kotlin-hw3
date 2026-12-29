package com.vasko.vastur.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vasko.vastur.R.font.unbounded_black
import com.vasko.vastur.R.font.unbounded_bold
import com.vasko.vastur.R.font.unbounded_extra_bold
import com.vasko.vastur.R.font.unbounded_extra_light
import com.vasko.vastur.R.font.unbounded_light
import com.vasko.vastur.R.font.unbounded_medium
import com.vasko.vastur.R.font.unbounded_regular
import com.vasko.vastur.R.font.unbounded_semi_bold

val Unbounded = FontFamily(
    Font(unbounded_extra_light, FontWeight.ExtraLight),
    Font(unbounded_light, FontWeight.Light),
    Font(unbounded_regular, FontWeight.Normal),
    Font(unbounded_medium, FontWeight.Medium),
    Font(unbounded_semi_bold, FontWeight.SemiBold),
    Font(unbounded_bold, FontWeight.Bold),
    Font(unbounded_extra_bold, FontWeight.ExtraBold),
    Font(unbounded_black, FontWeight.Black)
)

val Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.Normal,
        fontSize = 8.sp,
        lineHeight = 12.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    bodySmall = TextStyle(
        fontFamily = Unbounded,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

val Typography.bodyRegular: TextStyle
    get() = bodyMedium.copy(fontWeight = FontWeight.Normal)

val Typography.labelRegular: TextStyle
    get() = labelLarge.copy(fontWeight = FontWeight.Normal)

val Typography.terms: TextStyle
    get() = bodySmall.copy(lineHeight = 24.sp)
