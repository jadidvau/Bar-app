package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LegalLightColorScheme = lightColorScheme(
    primary = LegalNavy,
    onPrimary = Color.White,
    primaryContainer = LegalNavyContainer,
    onPrimaryContainer = LegalNavyDark,
    secondary = BrassGold,
    onSecondary = LegalNavyDark,
    secondaryContainer = BrassGoldContainer,
    onSecondaryContainer = Color(0xFF533D12),
    tertiary = CorrectEmerald,
    onTertiary = Color.White,
    error = WrongCrimson,
    onError = Color.White,
    errorContainer = WrongCrimsonBgLight,
    onErrorContainer = WrongCrimson,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFE4E9F0)
)

private val LegalDarkColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = LegalNavyDark,
    primaryContainer = LegalNavyLight,
    onPrimaryContainer = Color(0xFFEBF3FC),
    secondary = BrassGoldLight,
    onSecondary = LegalNavyDark,
    secondaryContainer = Color(0xFF3A301A),
    onSecondaryContainer = BrassGoldLight,
    tertiary = Color(0xFF34B383),
    onTertiary = Color(0xFF062116),
    error = Color(0xFFEF6B5D),
    onError = Color(0xFF2D0A06),
    errorContainer = WrongCrimsonBgDark,
    onErrorContainer = Color(0xFFFFCFC9),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF233040)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun BarCouncilTheme(
    darkTheme: Boolean,
    isBangla: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LegalDarkColorScheme else LegalLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = appTypography(isBangla),
        shapes = AppShapes,
        content = content
    )
}
