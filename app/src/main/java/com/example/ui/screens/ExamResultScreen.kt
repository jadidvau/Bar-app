package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.AttemptQuestionRecord
import com.example.model.ExamAttempt
import com.example.model.ResultFilter
import com.example.ui.components.CitationBadge
import com.example.ui.components.formatDuration
import com.example.ui.components.optionLetter
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.CorrectEmeraldBgDark
import com.example.ui.theme.CorrectEmeraldBgLight
import com.example.ui.theme.LegalNavy
import com.example.ui.theme.LegalNavyDark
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
    onSelectFilter: (ResultFilter) -> Unit,
    onRetakeWrong: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val filtered = attempt.records.filter { rec ->
        when (filter) {
            ResultFilter.ALL -> true
            ResultFilter.WRONG -> rec.isWrong
            ResultFilter.CORRECT -> rec.isCorrect
            ResultFilter.UNANSWERED -> !rec.isAnswered
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Bar
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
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
                        Text(strings.resultTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (strings.isBn) attempt.titleBn else attempt.titleEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                // Score Dashboard Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = LegalNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = strings.score,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                    Text(
                                        text = "${String.format(Locale.US, "%.2f", attempt.finalScore)} / ${attempt.totalQuestions}",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = BrassGold
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = (if (attempt.passed) CorrectEmerald else WrongCrimson).copy(alpha = 0.25f),
                                    border = BorderStroke(2.dp, if (attempt.passed) CorrectEmerald else WrongCrimson)
                                ) {
                                    Box(
                                        modifier = Modifier.size(68.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${String.format(Locale.US, "%.0f", attempt.percentage)}%",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ScoreStatBox(strings.correct, "${attempt.correctCount}", CorrectEmerald, Modifier.weight(1f))
                                ScoreStatBox(strings.wrong, "${attempt.wrongCount}", WrongCrimson, Modifier.weight(1f))
                                ScoreStatBox(strings.unanswered, "${attempt.unansweredCount}", Color(0xFF9EB0C4), Modifier.weight(1f))
                                ScoreStatBox(strings.timeTaken, formatDuration(attempt.timeTakenSeconds), BrassGold, Modifier.weight(1f))
                            }
                            if (attempt.negativeMarkingEnabled) {
                                val penaltyLabel = String.format(Locale.US, "-%.2f", attempt.negativePenaltyPerWrong)
                                Text(
                                    text = "${strings.deducted}: -${String.format(Locale.US, "%.2f", attempt.negativeMarksDeducted)} ($penaltyLabel)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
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
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrassGold,
                                    contentColor = LegalNavyDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("retake_wrong_button")
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${strings.retakeWrong} (${attempt.wrongCount})", maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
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
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                // Question Review Cards
                itemsIndexed(filtered, key = { idx, r -> "${r.questionId}_$idx" }) { idx, record ->
                    ReviewQuestionCard(
                        number = idx + 1,
                        record = record,
                        darkMode = darkMode,
                        strings = strings
                    )
                }
            }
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
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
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
                color = Color.White.copy(alpha = 0.78f),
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
    strings: UiStrings
) {
    val act = BcsRegistry.findUnitAnywhere(record.actId)
    val correctBg = if (darkMode) CorrectEmeraldBgDark else CorrectEmeraldBgLight
    val wrongBg = if (darkMode) WrongCrimsonBgDark else WrongCrimsonBgLight
    val optionsList = if (strings.isBn) record.optionsBn else record.optionsEn

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header with status & exact citation badge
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
                CitationBadge(text = record.reference)
            }

            Text(
                text = if (strings.isBn) record.questionBn else record.questionEn,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Options with Green/Red markers
            record.optionOrder.forEachIndexed { displayPos, origIdx ->
                val isCorrectOpt = origIdx == record.correctIndex
                val isUserWrongOpt = record.lockedDisplayIndex == displayPos && !isCorrectOpt
                val bg = when {
                    isCorrectOpt -> correctBg
                    isUserWrongOpt -> wrongBg
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                }
                val border = when {
                    isCorrectOpt -> BorderStroke(1.5.dp, CorrectEmerald)
                    isUserWrongOpt -> BorderStroke(1.5.dp, WrongCrimson)
                    else -> null
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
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

            // Dedicated "Why it's Right / Legal Explanation" Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = strings.whyRightTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isBn) record.explanationBn else record.explanationEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
