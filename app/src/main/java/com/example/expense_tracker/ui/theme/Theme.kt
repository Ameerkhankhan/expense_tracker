package com.example.expense_tracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush

private val DarkColorScheme = darkColorScheme(
    primary = VioletLight,
    onPrimary = VioletDark,
    secondary = TealLight,
    tertiary = Coral,
    background = DarkBackground,
    surface = DarkSurface,
)

private val LightColorScheme = lightColorScheme(
    primary = Violet,
    secondary = Teal,
    tertiary = Coral,
)

/**
 * The app's screen-background gradient, provided by the theme so every screen can
 * paint the same wash without re-declaring colors. Read it with
 * `LocalAppGradient.current` and apply via `Modifier.background(...)`.
 */
val LocalAppGradient = staticCompositionLocalOf<Brush> {
    error("LocalAppGradient not provided — wrap content in Expense_TrackerTheme")
}

@Composable
fun Expense_TrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is disabled so the brand gradient and palette stay consistent
    // across devices. Flip this to true to opt back into Material You wallpaper colors.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val gradient = Brush.verticalGradient(
        if (darkTheme) listOf(GradientDarkTop, GradientDarkMid, GradientDarkBottom)
        else listOf(GradientLightTop, GradientLightMid, GradientLightBottom),
    )

    CompositionLocalProvider(LocalAppGradient provides gradient) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
