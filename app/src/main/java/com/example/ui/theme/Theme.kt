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

private val LightColorScheme = lightColorScheme(
    primary = MedTealPrimary,
    onPrimary = Color.White,
    primaryContainer = MedTealContainer,
    onPrimaryContainer = MedOnTealContainer,
    secondary = MedTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = MedTealContainer,
    onSecondaryContainer = MedOnTealContainer,
    tertiary = MedAmberWarning,
    onTertiary = Color.White,
    tertiaryContainer = MedAmberContainer,
    onTertiaryContainer = MedOnAmberContainer,
    background = MedBgLight,
    onBackground = Color(0xFF1A2627),
    surface = MedSurfaceLight,
    onSurface = Color(0xFF1A2627),
    surfaceVariant = MedSurfaceVariantLight,
    onSurfaceVariant = Color(0xFF435354),
    error = MedRedDanger,
    onError = Color.White,
    errorContainer = MedRedContainer,
    onErrorContainer = MedOnRedContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = MedTealPrimaryDark,
    onPrimary = Color(0xFF04282B),
    primaryContainer = MedTealDark,
    onPrimaryContainer = MedTealContainer,
    secondary = MedTealSecondaryDark,
    onSecondary = Color(0xFF073337),
    secondaryContainer = MedSurfaceVariantDark,
    onSecondaryContainer = MedTealContainer,
    tertiary = MedAmberWarning,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF451A03),
    onTertiaryContainer = MedAmberContainer,
    background = MedBgDark,
    onBackground = Color(0xFFE2EBE9),
    surface = MedSurfaceDark,
    onSurface = Color(0xFFE2EBE9),
    surfaceVariant = MedSurfaceVariantDark,
    onSurfaceVariant = Color(0xFFA0B3B2),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = MedRedContainer
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set false to prioritize brand teal healthcare palette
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
