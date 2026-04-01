package com.example.todo.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme =
    darkColorScheme(
        primary = PrimaryBlue,
        onPrimary = TextPrimaryDark,
        primaryContainer = PrimaryDark,
        onPrimaryContainer = TextPrimaryDark,
        secondary = PrimaryBlueSecondary,
        onSecondary = TextPrimaryDark,
        background = BackgroundDark,
        onBackground = TextPrimaryDark,
        surface = SurfaceDark,
        onSurface = TextPrimaryDark,
        surfaceVariant = PrimaryDark,
        onSurfaceVariant = TextSecondaryDark,
        error = PriorityHigh,
        outline = TextSecondaryDark,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = PrimaryBlue,
        onPrimary = SurfaceLight,
        primaryContainer = PrimaryBlueSecondary,
        onPrimaryContainer = PrimaryBlue,
        secondary = PrimaryBlue,
        onSecondary = SurfaceLight,
        background = BackgroundLight,
        onBackground = TextPrimaryLight,
        surface = SurfaceLight,
        onSurface = TextPrimaryLight,
        surfaceVariant = BackgroundLight,
        onSurfaceVariant = TextPrimaryLight,
        error = PriorityHigh,
        outline = TextSecondaryLight,
    )

@Composable
fun TodoAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
