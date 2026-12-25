package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ExamTrack

@Immutable
data class TrackPalette(
    val track: ExamTrack,
    val isDark: Boolean,
    val background: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorder: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentOnAccent: Color,
    val secondaryGlow: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val dockSurface: Color
)

/**
 * Unified boutique-agency editorial palette across all tracks:
 * - Light: Warm Alabaster Paper (#F6F5F1), pure white cards (#FFFFFF), #E6E3DC hairline, Ink (#14171F), Brass (#B0893E)
 * - Dark: Matte Graphite (#0A0C10), #13161E cards, 7% white hairline, Champagne (#D8B365)
 * Only subtle semantic badge/tag contrast differentiates tracks without rainbow clutter.
 */
private fun rawPaletteFor(track: ExamTrack, dark: Boolean): TrackPalette = if (dark) {
    TrackPalette(
        track = track,
        isDark = true,
        background = DarkBackground,
        glassSurface = DarkSurface,
        glassSurfaceElevated = DarkSurfaceElevated,
        glassBorder = DarkOutlineSubtle,
        accent = BrassGoldChampagne,
        accentSoft = BrassGoldChampagne.copy(alpha = 0.13f),
        accentOnAccent = Color(0xFF14110A),
        secondaryGlow = Color(0xFF282E3B),
        heroStart = HeroMatteStart,
        heroMid = HeroMatteMid,
        heroEnd = HeroMatteEnd,
        dockSurface = Color(0xF011141B)
    )
} else {
    TrackPalette(
        track = track,
        isDark = false,
        background = LightBackground,
        glassSurface = LightSurface,
        glassSurfaceElevated = LightSurfaceMuted,
        glassBorder = LightOutlineSubtle,
        accent = BrassGold,
        accentSoft = BrassGoldContainer,
        accentOnAccent = Color(0xFFFFFFFF),
        secondaryGlow = Color(0xFFEAE6DD),
        heroStart = HeroMatteStart,
        heroMid = HeroMatteMid,
        heroEnd = HeroMatteEnd,
        dockSurface = Color(0xF5FFFFFF)
    )
}

val LocalTrackPalette = staticCompositionLocalOf {
    rawPaletteFor(ExamTrack.BAR_COUNCIL, dark = false)
}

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
    activeTrack: ExamTrack = ExamTrack.BAR_COUNCIL,
    content: @Composable () -> Unit
) {
    val target = rawPaletteFor(activeTrack, darkTheme)
    val animSpec = tween<Color>(durationMillis = 360)

    val bg by animateColorAsState(target.background, animSpec, label = "themeBg")
    val glass by animateColorAsState(target.glassSurface, animSpec, label = "themeGlass")
    val glassElev by animateColorAsState(target.glassSurfaceElevated, animSpec, label = "themeGlassElev")
    val glassBorder by animateColorAsState(target.glassBorder, animSpec, label = "themeGlassBorder")
    val accent by animateColorAsState(target.accent, animSpec, label = "themeAccent")
    val accentSoft by animateColorAsState(target.accentSoft, animSpec, label = "themeAccentSoft")
    val glow by animateColorAsState(target.secondaryGlow, animSpec, label = "themeGlow")
    val heroStart by animateColorAsState(target.heroStart, animSpec, label = "themeHeroStart")
    val heroMid by animateColorAsState(target.heroMid, animSpec, label = "themeHeroMid")
    val heroEnd by animateColorAsState(target.heroEnd, animSpec, label = "themeHeroEnd")
    val dockSurface by animateColorAsState(target.dockSurface, animSpec, label = "themeDock")

    val animatedPalette = TrackPalette(
        track = activeTrack,
        isDark = darkTheme,
        background = bg,
        glassSurface = glass,
        glassSurfaceElevated = glassElev,
        glassBorder = glassBorder,
        accent = accent,
        accentSoft = accentSoft,
        accentOnAccent = target.accentOnAccent,
        secondaryGlow = glow,
        heroStart = heroStart,
        heroMid = heroMid,
        heroEnd = heroEnd,
        dockSurface = dockSurface
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent,
            onPrimary = target.accentOnAccent,
            primaryContainer = DarkSurfaceElevated,
            onPrimaryContainer = DarkTextPrimary,
            secondary = BrassGold,
            onSecondary = Color(0xFF14110A),
            secondaryContainer = accentSoft,
            onSecondaryContainer = BrassGoldChampagne,
            tertiary = CorrectEmerald,
            onTertiary = Color(0xFFF4F4F5),
            error = Color(0xFFD96B6B),
            onError = Color(0xFF260B0B),
            errorContainer = WrongCrimsonBgDark,
            onErrorContainer = Color(0xFFF5C9C9),
            background = bg,
            onBackground = DarkTextPrimary,
            surface = glass,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkOutline,
            outlineVariant = DarkOutlineSubtle
        )
    } else {
        lightColorScheme(
            primary = LightInkIcon,
            onPrimary = Color.White,
            primaryContainer = BrassGoldContainer,
            onPrimaryContainer = LightTextPrimary,
            secondary = BrassGold,
            onSecondary = Color.White,
            secondaryContainer = BrassGoldContainer,
            onSecondaryContainer = Color(0xFF5D461C),
            tertiary = CorrectEmerald,
            onTertiary = Color.White,
            error = WrongCrimson,
            onError = Color.White,
            errorContainer = WrongCrimsonBgLight,
            onErrorContainer = WrongCrimson,
            background = bg,
            onBackground = LightTextPrimary,
            surface = glass,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightTextSecondary,
            outline = LightOutline,
            outlineVariant = LightOutlineSubtle
        )
    }

    CompositionLocalProvider(LocalTrackPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(isBangla),
            shapes = AppShapes,
            content = content
        )
    }
}
