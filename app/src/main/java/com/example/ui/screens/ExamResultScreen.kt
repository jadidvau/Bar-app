package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.AttemptQuestionRecord
import com.example.model.ExamAttempt
import com.example.model.ResultFilter
import com.example.ui.components.AmbientTrackBackground
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.CitationBadge
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.GlassCard
import com.example.ui.components.formatDuration
import com.example.ui.components.optionLetter
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.CorrectEmeraldBgDark
import com.example.ui.theme.CorrectEmeraldBgLight
import com.example.ui.theme.LocalTrackPalette
import com.example.ui.theme.WrongCrimson
import com.example.ui.theme.WrongCrimsonBgDark
import com.example.ui.theme.WrongCrimsonBgLight
import java.util.Locale

@Composable
fun ExamResultScreen(
    attempt: ExamAttempt,
    filter: ResultFilter,
    darkMode: Boolean,
    strings: UiStrings,
    explainingIds: Set<String> = emptySet(),
    explainAllInProgress: Boolean = false,
    explainProgressDone: Int = 0,
    explainProgressTotal: Int = 0,
    onGenerateExplanation: (AttemptQuestionRecord) -> Unit = {},
    onExplainAllMissing: () -> Unit = {},
    onSelectFilter: (ResultFilter) -> Unit,
    onRetakeWrong: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val missingCount = remember(attempt.records) { attempt.records.count { it.isMissingExplanation } }

    val palette = LocalTrackPalette.current
    val filtered = attempt.records.filter { rec ->
        when (filter) {
            ResultFilter.ALL -> true
            ResultFilter.WRONG -> rec.isWrong
            ResultFilter.CORRECT -> rec.isCorrect
            ResultFilter.UNANSWERED -> !rec.isAnswered
        }
    }

    AmbientTrackBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Glass Header Bar
                Surface(color = palette.dockSurface.copy(alpha = if (palette.isDark) 0.86f else 0.92f)) {
                    Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("result_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backToHome)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    strings.resultTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (strings.isBn) attempt.titleBn else attempt.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (attempt.passed) CorrectEmerald else WrongCrimson
                            ) {
                                Text(
                                    text = if (attempt.passed) strings.passed else strings.failed,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        HorizontalDivider(
                            color = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Flagship Score Gauge Dashboard Card
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = palette.heroStart,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                                shadowElevation = 10.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(palette.heroStart, palette.heroMid, palette.heroEnd)
                                            )
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = strings.score,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White.copy(alpha = 0.78f)
                                                )
                                                Text(
                                                    text = "${String.format(Locale.US, "%.2f", attempt.finalScore)} / ${attempt.totalQuestions}",
                                                    style = MaterialTheme.typography.displaySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.accent
                                                )
                                                if (attempt.percentage >= 70.0) {
                                                    Text(
                                                        text = if (strings.isBn) "অসাধারণ পারফরম্যান্স!" else "Outstanding performance!",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = CorrectEmerald
                                                    )
                                                }
                                            }
                                            // Animated Circular Score Gauge Ring
                                            CircularProgressRing(
                                                progress = (attempt.percentage.toFloat() / 100f).coerceIn(0f, 1f),
                                                size = 92.dp,
                                                strokeWidth = 8.dp,
                                                trackColor = Color.White.copy(alpha = 0.14f),
                                                indicatorColor = if (attempt.passed) CorrectEmerald else WrongCrimson
                                            ) {
                                                AnimatedCounterText(
                                                    targetValue = attempt.percentage.toInt().coerceIn(0, 100),
                                                    suffix = "%",
                                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ScoreStatBox(strings.correct, "${attempt.correctCount}", CorrectEmerald, Modifier.weight(1f))
                                            ScoreStatBox(strings.wrong, "${attempt.wrongCount}", WrongCrimson, Modifier.weight(1f))
                                            ScoreStatBox(strings.unanswered, "${attempt.unansweredCount}", Color(0xFFB0C0D4), Modifier.weight(1f))
                                            ScoreStatBox(strings.timeTaken, formatDuration(attempt.timeTakenSeconds), palette.accent, Modifier.weight(1f))
                                        }
                                        if (attempt.negativeMarkingEnabled) {
                                            val penaltyLabel = String.format(Locale.US, "-%.2f", attempt.negativePenaltyPerWrong)
                                            Text(
                                                text = "${strings.deducted}: -${String.format(Locale.US, "%.2f", attempt.negativeMarksDeducted)} ($penaltyLabel)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.80f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Action Buttons
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (attempt.wrongCount > 0) {
                                    Button(
                                        onClick = onRetakeWrong,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = Color(0xFF0A1220)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("retake_wrong_button")
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("${strings.retakeWrong} (${attempt.wrongCount})", maxLines = 1, fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .then(if (attempt.wrongCount == 0) Modifier.fillMaxWidth() else Modifier)
                                        .testTag("result_home_button")
                                ) {
                                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.backToHome)
                                }
                            }
                        }

                        if (missingCount > 0 || explainAllInProgress) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = palette.accentSoft,
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (explainAllInProgress) {
                                            val total = explainProgressTotal.coerceAtLeast(missingCount.coerceAtLeast(1))
                                            val done = explainProgressDone.coerceIn(0, total)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    CircularProgressIndicator(
                                                        strokeWidth = 2.dp,
                                                        color = palette.accent,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (strings.isBn) "ব্যাখ্যা তৈরি হচ্ছে $done / $total..."
                                                        else "Explaining $done / $total...",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.accent
                                                    )
                                                }
                                                Text(
                                                    text = "${((done.toFloat() / total.toFloat()) * 100f).toInt()}%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.accent
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { done.toFloat() / total.toFloat() },
                                                color = palette.accent,
                                                trackColor = palette.accent.copy(alpha = 0.18f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                        } else {
                                            Button(
                                                onClick = onExplainAllMissing,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = palette.accent,
                                                    contentColor = Color(0xFF0A1220)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("explain_all_missing_button")
                                            ) {
                                                Icon(
                                                    Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    if (strings.isBn) "সব প্রশ্নের ব্যাখ্যা তৈরি করুন ($missingCount)"
                                                    else "Generate Explanations for All Questions ($missingCount)",
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Filter Chips
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val tabs = listOf(
                                    ResultFilter.ALL to "${strings.filterAll} (${attempt.totalQuestions})",
                                    ResultFilter.WRONG to "${strings.filterWrong} (${attempt.wrongCount})",
                                    ResultFilter.CORRECT to "${strings.filterCorrect} (${attempt.correctCount})",
                                    ResultFilter.UNANSWERED to "${strings.filterUnanswered} (${attempt.unansweredCount})"
                                )
                                items(tabs.size) { i ->
                                    val (tab, label) = tabs[i]
                                    FilterChip(
                                        selected = filter == tab,
                                        onClick = { onSelectFilter(tab) },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("result_filter_${tab.name.lowercase()}"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accent,
                                            selectedLabelColor = Color(0xFF0A1220)
                                        )
                                    )
                                }
                            }
                        }

                        // Question Review Cards with Always-Available Explanations & Source Tags
                        itemsIndexed(filtered, key = { idx, r -> "${r.questionId}_$idx" }) { idx, record ->
                            ReviewQuestionCard(
                                number = idx + 1,
                                record = record,
                                darkMode = darkMode,
                                strings = strings,
                                isGeneratingExplanation = record.questionId in explainingIds,
                                onGenerateExplanation = { onGenerateExplanation(record) }
                            )
                        }
                    }
                }
            }

            // Celebratory Confetti Burst Overlay for >= 70% Scores
            ConfettiBurstOverlay(trigger = attempt.percentage >= 70.0)
        }
    }
}

@Composable
private fun ScoreStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ReviewQuestionCard(
    number: Int,
    record: AttemptQuestionRecord,
    darkMode: Boolean,
    strings: UiStrings,
    isGeneratingExplanation: Boolean,
    onGenerateExplanation: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val act = BcsRegistry.findUnitAnywhere(record.actId)
    val correctBg = if (darkMode) CorrectEmeraldBgDark else CorrectEmeraldBgLight
    val wrongBg = if (darkMode) WrongCrimsonBgDark else WrongCrimsonBgLight
    val useBn = record.isQuestionBangla(strings.isBn)
    val optionsList = if (useBn) record.optionsBn.ifEmpty { record.optionsEn } else record.optionsEn.ifEmpty { record.optionsBn }
    // Always expanded for EVERY answer (Correct, Wrong, and Unanswered)
    var expanded by remember(record.questionId) { mutableStateOf(true) }
    val chevronRot by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "explainChevron_$number"
    )

    GlassCard(
        shape = RoundedCornerShape(20.dp),
        borderColor = when {
            record.isCorrect -> CorrectEmerald.copy(alpha = 0.35f)
            record.isWrong -> WrongCrimson.copy(alpha = 0.38f)
            else -> null
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header with status & citation badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when {
                            record.isCorrect -> Icons.Rounded.CheckCircle
                            record.isWrong -> Icons.Rounded.Cancel
                            else -> Icons.Rounded.MenuBook
                        },
                        contentDescription = null,
                        tint = when {
                            record.isCorrect -> CorrectEmerald
                            record.isWrong -> WrongCrimson
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "#$number • ${act?.shortCode ?: "LAW"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                CitationBadge(
                    text = record.cleanSource(
                        preferBn = useBn,
                        unitShortEn = act?.shortCode ?: "",
                        unitShortBn = act?.shortCode ?: ""
                    )
                )
            }

            Text(
                text = if (strings.isBn) record.questionBn else record.questionEn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Options with Green/Red markers
            record.optionOrder.forEachIndexed { displayPos, origIdx ->
                val isCorrectOpt = origIdx == record.correctIndex
                val isUserWrongOpt = record.lockedDisplayIndex == displayPos && !isCorrectOpt
                val bg = when {
                    isCorrectOpt -> correctBg
                    isUserWrongOpt -> wrongBg
                    else -> if (palette.isDark) Color.White.copy(alpha = 0.04f) else Color(0xFFF1F5F9)
                }
                val border = when {
                    isCorrectOpt -> BorderStroke(1.5.dp, CorrectEmerald)
                    isUserWrongOpt -> BorderStroke(1.5.dp, WrongCrimson)
                    else -> null
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    border = border,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${optionLetter(displayPos, strings.isBn)}.",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isCorrectOpt -> CorrectEmerald
                                isUserWrongOpt -> WrongCrimson
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = optionsList.getOrElse(origIdx) { "" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCorrectOpt) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = strings.correctChoice, tint = CorrectEmerald, modifier = Modifier.size(16.dp))
                        } else if (isUserWrongOpt) {
                            Icon(Icons.Rounded.Cancel, contentDescription = strings.yourChoice, tint = WrongCrimson, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            if (!record.isAnswered) {
                Text(
                    text = strings.notAnsweredLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Always-Visible Explanation Card with Source Badge & Auto-Explain Fallback
            val explainAccent = when {
                record.isCorrect -> CorrectEmerald
                record.isWrong -> WrongCrimson
                else -> palette.accent
            }
            val explainBg = when {
                record.isCorrect -> CorrectEmerald.copy(alpha = if (palette.isDark) 0.12f else 0.08f)
                record.isWrong -> WrongCrimson.copy(alpha = if (palette.isDark) 0.12f else 0.07f)
                else -> palette.accentSoft
            }
            val explainHeaderText = when {
                record.isCorrect -> if (useBn) "সঠিক উত্তরের ব্যাখ্যা" else "Why this answer is right"
                record.isWrong -> if (useBn) "কেন ভুল ও সঠিক উত্তরের ব্যাখ্যা" else "Why wrong & why right answer"
                else -> if (useBn) "সঠিক উত্তর ও ব্যাখ্যা" else "Correct answer & explanation"
            }
            val sourceText = record.cleanSource(
                preferBn = useBn,
                unitShortEn = act?.shortCode ?: record.topicEn,
                unitShortBn = act?.shortCode ?: record.topicBn
            )
            val explanationBody = record.displayExplanation(strings.isBn)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = explainBg,
                border = BorderStroke(1.dp, explainAccent.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { expanded = !expanded }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = explainAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = explainHeaderText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = explainAccent,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Collapse explanation" else "Expand explanation",
                            tint = explainAccent,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer { rotationZ = chevronRot }
                        )
                    }
                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Compact Source / Reference Badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, explainAccent.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = if (useBn) "সূত্র: $sourceText" else "Source: $sourceText",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = explainAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            // Contrast line when user answered wrong
                            if (record.isWrong) {
                                val userDisp = record.lockedDisplayIndex
                                val userLetter = if (userDisp != null) optionLetter(userDisp, useBn) else "?"
                                val rightLetter = optionLetter(record.correctDisplayIndex, useBn)
                                Text(
                                    text = if (useBn) {
                                        "আপনার উত্তর: $userLetter (ভুল) • সঠিক উত্তর: $rightLetter"
                                    } else {
                                        "Your choice: $userLetter (Wrong) • Correct choice: $rightLetter"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WrongCrimson
                                )
                            }

                            if (!record.isMissingExplanation) {
                                Text(
                                    text = explanationBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            } else {
                                Text(
                                    text = if (useBn) {
                                        "এই প্রশ্নের বিস্তারিত ব্যাখ্যা এখনো যুক্ত হয়নি। নিচের বাটনে ট্যাপ করে AI থেকে ব্যাখ্যা ও সূত্র তৈরি করুন।"
                                    } else {
                                        "No detailed explanation saved yet. Tap below to generate a conceptual explanation & source with AI."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onGenerateExplanation,
                                    enabled = !isGeneratingExplanation,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = Color(0xFF0A1220)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("generate_explain_${record.questionId}")
                                ) {
                                    if (isGeneratingExplanation) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = Color(0xFF0A1220),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            if (useBn) "ব্যাখ্যা তৈরি হচ্ছে..." else "Explaining...",
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            if (useBn) "AI দিয়ে ব্যাখ্যা করুন" else "Explain with AI",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
