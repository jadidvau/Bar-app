package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.ExamTrack
import com.example.model.McqQuestion
import com.example.model.isBoilerplateExplanation
import com.example.model.sanitizeSourceLabel
import com.example.ui.components.AmbientTrackBackground
import com.example.ui.components.GlassCard
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LocalTrackPalette
import com.example.viewmodel.PrepUiState

/**
 * Untimed quick-reader mode (প্রশ্ন পড়ুন): browse MCQs with answers,
 * full Bangla/English explanations, and source tags — zero timer pressure.
 */
@Composable
fun StudyModeScreen(
    state: PrepUiState,
    strings: UiStrings,
    onSelectTrack: (ExamTrack) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val palette = LocalTrackPalette.current
    val isBn = strings.isBn
    val units = remember(state.activeTrack, state.activeCustomJobTrack) {
        BcsRegistry.unitsForTrack(state.activeTrack, state.activeCustomJobTrack)
    }

    var selectedActId by remember(state.activeTrack, state.studyModeActId) {
        mutableStateOf(
            state.studyModeActId?.takeIf { id -> units.any { it.id == id } } ?: "ALL"
        )
    }
    var searchQuery by remember { mutableStateOf("") }
    var showAllAnswers by remember { mutableStateOf(true) }
    var revealedIds by remember { mutableStateOf(setOf<String>()) }
    var displayLimit by remember(state.activeTrack, selectedActId, searchQuery) { mutableStateOf(40) }

    val activePool = state.activeQuestions
    val filtered = remember(activePool, selectedActId, searchQuery) {
        val q = searchQuery.trim().lowercase()
        activePool.filter { item ->
            val actOk = selectedActId == "ALL" || item.actId == selectedActId
            val searchOk = q.isBlank() ||
                item.questionBn.lowercase().contains(q) ||
                item.questionEn.lowercase().contains(q) ||
                item.topicBn.lowercase().contains(q) ||
                item.topicEn.lowercase().contains(q) ||
                item.reference.lowercase().contains(q)
            actOk && searchOk
        }
    }
    val visibleItems = remember(filtered, displayLimit) { filtered.take(displayLimit) }

    AmbientTrackBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    color = if (palette.isDark) Color(0xCC080C15) else Color(0xF0FFFFFF),
                    border = BorderStroke(0.5.dp, palette.accent.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 8.dp, top = 40.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("study_mode_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) "প্রশ্ন পড়ুন (Study Mode)" else "Study Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBn) {
                                    "${filtered.size}টি প্রশ্ন • টাইমার ছাড়া উত্তর ও ব্যাখ্যা পড়ুন"
                                } else {
                                    "${filtered.size} MCQs • Untimed reader with answers & explanations"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { showAllAnswers = !showAllAnswers },
                            modifier = Modifier.testTag("study_mode_toggle_answers")
                        ) {
                            Icon(
                                imageVector = if (showAllAnswers) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (showAllAnswers) "Hide answers" else "Show answers",
                                tint = palette.accent
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Track switcher pills
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val tracks = listOf(
                                ExamTrack.BAR_COUNCIL to (if (isBn) "বার কাউন্সিল" else "Bar Council"),
                                ExamTrack.BCS_PRELIM to (if (isBn) "বিসিএস" else "BCS Prelim"),
                                ExamTrack.BANK_JOB to (if (isBn) "ব্যাংক জব" else "Bank Job"),
                                ExamTrack.POLICE_SI to (if (isBn) "পুলিশ SI" else "Police SI"),
                                ExamTrack.CUSTOM_JOBS to (if (isBn) state.activeCustomJobTrack.shortBn else state.activeCustomJobTrack.shortEn)
                            )
                            items(tracks) { (track, label) ->
                                FilterChip(
                                    selected = state.activeTrack == track,
                                    onClick = {
                                        selectedActId = "ALL"
                                        onSelectTrack(track)
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent.copy(alpha = 0.22f),
                                        selectedLabelColor = palette.accent
                                    )
                                )
                            }
                        }
                    }

                    // Search bar
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    if (isBn) "প্রশ্ন, ধারা, বিষয় বা উৎস খুঁজুন..."
                                    else "Search question, section, topic or source..."
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accent)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("study_mode_search_input")
                        )
                    }

                    // Act / Subject filter chips
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedActId == "ALL",
                                    onClick = { selectedActId = "ALL" },
                                    label = { Text(if (isBn) "সব (${activePool.size})" else "All (${activePool.size})") }
                                )
                            }
                            items(units, key = { it.id }) { unit ->
                                val count = activePool.count { it.actId == unit.id }
                                FilterChip(
                                    selected = selectedActId == unit.id,
                                    onClick = { selectedActId = unit.id },
                                    label = {
                                        Text(
                                            text = if (isBn) "${unit.nameBn.take(18)} ($count)" else "${unit.shortCode} ($count)",
                                            maxLines = 1
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (visibleItems.isEmpty()) {
                        item {
                            GlassCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = if (isBn) "কোনো প্রশ্ন পাওয়া যায়নি।" else "No matching questions found.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(visibleItems, key = { _, q -> q.id }) { idx, q ->
                            val isRevealed = showAllAnswers || (q.id in revealedIds)
                            StudyModeQuestionCard(
                                index = idx + 1,
                                question = q,
                                isBn = isBn,
                                isRevealed = isRevealed,
                                onToggleReveal = {
                                    revealedIds = if (q.id in revealedIds) {
                                        revealedIds - q.id
                                    } else {
                                        revealedIds + q.id
                                    }
                                }
                            )
                        }

                        if (filtered.size > visibleItems.size) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.accent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { displayLimit += 40 }
                                        .testTag("study_mode_load_more")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isBn) {
                                                "আরও ৪০টি প্রশ্ন দেখুন (${visibleItems.size}/${filtered.size})"
                                            } else {
                                                "Load 40 More (${visibleItems.size}/${filtered.size})"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent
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

@Composable
private fun StudyModeQuestionCard(
    index: Int,
    question: McqQuestion,
    isBn: Boolean,
    isRevealed: Boolean,
    onToggleReveal: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val qText = if (isBn) question.questionBn.ifBlank { question.questionEn } else question.questionEn.ifBlank { question.questionBn }
    val options = if (isBn) {
        question.optionsBn.ifEmpty { question.optionsEn }
    } else {
        question.optionsEn.ifEmpty { question.optionsBn }
    }
    val rawExp = if (isBn) question.explanationBn.ifBlank { question.explanationEn } else question.explanationEn.ifBlank { question.explanationBn }
    val hasRealExp = rawExp.isNotBlank() && !isBoilerplateExplanation(rawExp)
    val sourceLabel = sanitizeSourceLabel(question.reference.ifBlank { question.examTag })
    val optionLetters = listOf("A", "B", "C", "D")

    GlassCard(
        shape = RoundedCornerShape(18.dp),
        borderColor = palette.accent.copy(alpha = 0.24f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleReveal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.accentSoft
                ) {
                    Text(
                        text = "#$index • ${if (isBn) question.topicBn.ifBlank { question.topicEn } else question.topicEn}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (sourceLabel.isNotBlank()) {
                    Text(
                        text = sourceLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = qText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.take(4).forEachIndexed { i, opt ->
                    val isCorrect = i == question.correctIndex
                    val showGreen = isRevealed && isCorrect
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (showGreen) {
                            CorrectEmerald.copy(alpha = if (palette.isDark) 0.18f else 0.12f)
                        } else if (palette.isDark) {
                            Color.White.copy(alpha = 0.04f)
                        } else {
                            Color(0xFFF3F6FA)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (showGreen) CorrectEmerald.copy(alpha = 0.65f) else Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${optionLetters.getOrElse(i) { "${i + 1}" }}.",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (showGreen) CorrectEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (showGreen) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (showGreen) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct answer",
                                    tint = CorrectEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isRevealed && hasRealExp) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.accent.copy(alpha = if (palette.isDark) 0.10f else 0.08f),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = rawExp,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!isRevealed) {
                Text(
                    text = if (isBn) "উত্তর ও ব্যাখ্যা দেখতে কার্ডে ট্যাপ করুন" else "Tap card to reveal answer & explanation",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent
                )
            }
        }
    }
}
