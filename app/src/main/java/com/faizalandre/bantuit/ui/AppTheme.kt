package com.faizalandre.bantuit.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.faizalandre.bantuit.model.AccessibilitySettings

@Composable
fun BantuITTheme(
    settings: AccessibilitySettings,
    content: @Composable () -> Unit
) {
    val useDarkMode = settings.darkMode || isSystemInDarkTheme()

    val lightScheme = if (settings.highContrast) {
        lightColorScheme(
            primary = Color(0xFF003B8F),
            onPrimary = Color.White,
            background = Color.White,
            onBackground = Color.Black,
            surface = Color.White,
            onSurface = Color.Black,
            secondary = Color(0xFF004D40)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF0B57D0),
            secondary = Color(0xFF146C43)
        )
    }

    val darkScheme = if (settings.highContrast) {
        darkColorScheme(
            primary = Color(0xFFBFD7FF),
            onPrimary = Color.Black,
            background = Color.Black,
            onBackground = Color.White,
            surface = Color(0xFF101010),
            onSurface = Color.White,
            secondary = Color(0xFFA8F0D0)
        )
    } else {
        darkColorScheme(
            primary = Color(0xFFADC6FF),
            secondary = Color(0xFF8FDDB2)
        )
    }

    val currentDensity = LocalDensity.current
    val fontScale = if (settings.largeText) 1.25f else 1.0f

    CompositionLocalProvider(
        LocalDensity provides Density(
            density = currentDensity.density,
            fontScale = fontScale
        )
    ) {
        MaterialTheme(
            colorScheme = if (useDarkMode) darkScheme else lightScheme,
            content = content
        )
    }
}