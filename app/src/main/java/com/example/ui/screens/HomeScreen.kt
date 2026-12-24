package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.BankCategory
import com.example.model.DifficultyLevel
import com.example.model.ExamTrack
import com.example.model.LawAct
import com.example.ui.components.AiShimmerLoadingCard
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.GlassCard
import com.example.ui.components.ShimmerBox
import com.example.ui.components.springBounce
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LocalTrackPalette
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.PrepUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun unitIcon(unitId: String): ImageVector = when (unitId) {
    "cpc_1908" -> Icons.Rounded.AccountBalance
    "crpc_1898" -> Icons.Rounded.Gavel
    "penal_1860" -> Icons.Rounded.Shield
    "evidence_1872" -> Icons.Rounded.MenuBook
    "sra_1877" -> Icons.Rounded.Balance
    "limitation_1908" -> Icons.Rounded.Schedule
    "bcs_bangla" -> Icons.Rounded.Translate
    "bcs_english" -> Icons.Rounded.MenuBook
    "bcs_bd_affairs" -> Icons.Rounded.AccountBalance
    "bcs_intl_affairs" -> Icons.Rounded.Public
    "bcs_geography" -> Icons.Rounded.Terrain
    "bcs_science" -> Icons.Rounded.Science
    "bcs_ict" -> Icons.Rounded.Computer
    "bcs_math" -> Icons.Rounded.Calculate
    "bcs_mental" -> Icons.Rounded.Psychology
    "bcs_ethics" -> Icons.Rounded.Balance
    "bank_bangla" -> Icons.Rounded.Translate
    "bank_english" -> Icons.Rounded.MenuBook
    "bank_math" -> Icons.Rounded.Calculate
    "bank_gk" -> Icons.Rounded.AccountBalance
    "bank_ict" -> Icons.Rounded.Computer
    "bank_analytical" -> Icons.Rounded.Psychology
    "psi_bangla" -> Icons.Rounded.Translate
    "psi_english" -> Icons.Rounded.MenuBook
    "psi_gk_math" -> Icons.Rounded.Calculate
    "psi_psychology" -> Icons.Rounded.Psychology
    "psi_law" -> Icons.Rounded.Shield
    else -> Icons.Rounded.VerifiedUser
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: PrepUiState,
    strings: UiStrings,
    onSelectTrack: (ExamTrack) -> Unit,
    onOpenMoreJobs: () -> Unit,
    onStartFullMock: () -> Unit,
    onOpenExamsTab: () -> Unit,
    onOpenPdfTab: () -> Unit,
    onSyncCloud: () -> Unit,
    onSetAutoAddCount: (Int) -> Unit,
    onSetAutoAddTarget: (String) -> Unit,
    onSetAutoAddBankCategory: (String) -> Unit,
    onSetAutoAddDifficulty: (DifficultyLevel) -> Unit,
    onAutoAddQuestions: () -> Unit,
    onOpenSettingsForKey: () -> Unit,
    onClearAiError: () -> Unit,
    onOpenLawAi: () -> Unit = {},
    onOpenDailyGk: () -> Unit = {},
    onSelectAct: (String) -> Unit
) {
    val palette = LocalTrackPalette.current
    val isBcs = state.activeTrack == ExamTrack.BCS_PRELIM
    val isBank = state.activeTrack == ExamTrack.BANK_JOB
    val isPoliceSi = state.activeTrack == ExamTrack.POLICE_SI
    val isCustomJob = state.activeTrack == ExamTrack.CUSTOM_JOBS
    val activeUnits = BcsRegistry.unitsForTrack(state.activeTrack, state.activeCustomJobTrack)
    val syncDateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Horizontally Scrollable Track Switcher (Bar Council, BCS, Bank, Police SI, Custom, More Jobs +)
            item {
                ScrollableTrackSwitcher(
                    activeTrack = state.activeTrack,
                    activeCustomTrack = state.activeCustomJobTrack,
                    barSubtitle = "${state.barTotalUnseen}/${state.allQuestions.size} • -0.25",
                    bcsSubtitle = "${state.bcsTotalUnseen}/${state.bcsQuestions.size} • -0.50",
                    bankSubtitle = "${state.bankTotalUnseen}/${state.bankQuestions.size} • -0.25",
                    policeSubtitle = "${state.policeSiTotalUnseen}/${state.policeSiQuestions.size} • -0.25",
                    customSubtitle = "${state.customJobTotalUnseen}/${state.customJobQuestions.size}",
                    strings = strings,
                    onSelectTrack = onSelectTrack,
                    onOpenMoreJobs = onOpenMoreJobs
                )
            }

            // 2. Flagship Hero Mastery Card with Glass Sheen & Shimmering CTA
            item {
                val ctaInteraction = remember { MutableInteractionSource() }
                val ctaPressed by ctaInteraction.collectIsPressedAsState()
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.heroStart,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = if (palette.isDark) 0.35f else 0.45f)),
                    shadowElevation = if (palette.isDark) 8.dp else 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_legal_hero),
                            contentDescription = stringResource(id = R.string.content_desc_hero_banner),
                            contentScale = ContentScale.Crop,
                            alpha = 0.28f,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            palette.heroStart.copy(alpha = 0.94f),
                                            palette.heroMid.copy(alpha = 0.86f),
                                            palette.heroEnd.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                        )
                        // Subtle top-right glow halo
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            palette.accent.copy(alpha = 0.22f),
                                            Color.Transparent
                                        ),
                                        radius = 520f
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = palette.accent.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        text = strings.noRepeatBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.strictLockBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Text(
                                text = when (state.activeTrack) {
                                    ExamTrack.BCS_PRELIM -> {
                                        if (strings.isBn) "বিসিএস প্রিলিমিনারি\n১০ম–৫০তম প্রস্তুতি"
                                        else "BCS Preliminary\n10th–50th Mastery"
                                    }
                                    ExamTrack.BANK_JOB -> {
                                        if (strings.isBn) "বাংলাদেশ ব্যাংক ও\nসমন্বিত ব্যাংক প্রস্তুতি"
                                        else "Bangladesh Bank &\nCombined Job Prep"
                                    }
                                    ExamTrack.POLICE_SI -> {
                                        if (strings.isBn) "বাংলাদেশ পুলিশ\nএসআই (SI) প্রস্তুতি"
                                        else "Bangladesh Police SI\nRecruitment Mastery"
                                    }
                                    ExamTrack.CUSTOM_JOBS -> {
                                        if (strings.isBn) state.activeCustomJobTrack.nameBn
                                        else state.activeCustomJobTrack.nameEn
                                    }
                                    ExamTrack.BAR_COUNCIL -> {
                                        if (strings.isBn) "বাংলাদেশ বার কাউন্সিল\nMCQ প্রস্তুতি"
                                        else "Bangladesh Bar Council\nMCQ Mastery"
                                    }
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = when (state.activeTrack) {
                                    ExamTrack.BCS_PRELIM -> {
                                        if (strings.isBn)
                                            "১০টি বিষয় • ${state.bcsQuestions.size}টি প্রশ্ন • ভুল উত্তর -০.৫০"
                                        else "10 Subjects • ${state.bcsQuestions.size} MCQs • -0.50 Penalty"
                                    }
                                    ExamTrack.BANK_JOB -> {
                                        if (strings.isBn)
                                            "৬টি বিষয় • ${state.bankQuestions.size}টি প্রশ্ন • ভুল উত্তর -০.২৫"
                                        else "6 Subjects • ${state.bankQuestions.size} MCQs • -0.25 Penalty"
                                    }
                                    ExamTrack.POLICE_SI -> {
                                        if (strings.isBn)
                                            "৫টি বিষয় • ${state.policeSiQuestions.size}টি দ্বিভাষিক প্রশ্ন • -০.২৫"
                                        else "5 Subjects • ${state.policeSiQuestions.size} Bilingual MCQs • -0.25"
                                    }
                                    ExamTrack.CUSTOM_JOBS -> {
                                        val j = state.activeCustomJobTrack
                                        if (strings.isBn)
                                            "${j.subjects.size}টি বিষয় • ${state.customJobQuestions.size}টি প্রশ্ন"
                                        else "${j.subjects.size} Subjects • ${state.customJobQuestions.size} MCQs"
                                    }
                                    ExamTrack.BAR_COUNCIL -> {
                                        if (strings.isBn)
                                            "৭টি মূল আইন • ${state.allQuestions.size}টি দ্বিভাষিক প্রশ্ন • -০.২৫"
                                        else "7 Core Laws • ${state.allQuestions.size} Bilingual MCQs • -0.25"
                                    }
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                            if (isPoliceSi) {
                                Surface(
                                    color = palette.accent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = if (strings.isBn)
                                            "এসআই লিখিত/মনস্তত্ত্ব বিষয়গুলো MCQ ফরম্যাটে + মৌলিক পুলিশ আইন"
                                        else "Core SI written/psychology topics in MCQ format + Police Law basics",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.accent,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .height(50.dp)
                                    .springBounce(ctaPressed, 0.96f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(
                                        interactionSource = ctaInteraction,
                                        indication = androidx.compose.material3.ripple(color = palette.heroStart),
                                        onClick = onStartFullMock
                                    )
                                    .testTag("home_start_mock_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    ShimmerBox(
                                        baseColor = Color.Transparent,
                                        highlightColor = Color.White.copy(alpha = 0.28f),
                                        durationMs = 2200,
                                        modifier = Modifier.matchParentSize()
                                    )
                                    Row(
                                        modifier = Modifier.padding(horizontal = 20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color(0xFF0A1220),
                                            modifier = Modifier.size(21.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when (state.activeTrack) {
                                                ExamTrack.BCS_PRELIM -> if (strings.isBn) "২০০ নম্বরের বিসিএস মক" else "Start 200-Mark BCS Mock"
                                                ExamTrack.BANK_JOB -> if (strings.isBn) "১০০ নম্বরের ব্যাংক মক" else "Start 100-Mark Bank Mock"
                                                ExamTrack.POLICE_SI -> if (strings.isBn) "১০০ নম্বরের এসআই মক" else "Start 100-Mark SI Mock"
                                                ExamTrack.CUSTOM_JOBS -> if (strings.isBn) "মক পরীক্ষা শুরু করুন" else "Start ${state.activeCustomJobTrack.shortEn} Mock"
                                                ExamTrack.BAR_COUNCIL -> strings.startMockExam
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0A1220),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2b. Glowing BD Law AI Quick-Access Card
            item {
                val lawGold = if (palette.isDark) Color(0xFFE5B85B) else Color(0xFFB37D1E)
                val lawInteraction = remember { MutableInteractionSource() }
                val lawPressed by lawInteraction.collectIsPressedAsState()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (palette.isDark) Color(0xFF0E1629) else Color.White,
                    border = BorderStroke(1.2.dp, lawGold.copy(alpha = if (palette.isDark) 0.52f else 0.42f)),
                    shadowElevation = if (palette.isDark) 6.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .springBounce(lawPressed, 0.975f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(
                            interactionSource = lawInteraction,
                            indication = androidx.compose.material3.ripple(color = lawGold),
                            onClick = onOpenLawAi
                        )
                        .testTag("home_law_ai_card")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ShimmerBox(
                            baseColor = Color.Transparent,
                            highlightColor = lawGold.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                            durationMs = 2600,
                            modifier = Modifier.matchParentSize()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = lawGold.copy(alpha = if (palette.isDark) 0.20f else 0.14f),
                                border = BorderStroke(1.dp, lawGold.copy(alpha = 0.55f)),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "BD Law AI",
                                        tint = lawGold,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (strings.isBn) "BD Law AI" else "BD Law AI",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = lawGold.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = if (strings.isBn) "নতুন" else "NEW",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = lawGold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (strings.isBn) {
                                        "বাংলাদেশের আইন, ধারা ও নজির খুঁজুন • ৫টি MCQ বানান"
                                    } else {
                                        "Research Bangladesh laws, sections & case precedents"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = lawGold,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Open BD Law AI",
                                        tint = Color(0xFF0A1220),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2c. Glowing Daily GK & News Quick-Access Card (uncluttered dock)
            item {
                val gkEmerald = Color(0xFF10B981)
                val gkInteraction = remember { MutableInteractionSource() }
                val gkPressed by gkInteraction.collectIsPressedAsState()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (palette.isDark) Color(0xFF0A1B1A) else Color.White,
                    border = BorderStroke(1.2.dp, gkEmerald.copy(alpha = if (palette.isDark) 0.52f else 0.42f)),
                    shadowElevation = if (palette.isDark) 6.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .springBounce(gkPressed, 0.975f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(
                            interactionSource = gkInteraction,
                            indication = androidx.compose.material3.ripple(color = gkEmerald),
                            onClick = onOpenDailyGk
                        )
                        .testTag("home_daily_gk_card")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ShimmerBox(
                            baseColor = Color.Transparent,
                            highlightColor = gkEmerald.copy(alpha = if (palette.isDark) 0.13f else 0.09f),
                            durationMs = 3000,
                            modifier = Modifier.matchParentSize()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = gkEmerald.copy(alpha = if (palette.isDark) 0.20f else 0.14f),
                                border = BorderStroke(1.dp, gkEmerald.copy(alpha = 0.55f)),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Newspaper,
                                        contentDescription = "Daily GK & News",
                                        tint = gkEmerald,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (strings.isBn) "দৈনিক সাম্প্রতিক GK" else "Daily GK & News",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = gkEmerald.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = if (state.todayGkCount > 0) {
                                                if (strings.isBn) "${state.todayGkCount}টি আপডেট" else "${state.todayGkCount} LIVE"
                                            } else {
                                                if (strings.isBn) "লাইভ" else "LIVE"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = gkEmerald,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (strings.isBn) {
                                        "আজকের GK • লাইভ সংবাদ, আর্কাইভ ও ডেইলি কুইজ"
                                    } else {
                                        "Today's GK • Live Feed & Quiz"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = gkEmerald,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Open Daily GK",
                                        tint = Color(0xFF061612),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Animated Count-Up Stat Cards (Bento Row)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedStatBentoCard(
                        label = strings.unseenRemaining,
                        value = state.totalUnseenCount,
                        icon = Icons.Rounded.TrackChanges,
                        accent = palette.accent,
                        modifier = Modifier.weight(1f)
                    )
                    AnimatedStatBentoCard(
                        label = strings.attemptedQuestions,
                        value = state.totalAttemptedCount,
                        icon = Icons.Rounded.CheckCircle,
                        accent = CorrectEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    AnimatedStatBentoCard(
                        label = strings.avgScore,
                        value = state.averageScorePercent,
                        suffix = "%",
                        icon = Icons.Rounded.TrendingUp,
                        accent = if (palette.isDark) Color(0xFF93C5FD) else palette.heroStart,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Balanced 3-Icon Vertical Bento Quick Actions (Zero Truncation!)
            item {
                Text(
                    text = strings.quickActions,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionBentoTile(
                        label = if (strings.isBn) "কাস্টম" else "Custom",
                        icon = Icons.Rounded.Tune,
                        tint = palette.accent,
                        enabled = true,
                        onClick = onOpenExamsTab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_configure_exam_button")
                    )
                    QuickActionBentoTile(
                        label = if (strings.isBn) "PDF ইমপোর্ট" else "Import PDF",
                        icon = Icons.Rounded.Description,
                        tint = if (palette.isDark) Color(0xFFA78BFA) else Color(0xFF6D28D9),
                        enabled = true,
                        onClick = onOpenPdfTab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_import_pdf_button")
                    )
                    QuickActionBentoTile(
                        label = if (strings.isBn) "অটো-সিঙ্ক" else "Auto-Sync",
                        icon = Icons.Rounded.CloudSync,
                        tint = CorrectEmerald,
                        enabled = !state.cloudSync.isSyncing,
                        onClick = onSyncCloud,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_auto_sync_button")
                    )
                }
            }

            // 5. Auto-Sync Cloud Question Bank Card (GitHub 10th–50th BCS)
            if (!isBank && !isPoliceSi && !isCustomJob) {
                item {
                    val sync = state.cloudSync
                    GlassCard(
                        borderColor = if (sync.isSyncing) palette.accent else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = (if (sync.totalSynced > 0 && !sync.isSyncing) CorrectEmerald else palette.accent)
                                        .copy(alpha = 0.14f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (sync.isSyncing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = palette.accent
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (sync.totalSynced > 0) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                                                contentDescription = null,
                                                tint = if (sync.totalSynced > 0) CorrectEmerald else palette.accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (strings.isBn) "১০ম–৫০তম বিসিএস অটো-সিঙ্ক"
                                        else "10th–50th BCS Auto-Sync",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when {
                                            sync.isSyncing -> sync.statusText
                                            sync.totalSynced > 0 -> {
                                                val whenText = if (sync.lastSyncedAtMillis > 0L)
                                                    " • ${syncDateFmt.format(Date(sync.lastSyncedAtMillis))}"
                                                else ""
                                                if (strings.isBn) "${sync.totalSynced}টি সিঙ্ককৃত প্রশ্ন অফলাইনে প্রস্তুত$whenText"
                                                else "${sync.totalSynced} synced MCQs ready offline$whenText"
                                            }
                                            else -> if (strings.isBn)
                                                "GitHub থেকে বিগত বছরের বিসিএস প্রশ্ন স্বয়ংক্রিয়ভাবে নামান"
                                            else "One-tap offline fetch from SangbitDas/bcs-console"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (sync.isSyncing && sync.filesTotal > 0) {
                                LinearProgressIndicator(
                                    progress = { sync.filesDone.toFloat() / sync.filesTotal.coerceAtLeast(1) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = palette.accent,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }

                            sync.errorMessage?.let { err ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = WarningAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = err,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarningAmber
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onSyncCloud,
                                enabled = !sync.isSyncing,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("sync_update_bank_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudSync,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (sync.isSyncing) {
                                        if (strings.isBn) "সিঙ্ক চলছে..." else "Syncing..."
                                    } else strings.syncUpdateLabel,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 6. AI Auto-Find & Add Card with Sleek Shimmer Loading State
            item {
                GlassCard(
                    borderColor = palette.accent.copy(alpha = 0.48f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.accentSoft,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (strings.isBn) "AI অটো-ফাইন্ড ও যুক্ত করুন"
                                    else "Auto-Add Fresh Questions (AI)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!state.hasGeminiKey) {
                                TextButton(
                                    onClick = onOpenSettingsForKey,
                                    modifier = Modifier.testTag("home_ai_set_key_btn")
                                ) {
                                    Icon(
                                        Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        if (strings.isBn) "Key দিন" else "Set Key",
                                        color = palette.accent
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(10, 20, 50).forEach { n ->
                                FilterChip(
                                    selected = state.autoAddCount == n,
                                    onClick = { onSetAutoAddCount(n) },
                                    label = { Text("$n") },
                                    modifier = Modifier.testTag("auto_add_count_$n"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = Color(0xFF0A1220)
                                    )
                                )
                            }
                        }

                        if (isBank) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = state.autoAddBankCategory == "ALL",
                                        onClick = { onSetAutoAddBankCategory("ALL") },
                                        label = { Text(if (strings.isBn) "সব ব্যাংক" else "All Banks") },
                                        modifier = Modifier.testTag("home_bank_cat_all"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accentSoft,
                                            selectedLabelColor = palette.accent
                                        )
                                    )
                                }
                                items(BankCategory.entries, key = { it.id }) { cat ->
                                    FilterChip(
                                        selected = state.autoAddBankCategory == cat.id,
                                        onClick = { onSetAutoAddBankCategory(cat.id) },
                                        label = { Text(if (strings.isBn) cat.shortBn else cat.shortEn, maxLines = 1) },
                                        modifier = Modifier.testTag("home_bank_cat_${cat.id.lowercase()}"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accentSoft,
                                            selectedLabelColor = palette.accent
                                        )
                                    )
                                }
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = state.autoAddTargetId == "ALL",
                                    onClick = { onSetAutoAddTarget("ALL") },
                                    label = { Text(if (strings.isBn) "সব" else "All") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accentSoft,
                                        selectedLabelColor = palette.accent
                                    )
                                )
                            }
                            items(activeUnits, key = { "auto_${it.id}" }) { unit ->
                                FilterChip(
                                    selected = state.autoAddTargetId == unit.id,
                                    onClick = { onSetAutoAddTarget(unit.id) },
                                    label = { Text(unit.shortCode, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accentSoft,
                                        selectedLabelColor = palette.accent
                                    )
                                )
                            }
                        }

                        if (isBank) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    DifficultyLevel.MIXED to (if (strings.isBn) "মিশ্র" else "Mixed"),
                                    DifficultyLevel.EASY to (if (strings.isBn) "সহজ" else "Easy"),
                                    DifficultyLevel.MEDIUM to (if (strings.isBn) "মাঝারি" else "Medium"),
                                    DifficultyLevel.HARD to (if (strings.isBn) "কঠিন" else "Hard")
                                ).forEach { (diff, label) ->
                                    FilterChip(
                                        selected = state.autoAddDifficulty == diff,
                                        onClick = { onSetAutoAddDifficulty(diff) },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accentSoft,
                                            selectedLabelColor = palette.accent
                                        )
                                    )
                                }
                            }
                        }

                        if (state.autoAddGenerating) {
                            AiShimmerLoadingCard(statusText = state.autoAddStatusText)
                        }

                        state.autoAddError?.let { err ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarningAmber,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onClearAiError) {
                                    Text(if (strings.isBn) "বন্ধ" else "OK")
                                }
                            }
                        }

                        Button(
                            onClick = onAutoAddQuestions,
                            enabled = !state.autoAddGenerating,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = Color(0xFF0A1220)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("home_auto_add_questions_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBank) {
                                    if (strings.isBn) "${state.autoAddCount}টি নতুন ব্যাংক প্রশ্ন যুক্ত করুন"
                                    else "Auto-Find & Add ${state.autoAddCount} New Bank Questions"
                                } else {
                                    if (strings.isBn) "${state.autoAddCount}টি নতুন প্রশ্ন অটো-খুঁজে যুক্ত করুন"
                                    else "Auto-Find & Add ${state.autoAddCount} New Questions"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 7. Active Track Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (state.activeTrack) {
                            ExamTrack.BCS_PRELIM -> strings.bcsSubjectsTitle
                            ExamTrack.BANK_JOB -> strings.bankSubjectsTitle
                            ExamTrack.POLICE_SI -> if (strings.isBn) "পুলিশ এসআইয়ের ৫টি বিষয়" else "5 Police SI Syllabus Subjects"
                            ExamTrack.CUSTOM_JOBS -> if (strings.isBn) state.activeCustomJobTrack.nameBn else state.activeCustomJobTrack.nameEn
                            ExamTrack.BAR_COUNCIL -> strings.coreLawsTitle
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.accentSoft
                    ) {
                        Text(
                            text = "${state.activeQuestions.size} ${if (strings.isBn) "প্রশ্ন" else "MCQs"}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 8. Act / Subject Glass Cards with Circular Progress Rings & Staggered Entrance
            itemsIndexed(activeUnits, key = { _, it -> "${state.activeTrack.name}_${it.id}" }) { index, unit ->
                ActOverviewCard(
                    act = unit,
                    index = index,
                    unseen = state.unseenCountForUnit(unit.id, state.activeTrack),
                    total = state.totalCountForUnit(unit.id, state.activeTrack),
                    strings = strings,
                    onClick = { onSelectAct(unit.id) }
                )
            }

            item {
                DeveloperFooter(strings = strings)
            }
        }
    }
}

@Composable
private fun ScrollableTrackSwitcher(
    activeTrack: ExamTrack,
    activeCustomTrack: com.example.model.CustomJobTrack,
    barSubtitle: String,
    bcsSubtitle: String,
    bankSubtitle: String,
    policeSubtitle: String,
    customSubtitle: String,
    strings: UiStrings,
    onSelectTrack: (ExamTrack) -> Unit,
    onOpenMoreJobs: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val items = buildList {
        add(TrackPillData(ExamTrack.BAR_COUNCIL, if (strings.isBn) "বার কাউন্সিল" else "Bar Council", barSubtitle, Icons.Rounded.Gavel, "track_bar_council_pill"))
        add(TrackPillData(ExamTrack.BCS_PRELIM, if (strings.isBn) "বিসিএস" else "BCS Prelim", bcsSubtitle, Icons.Rounded.School, "track_bcs_prelim_pill"))
        add(TrackPillData(ExamTrack.BANK_JOB, strings.trackBankJob, bankSubtitle, Icons.Rounded.AccountBalance, "track_bank_job_pill"))
        add(TrackPillData(ExamTrack.POLICE_SI, if (strings.isBn) "পুলিশ এসআই" else "Police SI", policeSubtitle, Icons.Rounded.Shield, "track_police_si_pill"))
        if (activeTrack == ExamTrack.CUSTOM_JOBS) {
            add(
                TrackPillData(
                    ExamTrack.CUSTOM_JOBS,
                    if (strings.isBn) activeCustomTrack.shortBn else activeCustomTrack.shortEn,
                    customSubtitle,
                    Icons.Rounded.VerifiedUser,
                    "track_custom_active_pill"
                )
            )
        }
    }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(items, key = { it.track.name }) { item ->
            val selected = item.track == activeTrack
            val bgColor by animateColorAsState(
                targetValue = if (selected) palette.heroStart else palette.glassSurface,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "pillBg_${item.track.name}"
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) palette.accent else if (palette.isDark) Color(0x22FFFFFF) else Color(0xFFDDE3EC),
                animationSpec = tween(220),
                label = "pillBorder_${item.track.name}"
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                shadowElevation = if (selected) 6.dp else 0.dp,
                modifier = Modifier
                    .height(64.dp)
                    .widthIn(min = 108.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectTrack(item.track) }
                    .testTag(item.tag)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (selected) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (selected) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }

        // More Jobs + Hub pill
        item(key = "more_jobs_plus") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.accentSoft,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .height(64.dp)
                    .widthIn(min = 104.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenMoreJobs)
                    .testTag("track_more_jobs_plus_pill")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (strings.isBn) "আরও চাকরি +" else "More Jobs +",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (strings.isBn) "BJS • NSI • কাস্টম" else "BJS • NSI • Custom",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = palette.accent.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private data class TrackPillData(
    val track: ExamTrack,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
private fun AnimatedStatBentoCard(
    label: String,
    value: Int,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    suffix: String = ""
) {
    GlassCard(
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            AnimatedCounterText(
                targetValue = value,
                suffix = suffix,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionBentoTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        shape = RoundedCornerShape(18.dp),
        onClick = if (enabled) onClick else null,
        modifier = modifier
            .height(92.dp)
            .alpha(if (enabled) 1f else 0.55f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, tint.copy(alpha = 0.30f)),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
private fun ActOverviewCard(
    act: LawAct,
    index: Int,
    unseen: Int,
    total: Int,
    strings: UiStrings,
    onClick: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val attempted = (total - unseen).coerceAtLeast(0)
    val progress = if (total == 0) 0f else attempted.toFloat() / total.toFloat()
    val complete = total > 0 && unseen == 0

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(act.id) {
        delay((index.coerceAtMost(8) * 35L))
        appeared = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "cardAlpha_${act.id}"
    )
    val shiftY by animateFloatAsState(
        targetValue = if (appeared) 0f else 22f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "cardShift_${act.id}"
    )

    GlassCard(
        shape = RoundedCornerShape(18.dp),
        borderColor = if (complete) CorrectEmerald.copy(alpha = 0.45f) else null,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = alpha
                this.translationY = shiftY
            }
            .testTag("home_act_card_${act.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressRing(
                progress = progress,
                size = 54.dp,
                strokeWidth = 4.5.dp,
                indicatorColor = if (complete) CorrectEmerald else palette.accent
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (complete) CorrectEmerald.copy(alpha = 0.14f) else palette.accentSoft,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (complete) Icons.Rounded.CheckCircle else unitIcon(act.id),
                            contentDescription = null,
                            tint = if (complete) CorrectEmerald else palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = act.shortCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (complete) CorrectEmerald else palette.accent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• ${act.marksWeight} ${strings.marksShort}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (strings.isBn) act.nameBn else act.nameEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (complete) strings.allCaughtUp
                    else "${strings.unseenFormat(unseen, total)} • ${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (complete) CorrectEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = CircleShape,
                color = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFF1F5F9),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = strings.startActExam,
                        tint = if (complete) CorrectEmerald else palette.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
