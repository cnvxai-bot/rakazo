package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.model.ThemeScheme

@Composable
fun RakazoTheme(
    themeScheme: String = ThemeScheme.DARK.id,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeScheme) {
        ThemeScheme.LIGHT.id -> false
        ThemeScheme.SYSTEM.id -> isSystemInDarkTheme()
        else -> true
    }

    val tokens = if (darkTheme) DarkRakazoColors else LightRakazoColors

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = tokens.primary,
            onPrimary = tokens.primaryForeground,
            secondary = tokens.secondary,
            onSecondary = tokens.foreground,
            background = tokens.background,
            onBackground = tokens.foreground,
            surface = tokens.sidebar,
            onSurface = tokens.foreground,
            surfaceVariant = tokens.card,
            onSurfaceVariant = tokens.mutedForeground,
            outline = tokens.border,
            error = tokens.destructive,
            onError = tokens.primaryForeground
        )
    } else {
        lightColorScheme(
            primary = tokens.primary,
            onPrimary = tokens.primaryForeground,
            secondary = tokens.secondary,
            onSecondary = tokens.foreground,
            background = tokens.background,
            onBackground = tokens.foreground,
            surface = tokens.sidebar,
            onSurface = tokens.foreground,
            surfaceVariant = tokens.card,
            onSurfaceVariant = tokens.mutedForeground,
            outline = tokens.border,
            error = tokens.destructive,
            onError = tokens.primaryForeground
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalRakazoColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RakazoTypography,
            content = content
        )
    }
}

object RakazoThemeTokens {
    val colors: RakazoColors
        @Composable get() = LocalRakazoColors.current
}
