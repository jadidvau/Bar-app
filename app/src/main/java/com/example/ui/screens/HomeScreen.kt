package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UiStrings
import com.example.model.ExamTrack
import com.example.model.ThemeMode
import com.example.ui.components.AmbientWeatherStrip
import com.example.ui.components.AppLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.springBounce
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldChampagne
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.DarkIconGlyph
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.HeroMatteEnd
import com.example.ui.theme.HeroMatteMid
import com.example.ui.theme.HeroMatteStart
import com.example.ui.theme.LightInkIcon
import com.example.ui.theme.LightOutlineSubtle
import com.example.ui.theme.LightSurfaceMuted
import com.example.ui.theme.LocalTrackPalette
import com.example.viewmodel.PrepUiState

private data class GridFeatureTile(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val icon: ImageVector,
    val badge: String? = null,
    val badgeColor: Color = BrassGold,
    val badgeTextColor: Color = Color.White,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    state: PrepUiState,
    strings: UiStrings,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onRefreshWeather: () -> Unit = {},
    onOpenProfileTab: () -> Unit,
    onOpenTrackSwitcher: () -> Unit,
    onOpenBankTab: () -> Unit,
    onOpenExamsTab: () -> Unit,
    onOpenLawAi: () -> Unit,
    onOpenStudyMode: () -> Unit,
    onOpenPdfNotes: () -> Unit,
    onOpenDailyGk: () -> Unit,
    onOpenDailyGkQuiz: () -> Unit,
    onOpenAutoSync: () -> Unit,
    onStartFullMock: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val isBn = strings.isBn
    val brass = if (palette.isDark) BrassGoldChampagne else BrassGold

    val activeTotal = state.activeQuestions.size
    val activeUnseen = state.activeTotalUnseen
    val activeDone = (activeTotal - activeUnseen).coerceAtLeast(0)
    val masteryFraction = if (activeTotal > 0) (activeDone.toFloat() / activeTotal.toFloat()).coerceIn(0f, 1f) else 0f
    val masteryPct = (masteryFraction * 100).toInt()
    val animatedProgress by animateFloatAsState(
        targetValue = masteryFraction,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "homeMasteryProgress"
    )

    // Unified monochrome editorial tiles — ONLY tiny restrained brass/emerald badges
    val row1 = listOf(
        GridFeatureTile("bank", "Question Bank", "প্রশ্নব্যাংক", Icons.Rounded.LibraryBooks, onClick = onOpenBankTab),
        GridFeatureTile("practice", "Practice", "প্র্যাকটিস", Icons.Rounded.Quiz, onClick = onOpenExamsTab),
        GridFeatureTile("tracks", "My Tracks", "আমার প্রস্তুতি", Icons.Rounded.GridView, onClick = onOpenTrackSwitcher),
        GridFeatureTile(
            id = "law_ai",
            labelEn = "Law AI",
            labelBn = "আইন AI",
            icon = Icons.Rounded.AutoAwesome,
            badge = "AI",
            badgeColor = if (palette.isDark) BrassGoldChampagne else BrassGold,
            badgeTextColor = if (palette.isDark) Color(0xFF14110A) else Color.White,
            onClick = onOpenLawAi
        )
    )
    val row2 = listOf(
        GridFeatureTile("study", "Study Mode", "প্রশ্ন পড়ুন", Icons.Rounded.MenuBook, onClick = onOpenStudyMode),
        GridFeatureTile("pdf", "PDF & Notes", "PDF ও নোট", Icons.Rounded.Description, onClick = onOpenPdfNotes),
        GridFeatureTile(
            id = "daily_gk",
            labelEn = "Daily GK",
            labelBn = "দৈনিক GK",
            icon = Icons.Rounded.Newspaper,
            badge = if (state.todayGkCount > 0) "${state.todayGkCount}" else "LIVE",
            badgeColor = CorrectEmerald,
            badgeTextColor = Color.White,
            onClick = onOpenDailyGk
        ),
        GridFeatureTile("sync", "Auto-Sync", "অটো-সিঙ্ক", Icons.Rounded.CloudSync, onClick = onOpenAutoSync)
    )

    val trackShortLabel = when (state.activeTrack) {
        ExamTrack.BAR_COUNCIL -> if (isBn) "বার • BCS • ব্যাংক" else "Bar • BCS • Bank"
        ExamTrack.BCS_PRELIM -> if (isBn) "বিসিএস (${state.bcsQuestions.size})" else "BCS (${state.bcsQuestions.size})"
        ExamTrack.BANK_JOB -> if (isBn) "ব্যাংক (${state.bankQuestions.size})" else "Bank (${state.bankQuestions.size})"
        ExamTrack.POLICE_SI -> if (isBn) "পুলিশ SI (${state.policeSiQuestions.size})" else "Police SI (${state.policeSiQuestions.size})"
        ExamTrack.CUSTOM_JOBS -> if (isBn) state.activeCustomJobTrack.shortBn else state.activeCustomJobTrack.shortEn
    }

    val heroTitle = when (state.activeTrack) {
        ExamTrack.BAR_COUNCIL -> if (isBn) "বার কাউন্সিল ও বিসিএস\nপূর্ণাঙ্গ মক টেস্ট" else "Bar Council & BCS\nFull Mock Exam"
        ExamTrack.BCS_PRELIM -> if (isBn) "পূর্ণাঙ্গ বিসিএস প্রিলি\nনন-রিপিটিং মক" else "BCS Prelim\nNon-Repeating Mock"
        ExamTrack.BANK_JOB -> if (isBn) "ব্যাংক জব প্রিলি\nপূর্ণাঙ্গ মক" else "Bank Job Prelim\nFull Mock Challenge"
        ExamTrack.POLICE_SI -> if (isBn) "পুলিশ SI স্পেশাল\nমক পরীক্ষা" else "Police SI Special\nMock Examination"
        ExamTrack.CUSTOM_JOBS -> if (isBn) "${state.activeCustomJobTrack.shortBn}\nমক পরীক্ষা" else "${state.activeCustomJobTrack.nameEn}\nMock Exam"
    }

    val heroMeta = if (isBn) {
        "${state.allQuestions.size} আইন  ·  ${state.bcsQuestions.size} BCS  ·  দৈনিক GK"
    } else {
        "${state.allQuestions.size} Law  ·  ${state.bcsQuestions.size} BCS  ·  Live Daily GK"
    }

    val themeModeBadgeText = when (state.themeMode) {
        ThemeMode.AUTO -> "A"
        ThemeMode.LIGHT -> null
        ThemeMode.DARK -> null
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 0. Razor-thin Live Ambient Date + Location + Weather Micro-Widget
            item {
                AmbientWeatherStrip(
                    weather = state.ambientWeather,
                    isLoading = state.ambientWeatherLoading,
                    isBn = isBn,
                    onRefresh = onRefreshWeather
                )
            }

            // 1. Editorial Header (non-truncating neutral title + restrained controls)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .clickable(onClick = onOpenProfileTab)
                                .testTag("home_profile_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            AppLogo(
                                size = 42.dp,
                                animatedGlow = false,
                                useRasterHighDetail = true
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            val headerTitle = if (state.userDisplayName.isNotBlank()) {
                                if (isBn) "হ্যালো, ${state.userDisplayName}" else "Hello, ${state.userDisplayName}"
                            } else {
                                if (isBn) "বার ও জব প্রস্তুতি" else "Bar & Job Prep"
                            }
                            Text(
                                text = headerTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    letterSpacing = (-0.2).sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("home_header_title")
                            )
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenTrackSwitcher)
                                    .padding(vertical = 2.dp)
                                    .testTag("home_track_selector_pill"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = trackShortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch track",
                                    tint = brass,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Right: Restrained Streak Pill + Lang Toggle + 3-State Theme (Auto / Light / Dark)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (palette.isDark) DarkSurfaceElevated else LightSurfaceMuted,
                            border = BorderStroke(
                                1.dp,
                                if (palette.isDark) Color(0x14FFFFFF) else LightOutlineSubtle
                            ),
                            modifier = Modifier.testTag("home_streak_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Daily study streak",
                                    tint = brass,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${state.studyStreakCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("home_lang_toggle")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = if (palette.isDark) DarkSurfaceElevated else LightSurfaceMuted,
                                border = BorderStroke(
                                    1.dp,
                                    if (palette.isDark) Color(0x14FFFFFF) else LightOutlineSubtle
                                )
                            ) {
                                Text(
                                    text = if (isBn) "EN" else "বাং",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier.testTag("home_theme_toggle")
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Icon(
                                    imageVector = when (state.themeMode) {
                                        ThemeMode.AUTO -> Icons.Rounded.BrightnessAuto
                                        ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                        ThemeMode.DARK -> Icons.Rounded.DarkMode
                                    },
                                    contentDescription = "Theme mode: ${state.themeMode.name}",
                                    tint = if (state.themeMode == ThemeMode.AUTO || palette.isDark) {
                                        brass
                                    } else {
                                        LightInkIcon
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                                if (themeModeBadgeText != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = brass
                                    ) {
                                        Text(
                                            text = themeModeBadgeText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (palette.isDark) Color(0xFF14110A) else Color.White,
                                            modifier = Modifier.padding(horizontal = 2.5.dp, vertical = 0.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Unified Monochrome Editorial 4×2 Feature Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row1.forEach { tile ->
                            EditorialSquircleTile(
                                tile = tile,
                                isBn = isBn,
                                isDark = palette.isDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row2.forEach { tile ->
                            EditorialSquircleTile(
                                tile = tile,
                                isBn = isBn,
                                isDark = palette.isDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Refined Matte Charcoal-Navy Hero Mock Card
            item {
                val ctaInteraction = remember { MutableInteractionSource() }
                val ctaPressed by ctaInteraction.collectIsPressedAsState()

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = HeroMatteStart,
                    border = BorderStroke(1.dp, Color(0x38D8B365)),
                    shadowElevation = if (palette.isDark) 0.dp else 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(HeroMatteStart, HeroMatteMid, HeroMatteEnd)
                                    )
                                )
                        )

                        // Delicate geometric line-art crest on the right
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                                .align(Alignment.CenterEnd)
                        ) {
                            val cx = size.width * 0.85f
                            val cy = size.height * 0.50f
                            val r = size.height * 0.34f
                            val fineLine = BrassGoldChampagne.copy(alpha = 0.14f)

                            drawCircle(color = fineLine, radius = r * 1.18f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
                            drawCircle(color = BrassGoldChampagne.copy(alpha = 0.08f), radius = r * 1.56f, center = Offset(cx, cy), style = Stroke(width = 1f))

                            val shield = Path().apply {
                                moveTo(cx, cy - r * 0.74f)
                                lineTo(cx + r * 0.58f, cy - r * 0.44f)
                                lineTo(cx + r * 0.48f, cy + r * 0.22f)
                                lineTo(cx, cy + r * 0.74f)
                                lineTo(cx - r * 0.48f, cy + r * 0.22f)
                                lineTo(cx - r * 0.58f, cy - r * 0.44f)
                                close()
                            }
                            drawPath(shield, color = BrassGoldChampagne.copy(alpha = 0.26f), style = Stroke(width = 1.6f))
                            drawLine(
                                color = BrassGoldChampagne.copy(alpha = 0.30f),
                                start = Offset(cx, cy - r * 0.36f),
                                end = Offset(cx, cy + r * 0.32f),
                                strokeWidth = 1.6f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = BrassGoldChampagne.copy(alpha = 0.30f),
                                start = Offset(cx - r * 0.28f, cy - r * 0.16f),
                                end = Offset(cx + r * 0.28f, cy - r * 0.16f),
                                strokeWidth = 1.6f,
                                cap = StrokeCap.Round
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .padding(horizontal = 22.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isBn) "নন-রিপিটিং মক ইঞ্জিন" else "NON-REPEATING MOCK ENGINE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.1.sp
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = BrassGoldChampagne
                            )

                            Text(
                                text = heroTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    letterSpacing = (-0.3).sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4F4F5),
                                lineHeight = 27.sp
                            )

                            Text(
                                text = heroMeta,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA7B0C0)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = onStartFullMock,
                                interactionSource = ctaInteraction,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrassGoldChampagne,
                                    contentColor = Color(0xFF14110A)
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .springBounce(ctaPressed, 0.95f)
                                    .testTag("home_start_mock_cta")
                            ) {
                                Text(
                                    text = if (isBn) "মক শুরু করুন" else "Start Mock",
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.1.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Editorial "Your Prep Journey" Card with Two-Tone Brushed Gold Bar
            item {
                val completedSteps = listOf(
                    state.journeyDailyGkDone,
                    state.journeyLawAiDone,
                    state.journeyFullMockDone
                ).count { it }

                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "আপনার প্রস্তুতি যাত্রা" else "Your Prep Journey",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        letterSpacing = (-0.2).sp
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBn) {
                                        "$masteryPct% সম্পন্ন · চালিয়ে যান"
                                    } else {
                                        "$masteryPct% completed · Steady progress"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (palette.isDark) DarkSurfaceElevated else LightSurfaceMuted,
                                border = BorderStroke(
                                    1.dp,
                                    if (palette.isDark) Color(0x14FFFFFF) else LightOutlineSubtle
                                )
                            ) {
                                Text(
                                    text = "$completedSteps / 3",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = brass,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Single sleek two-tone brushed gold progress bar on neutral track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (palette.isDark) Color(0xFF222631) else Color(0xFFEAE7E0)
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedProgress.coerceAtLeast(if (activeDone > 0) 0.04f else 0f))
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(BrassGold, BrassGoldChampagne)
                                        )
                                    )
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            JourneyActionRow(
                                label = if (isBn) "আজকের দৈনিক GK কুইজ দিন" else "Take Today's Daily GK Quiz",
                                completed = state.journeyDailyGkDone,
                                brass = brass,
                                isDark = palette.isDark,
                                onClick = onOpenDailyGkQuiz,
                                testTag = "journey_daily_gk"
                            )
                            JourneyActionRow(
                                label = if (isBn) "BD Law AI-তে একটি ধারা জিজ্ঞাসা করুন" else "Ask a Section in BD Law AI",
                                completed = state.journeyLawAiDone,
                                brass = brass,
                                isDark = palette.isDark,
                                onClick = onOpenLawAi,
                                testTag = "journey_law_ai"
                            )
                            JourneyActionRow(
                                label = if (isBn) "১টি পূর্ণাঙ্গ মক পরীক্ষা সম্পন্ন করুন" else "Complete 1 Full Mock Exam",
                                completed = state.journeyFullMockDone,
                                brass = brass,
                                isDark = palette.isDark,
                                onClick = onOpenExamsTab,
                                testTag = "journey_full_mock"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialSquircleTile(
    tile: GridFeatureTile,
    isBn: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val surfaceBg = if (isDark) DarkSurfaceElevated else Color(0xFFFFFFFF)
    val borderColor = if (isDark) Color(0x12FFFFFF) else LightOutlineSubtle
    val glyphColor = if (isDark) DarkIconGlyph else LightInkIcon

    Column(
        modifier = modifier
            .springBounce(pressed, 0.95f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(
                    color = if (isDark) BrassGoldChampagne else BrassGold
                ),
                onClick = tile.onClick
            )
            .padding(vertical = 4.dp)
            .testTag("home_grid_${tile.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = surfaceBg,
                border = BorderStroke(1.dp, borderColor),
                shadowElevation = if (isDark) 0.dp else 0.75.dp,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = if (isBn) tile.labelBn else tile.labelEn,
                        tint = glyphColor,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            if (!tile.badge.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = tile.badgeColor,
                    border = BorderStroke(
                        1.5.dp,
                        if (isDark) Color(0xFF0A0C10) else Color(0xFFF6F5F1)
                    )
                ) {
                    Text(
                        text = tile.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        fontWeight = FontWeight.Bold,
                        color = tile.badgeTextColor,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }

        Text(
            text = if (isBn) tile.labelBn else tile.labelEn,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 13.5.sp
            ),
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun JourneyActionRow(
    label: String,
    completed: Boolean,
    brass: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) Color(0xFF191D26) else Color(0xFFF8F7F4),
        border = BorderStroke(
            1.dp,
            if (completed) {
                CorrectEmerald.copy(alpha = 0.32f)
            } else if (isDark) {
                Color(0x10FFFFFF)
            } else {
                LightOutlineSubtle
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (completed) CorrectEmerald else brass,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (completed) FontWeight.SemiBold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
