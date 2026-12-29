package com.andreysales.happybirthday.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.em

private val BirthdayColors = lightColorScheme(
    primary = Color(0xFFD81B70),
    secondary = Color(0xFF5B1FBF),
)

private val BirthdayTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily(Typeface.create("casual", Typeface.BOLD)),
        lineHeight = 1.2.em,
        letterSpacing = 0.02.em,
    ),
)

@Composable
fun HappyBirthdayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BirthdayColors,
        typography = BirthdayTypography,
        content = content,
    )
}
