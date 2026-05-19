package com.example.hlplf_pract3.ui.theme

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
    primary = NightCedar,
    onPrimary = NightSand,
    primaryContainer = NightSand,
    onPrimaryContainer = NightCedar,
    secondary = NightPine,
    onSecondary = NightSand,
    secondaryContainer = NightMist,
    onSecondaryContainer = NightCocoa,
    tertiary = NightClay,
    tertiaryContainer = Color(0xFF4B2E20),
    background = Color(0xFF171210),
    surface = Color(0xFF211A17),
    surfaceVariant = Color(0xFF3A2F2A),
    onSurface = NightCocoa,
    onSurfaceVariant = Color(0xFFD5C3B8),
    errorContainer = Color(0xFF8F4B4B),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = Cedar,
    onPrimary = Color.White,
    primaryContainer = Sand,
    onPrimaryContainer = Cocoa,
    secondary = Pine,
    onSecondary = Color.White,
    secondaryContainer = Mist,
    onSecondaryContainer = Pine,
    tertiary = Clay,
    tertiaryContainer = Color(0xFFFFDFC8),
    onTertiaryContainer = Cocoa,
    background = Color(0xFFFFFBF7),
    surface = Color(0xFFFFFBF7),
    surfaceVariant = Color(0xFFF2E6DC),
    onSurface = Cocoa,
    onSurfaceVariant = Color(0xFF6B5C55),
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF410001)
)

@Composable
fun Hlplfpract3Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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
