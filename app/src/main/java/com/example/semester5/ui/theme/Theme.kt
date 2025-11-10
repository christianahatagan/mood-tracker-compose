package com.example.semester5.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary   = Rose500,
    onPrimary = OnPrimaryLight,
    secondary = Rose400,
    onSecondary = OnPrimaryLight,
    tertiary  = Rose300,
    background = Rose50,
    surface    = Rose50,
    onBackground = OnRoseDark,
    onSurface    = OnRoseDark
)

private val DarkColors = darkColorScheme(
    primary   = Rose300,
    onPrimary = OnRoseDark,
    secondary = Rose200,
    background = Color(0xFF1B1215),
    surface    = Color(0xFF22161A),
    onBackground = Color(0xFFFCEBED),
    onSurface    = Color(0xFFFCEBED)
)

@Composable
fun Semester5Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) DarkColors else LightColors
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
