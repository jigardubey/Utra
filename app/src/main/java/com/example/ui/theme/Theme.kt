package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = StoreBluePrimaryDark,
    onPrimary = Color(0xFF00325B),
    primaryContainer = StoreBlueContainerDark,
    onPrimaryContainer = StoreOnBlueContainerDark,
    secondary = StoreBlueSecondaryDark,
    onSecondary = Color(0xFF00364A),
    background = StoreDarkBackground,
    surface = StoreDarkSurface,
    surfaceVariant = StoreDarkSurfaceVariant,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF8FAFC)
)

private val LightColorScheme = lightColorScheme(
    primary = StoreBluePrimary,
    onPrimary = Color.White,
    primaryContainer = StoreBlueContainer,
    onPrimaryContainer = StoreOnBlueContainer,
    secondary = StoreBlueSecondary,
    onSecondary = Color.White,
    background = StoreLightBackground,
    surface = StoreLightSurface,
    surfaceVariant = StoreLightSurfaceVariant,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B),
    outline = StoreLightOutline,
    outlineVariant = Color(0xFFE2E8F0)
)

@Composable
fun StoreHouseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set false to preserve custom brand blue identity
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

