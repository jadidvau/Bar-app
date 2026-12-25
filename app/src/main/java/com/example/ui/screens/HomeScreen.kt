package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UiStrings
import com.example.model.ExamTrack
import com.example.ui.components.GlassCard
import com.example.ui.components.ShimmerBox
import com.example.ui.components.springBounce
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LocalTrackPalette
import com.example.viewmodel.PrepUiState

private val RoyalGold = Color(0xFFE5B85B)
private val TrackEmerald = Color(0xFF10B981)
private val BankCyan = Color(0xFF38BDF8)
private val SoftViolet = Color(0xFFA78BFA)
private val WarmAmber = Color(0xFFF59E0B)
private val RoseCoral = Color(0xFFFB7185)
private val TealAccent = Color(0xFF2DD4BF)

private data class GridFeatureTile(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val icon: ImageVector,
    val tint: Color,
    val badge: String? = null,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    state: PrepUiState,
    strings: UiStrings,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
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
    val context = LocalContext.current
    val hasDevPhoto = remember(context) {
        runCatching {
            context.resources.getDrawable(R.drawable.developer_photo, context.theme) != null
        }.getOrDefault(false)
    }

    val activeTotal = state.activeQuestions.size
    val activeUnseen = state.activeTotalUnseen
    val activeDone = (activeTotal - activeUnseen).coerceAtLeast(0)
    val masteryFraction = if (activeTotal > 0) (activeDone.toFloat() / activeTotal.toFloat()).coerceIn(0f, 1f) else 0f
    val masteryPct = (masteryFraction * 100).toInt()
    val animatedProgress by animateFloatAsState(
        targetValue = masteryFraction,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "homeMasteryProgress"
    )

    val row1 = listOf(
        GridFeatureTile("bank", "Question Bank", "প্রশ্নব্যাংক", Icons.Rounded.LibraryBooks, RoyalGold, null, onOpenBankTab),
        GridFeatureTile("practice", "Practice", "প্র্যাকটিস", Icons.Rounded.Quiz, BankCyan, null, onOpenExamsTab),
        GridFeatureTile("tracks", "My Tracks", "আমার প্রস্তুতি", Icons.Rounded.GridView, SoftViolet, null, onOpenTrackSwitcher),
        GridFeatureTile("law_ai", "Law AI", "আইন AI", Icons.Rounded.AutoAwesome, WarmAmber, "AI", onOpenLawAi)
    )
    val row2 = listOf(
        GridFeatureTile("study", "Study Mode", "প্রশ্ন পড়ুন", Icons.Rounded.MenuBook, TealAccent, null, onOpenStudyMode),
        GridFeatureTile("pdf", "PDF & Notes", "PDF ও নোট", Icons.Rounded.Description, RoseCoral, null, onOpenPdfNotes),
        GridFeatureTile(
            "daily_gk",
            "Daily GK",
            "দৈনিক GK",
            Icons.Rounded.Newspaper,
            TrackEmerald,
            if (state.todayGkCount > 0) "${state.todayGkCount}" else "LIVE",
            onOpenDailyGk
        ),
        GridFeatureTile("sync", "Auto-Sync", "অটো-সিঙ্ক", Icons.Rounded.CloudSync, Color(0xFF60A5FA), null, onOpenAutoSync)
    )

    val trackShortLabel = when (state.activeTrack) {
        ExamTrack.BAR_COUNCIL -> if (isBn) "বার কাউন্সিল • BCS • ব্যাংক" else "Bar Council • BCS • Bank"
        ExamTrack.BCS_PRELIM -> if (isBn) "বিসিএস প্রিলি (${state.bcsQuestions.size})" else "BCS Prelim (${state.bcsQuestions.size})"
        ExamTrack.BANK_JOB -> if (isBn) "ব্যাংক জব (${state.bankQuestions.size})" else "Bank Job (${state.bankQuestions.size})"
        ExamTrack.POLICE_SI -> if (isBn) "পুলিশ SI (${state.policeSiQuestions.size})" else "Police SI (${state.policeSiQuestions.size})"
        ExamTrack.CUSTOM_JOBS -> if (isBn) state.activeCustomJobTrack.shortBn else state.activeCustomJobTrack.shortEn
    }

    val heroTitle = when (state.activeTrack) {
        ExamTrack.BAR_COUNCIL -> if (isBn) "বার কাউন্সিল ও বিসিএস পূর্ণাঙ্গ মক" else "Full Bar Council & BCS Non-Repeating Mock"
        ExamTrack.BCS_PRELIM -> if (isBn) "পূর্ণাঙ্গ বিসিএস প্রিলি মক টেস্ট" else "Full BCS Prelim Non-Repeating Mock"
        ExamTrack.BANK_JOB -> if (isBn) "ব্যাংক জব প্রিলি মক টেস্ট" else "Bank Job Full Mock Challenge"
        ExamTrack.POLICE_SI -> if (isBn) "পুলিশ SI স্পেশাল মক টেস্ট" else "Police SI Special Mock Exam"
        ExamTrack.CUSTOM_JOBS -> if (isBn) "${state.activeCustomJobTrack.shortBn} মক টেস্ট" else "${state.activeCustomJobTrack.nameEn} Mock Exam"
    }

    val heroMeta = if (isBn) {
        "${state.allQuestions.size} আইন • ${state.bcsQuestions.size} BCS • লাইভ দৈনিক GK"
    } else {
        "${state.allQuestions.size} Law • ${state.bcsQuestions.size} BCS • Live Daily GK"
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Clean Top Profile & Streak Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Developer Photo + Bold Name + Tappable Active Track Subtitle
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        val goldBorder = RoyalGold.copy(alpha = 0.78f)
                        Surface(
                            shape = CircleShape,
                            color = palette.heroStart,
                            border = BorderStroke(2.dp, goldBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(
                                    elevation = 6.dp,
                                    shape = CircleShape,
                                    ambientColor = RoyalGold.copy(alpha = 0.45f),
                                    spotColor = RoyalGold.copy(alpha = 0.45f)
                                )
                                .clip(CircleShape)
                                .clickable(onClick = onOpenProfileTab)
                                .testTag("home_profile_avatar")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "JM",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalGold
                                )
                                if (hasDevPhoto) {
                                    Image(
                                        painter = painterResource(id = R.drawable.developer_photo),
                                        contentDescription = stringResource(R.string.content_desc_developer_photo),
                                        contentScale = ContentScale.Crop,
                                        alignment = Alignment.TopCenter,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Jadid Mollik",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                                    color = palette.accent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch track",
                                    tint = palette.accent,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    // Right: Daily Streak Pill + Language Toggle + Theme Icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = WarmAmber.copy(alpha = if (palette.isDark) 0.16f else 0.14f),
                            border = BorderStroke(1.dp, WarmAmber.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("home_streak_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Daily study streak",
                                    tint = WarmAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${state.studyStreakCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (palette.isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("home_lang_toggle")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFEAEFF6),
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = if (isBn) "EN" else "বাং",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier.testTag("home_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (state.darkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme",
                                tint = if (state.darkMode) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            // 2. Signature 4×2 Interactive Feature Icon Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row1.forEach { tile ->
                            FeatureSquircleTile(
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
                            FeatureSquircleTile(
                                tile = tile,
                                isBn = isBn,
                                isDark = palette.isDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Single Sleek Featured Hero Banner with subtle gold geometric shield/scales motif
            item {
                val ctaInteraction = remember { MutableInteractionSource() }
                val ctaPressed by ctaInteraction.collectIsPressedAsState()

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.heroStart,
                    border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = if (palette.isDark) 0.42f else 0.48f)),
                    shadowElevation = if (palette.isDark) 10.dp else 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            palette.heroStart,
                                            palette.heroMid,
                                            palette.heroEnd
                                        )
                                    )
                                )
                        )
                        // Subtle top-right radial sheen
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            palette.accent.copy(alpha = 0.24f),
                                            Color.Transparent
                                        ),
                                        center = Offset(900f, 40f),
                                        radius = 480f
                                    )
                                )
                        )
                        // Minimal gold geometric shield & scales motif on the right
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                                .align(Alignment.CenterEnd)
                        ) {
                            val cx = size.width * 0.86f
                            val cy = size.height * 0.50f
                            val r = size.height * 0.36f
                            val goldStroke = RoyalGold.copy(alpha = 0.16f)

                            // Concentric subtle rings
                            drawCircle(color = goldStroke, radius = r * 1.25f, center = Offset(cx, cy), style = Stroke(width = 2f))
                            drawCircle(color = RoyalGold.copy(alpha = 0.10f), radius = r * 1.65f, center = Offset(cx, cy), style = Stroke(width = 1.5f))

                            // Clean minimalist shield path
                            val shield = Path().apply {
                                moveTo(cx, cy - r * 0.78f)
                                lineTo(cx + r * 0.62f, cy - r * 0.46f)
                                lineTo(cx + r * 0.52f, cy + r * 0.22f)
                                lineTo(cx, cy + r * 0.78f)
                                lineTo(cx - r * 0.52f, cy + r * 0.22f)
                                lineTo(cx - r * 0.62f, cy - r * 0.46f)
                                close()
                            }
                            drawPath(shield, color = RoyalGold.copy(alpha = 0.08f))
                            drawPath(shield, color = RoyalGold.copy(alpha = 0.30f), style = Stroke(width = 3f))

                            // Simple balance cross-bar inside shield
                            drawLine(
                                color = RoyalGold.copy(alpha = 0.42f),
                                start = Offset(cx, cy - r * 0.38f),
                                end = Offset(cx, cy + r * 0.34f),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = RoyalGold.copy(alpha = 0.42f),
                                start = Offset(cx - r * 0.30f, cy - r * 0.16f),
                                end = Offset(cx + r * 0.30f, cy - r * 0.16f),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.78f)
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = RoyalGold.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = if (isBn) "নন-রিপিটিং মক ইঞ্জিন" else "NON-REPEATING MOCK",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalGold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }

                            Text(
                                text = heroTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                lineHeight = 27.sp
                            )

                            Text(
                                text = heroMeta,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Button(
                                onClick = onStartFullMock,
                                interactionSource = ctaInteraction,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalGold,
                                    contentColor = Color(0xFF120E04)
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .springBounce(ctaPressed, 0.94f)
                                    .testTag("home_start_mock_cta")
                            ) {
                                Text(
                                    text = if (isBn) "মক দিন" else "Start Mock",
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Interactive "Your Prep Journey" Progress Card
            item {
                val completedSteps = listOf(
                    state.journeyDailyGkDone,
                    state.journeyLawAiDone,
                    state.journeyFullMockDone
                ).count { it }

                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    borderColor = palette.accent.copy(alpha = 0.34f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "আপনার প্রস্তুতি যাত্রা" else "Your Prep Journey",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBn) {
                                        "$masteryPct% সম্পন্ন • চালিয়ে যান!"
                                    } else {
                                        "$masteryPct% completed • Keep going!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = palette.accentSoft,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.40f))
                            ) {
                                Text(
                                    text = "$completedSteps/3",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Smooth gradient mastery progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(if (palette.isDark) Color.White.copy(alpha = 0.09f) else Color(0xFFE2E8F0))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedProgress.coerceAtLeast(if (activeDone > 0) 0.04f else 0f))
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(RoyalGold, TrackEmerald, BankCyan)
                                        )
                                    )
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            JourneyActionRow(
                                label = if (isBn) "আজকের দৈনিক GK কুইজ দিন" else "Take Today's Daily GK Quiz",
                                completed = state.journeyDailyGkDone,
                                accent = TrackEmerald,
                                isDark = palette.isDark,
                                onClick = onOpenDailyGkQuiz,
                                testTag = "journey_daily_gk"
                            )
                            JourneyActionRow(
                                label = if (isBn) "BD Law AI-তে একটি ধারা জিজ্ঞাসা করুন" else "Ask a Section in BD Law AI",
                                completed = state.journeyLawAiDone,
                                accent = RoyalGold,
                                isDark = palette.isDark,
                                onClick = onOpenLawAi,
                                testTag = "journey_law_ai"
                            )
                            JourneyActionRow(
                                label = if (isBn) "১টি পূর্ণাঙ্গ মক পরীক্ষা সম্পন্ন করুন" else "Complete 1 Full Mock Exam",
                                completed = state.journeyFullMockDone,
                                accent = BankCyan,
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
private fun FeatureSquircleTile(
    tile: GridFeatureTile,
    isBn: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Column(
        modifier = modifier
            .springBounce(pressed, 0.92f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = tile.tint),
                onClick = tile.onClick
            )
            .padding(vertical = 4.dp)
            .testTag("home_grid_${tile.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = tile.tint.copy(alpha = if (isDark) 0.16f else 0.12f),
                border = BorderStroke(
                    1.dp,
                    tile.tint.copy(alpha = if (isDark) 0.42f else 0.34f)
                ),
                modifier = Modifier
                    .size(56.dp)
                    .shadow(
                        elevation = if (isDark) 6.dp else 3.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = tile.tint.copy(alpha = 0.25f),
                        spotColor = tile.tint.copy(alpha = 0.20f)
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ShimmerBox(
                        baseColor = Color.Transparent,
                        highlightColor = tile.tint.copy(alpha = 0.08f),
                        durationMs = 3600,
                        modifier = Modifier.fillMaxSize()
                    )
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = if (isBn) tile.labelBn else tile.labelEn,
                        tint = tile.tint,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            if (!tile.badge.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = tile.tint,
                    modifier = Modifier.padding(top = 0.dp, end = 0.dp)
                ) {
                    Text(
                        text = tile.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF06131C),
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
            fontWeight = FontWeight.SemiBold,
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
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (completed) {
            CorrectEmerald.copy(alpha = if (isDark) 0.12f else 0.09f)
        } else if (isDark) {
            Color.White.copy(alpha = 0.045f)
        } else {
            Color(0xFFF3F6FA)
        },
        border = BorderStroke(
            1.dp,
            if (completed) CorrectEmerald.copy(alpha = 0.40f) else accent.copy(alpha = 0.22f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (completed) CorrectEmerald else accent,
                modifier = Modifier.size(20.dp)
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
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
