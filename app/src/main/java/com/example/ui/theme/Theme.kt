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

private val ElegantDarkColorScheme = darkColorScheme(
    primary = IceBlueHero,
    onPrimary = IceBlueHeroText,
    primaryContainer = ElegantIconBg,
    onPrimaryContainer = IceBlueHero,
    secondary = DarkNavyPill,
    onSecondary = Color.White,
    secondaryContainer = ElegantSurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = TempWarm,
    onTertiary = Color.Black,
    tertiaryContainer = ElegantIconBg,
    onTertiaryContainer = TempWarm,
    background = ElegantBackground,
    onBackground = TextPrimary,
    surface = ElegantSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElegantSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = ElegantCardBorder
)

private val ElegantLightColorScheme = lightColorScheme(
    primary = DarkNavyPill,
    onPrimary = Color.White,
    primaryContainer = IceBlueHero,
    onPrimaryContainer = IceBlueHeroText,
    secondary = Color(0xFF00639A),
    onSecondary = Color.White,
    background = Color(0xFFFBF8FD),
    onBackground = Color(0xFF191C1E),
    surface = Color(0xFFFBF8FD),
    onSurface = Color(0xFF191C1E),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ElegantDarkColorScheme else ElegantLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
