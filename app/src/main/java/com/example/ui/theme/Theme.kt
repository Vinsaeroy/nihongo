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
    onPrimary = Color(0xFFF6F7F8),
    primaryContainer = SumiIndigoContainer,
    onPrimaryContainer = OnSumiIndigoContainer,
    secondary = SumiIndigoLight,
    onSecondary = Color(0xFFF6F7F8),
    secondaryContainer = Color(0xFFDFE2E7),
    onSecondaryContainer = Color(0xFF22252B),
    tertiary = MatchaGreen,
    onTertiary = Color(0xFFF6F7F8),
    tertiaryContainer = MatchaContainer,
    onTertiaryContainer = OnMatchaContainer,
    background = WashiCream,
    onBackground = InkCharcoal,
    surface = WashiSurface,
    onSurface = InkCharcoal,
    surfaceVariant = WashiSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WashiOutline,
    outlineVariant = WashiOutlineSoft,
    error = Color(0xFF8C4646),
    onError = Color.White,
    errorContainer = Color(0xFFEBDCDC),
    onErrorContainer = Color(0xFF421C1C)
)

private val DarkDojoColorScheme = darkColorScheme(
    primary = Color(0xFFDCDFE5),
    onPrimary = Color(0xFF191C20),
    primaryContainer = Color(0xFF353A42),
    onPrimaryContainer = Color(0xFFECEEF1),
    secondary = Color(0xFFB3B8C2),
    onSecondary = Color(0xFF1E2126),
    secondaryContainer = Color(0xFF30353D),
    onSecondaryContainer = Color(0xFFE1E4E9),
    tertiary = MatchaGreenLight,
    onTertiary = Color(0xFF13221C),
    tertiaryContainer = Color(0xFF2A3B34),
    onTertiaryContainer = MatchaContainer,
    background = NightIndigoBg,
    onBackground = IvoryText,
    surface = NightIndigoSurface,
    onSurface = IvoryText,
    surfaceVariant = NightIndigoSurfaceVariant,
    onSurfaceVariant = IvoryMuted,
    outline = NightOutline,
    outlineVariant = NightOutlineSoft,
    error = Color(0xFFD99898),
    onError = Color(0xFF3B1515),
    errorContainer = Color(0xFF4A2525),
    onErrorContainer = Color(0xFFF4DADA)
)

val DojoShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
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
