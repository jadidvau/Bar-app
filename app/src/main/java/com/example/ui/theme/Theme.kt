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

private fun rawPaletteFor(track: ExamTrack, dark: Boolean): TrackPalette = when (track) {
    ExamTrack.BAR_COUNCIL -> if (dark) {
        TrackPalette(
            track = track,
            isDark = true,
            background = BarDarkBg,
            glassSurface = Color(0xFF0E1525),
            glassSurfaceElevated = Color(0xFF162038),
            glassBorder = Color(0x22E5B85B),
            accent = BarAccentDark,
            accentSoft = BarAccentDark.copy(alpha = 0.14f),
            accentOnAccent = Color(0xFF120E04),
            secondaryGlow = Color(0xFF3B82F6),
            heroStart = BarDarkHeroStart,
            heroMid = Color(0xFF0F1A2E),
            heroEnd = BarDarkHeroEnd,
            dockSurface = Color(0xE60B1120)
        )
    } else {
        TrackPalette(
            track = track,
            isDark = false,
            background = LightBackground,
            glassSurface = GlassLightFill,
            glassSurfaceElevated = Color.White,
            glassBorder = Color(0xFFE2DFD5),
            accent = BarAccentLight,
            accentSoft = Color(0xFFFAF2E1),
            accentOnAccent = Color.White,
            secondaryGlow = Color(0xFFE5B85B),
            heroStart = Color(0xFF0F2942),
            heroMid = Color(0xFF163759),
            heroEnd = Color(0xFF081424),
            dockSurface = Color(0xF5FFFFFF)
        )
    }

    ExamTrack.BCS_PRELIM -> if (dark) {
        TrackPalette(
            track = track,
            isDark = true,
            background = BcsDarkBg,
            glassSurface = Color(0xFF0A1A16),
            glassSurfaceElevated = Color(0xFF112A24),
            glassBorder = Color(0x2610B981),
            accent = BcsAccentDark,
            accentSoft = BcsAccentDark.copy(alpha = 0.15f),
            accentOnAccent = Color(0xFF031A12),
            secondaryGlow = BcsGlowDark,
            heroStart = BcsDarkHeroStart,
            heroMid = Color(0xFF09221D),
            heroEnd = BcsDarkHeroEnd,
            dockSurface = Color(0xE6071411)
        )
    } else {
        TrackPalette(
            track = track,
            isDark = false,
            background = LightBackground,
            glassSurface = GlassLightFill,
            glassSurfaceElevated = Color.White,
            glassBorder = Color(0xFFD5E6DF),
            accent = BcsAccentLight,
            accentSoft = Color(0xFFE6F7F1),
            accentOnAccent = Color.White,
            secondaryGlow = Color(0xFF14B8A6),
            heroStart = Color(0xFF064E3B),
            heroMid = Color(0xFF0B5D4A),
            heroEnd = Color(0xFF042620),
            dockSurface = Color(0xF5FFFFFF)
        )
    }

    ExamTrack.BANK_JOB -> if (dark) {
        TrackPalette(
            track = track,
            isDark = true,
            background = BankDarkBg,
            glassSurface = Color(0xFF0C1428),
            glassSurfaceElevated = Color(0xFF13203E),
            glassBorder = Color(0x2838BDF8),
            accent = BankAccentDark,
            accentSoft = BankAccentDark.copy(alpha = 0.15f),
            accentOnAccent = Color(0xFF031424),
            secondaryGlow = BankGlowDark,
            heroStart = BankDarkHeroStart,
            heroMid = Color(0xFF0C1B3D),
            heroEnd = BankDarkHeroEnd,
            dockSurface = Color(0xE6080E21)
        )
    } else {
        TrackPalette(
            track = track,
            isDark = false,
            background = LightBackground,
            glassSurface = GlassLightFill,
            glassSurfaceElevated = Color.White,
            glassBorder = Color(0xFFD4E4F2),
            accent = BankAccentLight,
            accentSoft = Color(0xFFE0F2FE),
            accentOnAccent = Color.White,
            secondaryGlow = Color(0xFF6366F1),
            heroStart = Color(0xFF0C2D6B),
            heroMid = Color(0xFF0F3B82),
            heroEnd = Color(0xFF071633),
            dockSurface = Color(0xF5FFFFFF)
        )
    }

    ExamTrack.POLICE_SI -> if (dark) {
        TrackPalette(
            track = track,
            isDark = true,
            background = PoliceDarkBg,
            glassSurface = PoliceDarkSurface,
            glassSurfaceElevated = PoliceDarkSurfaceElevated,
            glassBorder = Color(0x2CF59E0B),
            accent = PoliceAccentDark,
            accentSoft = PoliceAccentDark.copy(alpha = 0.16f),
            accentOnAccent = Color(0xFF1A0D02),
            secondaryGlow = PoliceGlowDark,
            heroStart = PoliceDarkHeroStart,
            heroMid = Color(0xFF2B0B14),
            heroEnd = PoliceDarkHeroEnd,
            dockSurface = Color(0xE614080D)
        )
    } else {
        TrackPalette(
            track = track,
            isDark = false,
            background = LightBackground,
            glassSurface = GlassLightFill,
            glassSurfaceElevated = Color.White,
            glassBorder = Color(0xFFF0D5DC),
            accent = PoliceAccentLight,
            accentSoft = Color(0xFFFFE4E6),
            accentOnAccent = Color.White,
            secondaryGlow = Color(0xFFF59E0B),
            heroStart = Color(0xFF7F1D1D),
            heroMid = Color(0xFF4C1120),
            heroEnd = Color(0xFF1A0810),
            dockSurface = Color(0xF5FFFFFF)
        )
    }

    ExamTrack.CUSTOM_JOBS -> if (dark) {
        TrackPalette(
            track = track,
            isDark = true,
            background = JobsDarkBg,
            glassSurface = JobsDarkSurface,
            glassSurfaceElevated = JobsDarkSurfaceElevated,
            glassBorder = Color(0x2AA78BFA),
            accent = JobsAccentDark,
            accentSoft = JobsAccentDark.copy(alpha = 0.16f),
            accentOnAccent = Color(0xFF100728),
            secondaryGlow = JobsGlowDark,
            heroStart = JobsDarkHeroStart,
            heroMid = Color(0xFF1A1142),
            heroEnd = JobsDarkHeroEnd,
            dockSurface = Color(0xE60D091E)
        )
    } else {
        TrackPalette(
            track = track,
            isDark = false,
            background = LightBackground,
            glassSurface = GlassLightFill,
            glassSurfaceElevated = Color.White,
            glassBorder = Color(0xFFDFD6F7),
            accent = JobsAccentLight,
            accentSoft = Color(0xFFEDE9FE),
            accentOnAccent = Color.White,
            secondaryGlow = Color(0xFF14B8A6),
            heroStart = Color(0xFF3B1D8F),
            heroMid = Color(0xFF2B1B63),
            heroEnd = Color(0xFF110A29),
            dockSurface = Color(0xF5FFFFFF)
        )
    }
}

val LocalTrackPalette = staticCompositionLocalOf {
    rawPaletteFor(ExamTrack.BAR_COUNCIL, dark = false)
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BarCouncilTheme(
    darkTheme: Boolean,
    isBangla: Boolean,
    activeTrack: ExamTrack = ExamTrack.BAR_COUNCIL,
    content: @Composable () -> Unit
) {
    val target = rawPaletteFor(activeTrack, darkTheme)
    val animSpec = tween<Color>(durationMillis = 420)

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
            primaryContainer = glassElev,
            onPrimaryContainer = DarkTextPrimary,
            secondary = glow,
            onSecondary = Color(0xFF06101B),
            secondaryContainer = accentSoft,
            onSecondaryContainer = accent,
            tertiary = CorrectEmerald,
            onTertiary = Color(0xFF041C14),
            error = Color(0xFFF87171),
            onError = Color(0xFF2D0A06),
            errorContainer = WrongCrimsonBgDark,
            onErrorContainer = Color(0xFFFFD1CE),
            background = bg,
            onBackground = DarkTextPrimary,
            surface = glass,
            onSurface = DarkTextPrimary,
            surfaceVariant = glassElev,
            onSurfaceVariant = DarkTextSecondary,
            outline = Color(0xFF2A3950),
            outlineVariant = Color(0x18FFFFFF)
        )
    } else {
        lightColorScheme(
            primary = when (activeTrack) {
                ExamTrack.BAR_COUNCIL -> LegalNavy
                ExamTrack.BCS_PRELIM -> Color(0xFF065F46)
                ExamTrack.BANK_JOB -> Color(0xFF0C4A6E)
                ExamTrack.POLICE_SI -> Color(0xFF881337)
                ExamTrack.CUSTOM_JOBS -> Color(0xFF4C1D95)
            },
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = LightTextPrimary,
            secondary = accent,
            onSecondary = Color.White,
            secondaryContainer = accentSoft,
            onSecondaryContainer = when (activeTrack) {
                ExamTrack.BAR_COUNCIL -> Color(0xFF6B4C12)
                ExamTrack.BCS_PRELIM -> Color(0xFF065F46)
                ExamTrack.BANK_JOB -> Color(0xFF075985)
                ExamTrack.POLICE_SI -> Color(0xFF9F1239)
                ExamTrack.CUSTOM_JOBS -> Color(0xFF5B21B6)
            },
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
