package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightDojoColorScheme = lightColorScheme(
    primary = SumiIndigo,
    onPrimary = Color.White,
    primaryContainer = SumiIndigoContainer,
    onPrimaryContainer = OnSumiIndigoContainer,
    secondary = ToriiVermilion,
    onSecondary = Color.White,
    secondaryContainer = ToriiContainer,
    onSecondaryContainer = OnToriiContainer,
    tertiary = MatchaGreen,
    onTertiary = Color.White,
    tertiaryContainer = MatchaContainer,
    onTertiaryContainer = OnMatchaContainer,
    background = WashiCream,
    onBackground = InkCharcoal,
    surface = WashiSurface,
    onSurface = InkCharcoal,
    surfaceVariant = WashiSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WashiOutline,
    outlineVariant = Color(0xFFE7DFD3),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val DarkDojoColorScheme = darkColorScheme(
    primary = Color(0xFF9EC0F2),
    onPrimary = Color(0xFF0A1B33),
    primaryContainer = SumiIndigoLight,
    onPrimaryContainer = Color(0xFFE1ECFF),
    secondary = ToriiVermilionLight,
    onSecondary = Color(0xFF420605),
    secondaryContainer = Color(0xFF6B1C19),
    onSecondaryContainer = ToriiContainer,
    tertiary = MatchaGreenLight,
    onTertiary = Color(0xFF04291A),
    tertiaryContainer = Color(0xFF1A4B38),
    onTertiaryContainer = MatchaContainer,
    background = NightIndigoBg,
    onBackground = IvoryText,
    surface = NightIndigoSurface,
    onSurface = IvoryText,
    surfaceVariant = NightIndigoSurfaceVariant,
    onSurfaceVariant = IvoryMuted,
    outline = NightOutline,
    outlineVariant = Color(0xFF28374E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

val DojoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NihongoDojoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkDojoColorScheme else LightDojoColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DojoShapes,
        content = content
    )
}
