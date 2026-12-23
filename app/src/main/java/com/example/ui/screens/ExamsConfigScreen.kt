package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ActsRegistry
import com.example.data.UiStrings
import com.example.model.DifficultyLevel
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LegalNavyDark
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.PrepUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamsConfigScreen(
    state: PrepUiState,
    strings: UiStrings,
    onUpdateConfig: ((ExamConfig) -> ExamConfig) -> Unit,
    onStartExam: () -> Unit,
    onStartOfflineFallback: () -> Unit,
    onOpenSettingsForKey: () -> Unit,
    onClearAiError: () -> Unit,
    onDismissShortage: () -> Unit,
    onTakeRemaining: () -> Unit,
    onResetAndStart: () -> Unit
) {
    val cfg = state.examConfig
    var customCountText by remember(cfg.questionCount) { mutableStateOf(cfg.questionCount.toString()) }
    var customTimerText by remember(cfg.timerMinutes) { mutableStateOf(cfg.timerMinutes.toString()) }

    val activeUnseenPoolCount = remember(state.allQuestions, state.seenQuestionIds, cfg.selectedActIds, cfg.selectedTopics, cfg.mode) {
        state.allQuestions.count { q ->
            q.actId in cfg.selectedActIds &&
                q.id !in state.seenQuestionIds &&
                (cfg.mode != ExamMode.TOPIC_WISE || cfg.selectedTopics.isEmpty() || q.topicEn in cfg.selectedTopics)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode Selector
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (strings.isBn) "পরীক্ষার ধরন" else "Exam Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                ExamMode.TOPIC_WISE to strings.modeTopicWise,
                                ExamMode.FULL_ACT to strings.modeFullAct,
                                ExamMode.MULTI_ACT to strings.modeMultiAct
                            ).forEach { (mode, label) ->
                                val selected = cfg.mode == mode
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onUpdateConfig {
                                            when (mode) {
                                                ExamMode.MULTI_ACT -> it.copy(
                                                    mode = mode,
                                                    selectedActIds = if (it.selectedActIds.size < 2)
                                                        ActsRegistry.allActs.map { a -> a.id }.toSet()
                                                    else it.selectedActIds,
                                                    selectedTopics = emptySet()
                                                )
                                                else -> it.copy(
                                                    mode = mode,
                                                    selectedActIds = setOf(it.selectedActIds.firstOrNull() ?: "cpc_1908"),
                                                    selectedTopics = emptySet()
                                                )
                                            }
                                        }
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mode_chip_${mode.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Act Selection Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (cfg.mode == ExamMode.MULTI_ACT) strings.selectActs else strings.selectAct,
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (cfg.mode == ExamMode.MULTI_ACT) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(
                                        onClick = {
                                            onUpdateConfig {
                                                it.copy(selectedActIds = ActsRegistry.allActs.map { a -> a.id }.toSet())
                                            }
                                        },
                                        modifier = Modifier.testTag("select_all_acts_btn")
                                    ) {
                                        Text(strings.selectAll7)
                                    }
                                    TextButton(
                                        onClick = { onUpdateConfig { it.copy(selectedActIds = emptySet()) } },
                                        modifier = Modifier.testTag("clear_acts_btn")
                                    ) {
                                        Text(strings.clearAll)
                                    }
                                }
                            }
                        }
                        ActsRegistry.allActs.forEach { act ->
                            val selected = act.id in cfg.selectedActIds
                            val unseen = state.unseenCountForAct(act.id)
                            val total = state.totalCountForAct(act.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateConfig {
                                            if (cfg.mode == ExamMode.MULTI_ACT) {
                                                val next = if (selected) it.selectedActIds - act.id else it.selectedActIds + act.id
                                                it.copy(selectedActIds = next)
                                            } else {
                                                it.copy(selectedActIds = setOf(act.id), selectedTopics = emptySet())
                                            }
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                                    .testTag("select_act_${act.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (selected) BrassGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (strings.isBn) act.nameBn else act.nameEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.unseenFormat(unseen, total),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Topics Selection (Topic-wise mode)
            if (cfg.mode == ExamMode.TOPIC_WISE && cfg.selectedActIds.isNotEmpty()) {
                val actId = cfg.selectedActIds.first()
                val topics = state.topicsForAct(actId)
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = strings.selectTopics,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = cfg.selectedTopics.isEmpty(),
                                    onClick = { onUpdateConfig { it.copy(selectedTopics = emptySet()) } },
                                    label = { Text(strings.allTopicsInAct) },
                                    modifier = Modifier.testTag("topic_chip_all")
                                )
                                topics.forEach { (topicEn, topicBn) ->
                                    val selected = topicEn in cfg.selectedTopics
                                    val unseen = state.unseenCountForTopic(actId, topicEn)
                                    val total = state.totalCountForTopic(actId, topicEn)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateConfig {
                                                val next = if (selected) it.selectedTopics - topicEn
                                                else it.selectedTopics + topicEn
                                                it.copy(selectedTopics = next)
                                            }
                                        },
                                        label = {
                                            Text("${if (strings.isBn) topicBn else topicEn} ($unseen/$total)")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Unlimited AI Exam Mode Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (cfg.useUnlimitedAi) 1.5.dp else 1.dp,
                        color = if (cfg.useUnlimitedAi) BrassGold else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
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
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (strings.isBn) "নতুন সীমাহীন প্রশ্ন তৈরি (AI)"
                                        else "Generate Fresh Unlimited Questions",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (strings.isBn) "Gemini API দিয়ে পুনরাবৃত্তিমুক্ত নতুন Bare Act MCQ"
                                        else "On-demand non-repeating Bare Act MCQs via Gemini API",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = cfg.useUnlimitedAi,
                                onCheckedChange = { checked ->
                                    onUpdateConfig {
                                        it.copy(
                                            useUnlimitedAi = checked,
                                            useAllUnseen = if (checked) false else it.useAllUnseen,
                                            questionCount = if (checked && it.questionCount > 30) 20 else it.questionCount
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("unlimited_ai_switch")
                            )
                        }

                        // API Key status row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (state.hasGeminiKey) CorrectEmerald.copy(alpha = 0.14f)
                                else WarningAmber.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = if (state.hasGeminiKey) CorrectEmerald else WarningAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (state.hasGeminiKey) {
                                            if (strings.isBn) "API Key সেট আছে" else "API Key Ready"
                                        } else {
                                            if (strings.isBn) "ঐচ্ছিক API Key সেট করুন" else "Optional API Key Not Set"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.hasGeminiKey) CorrectEmerald else WarningAmber,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (!state.hasGeminiKey) {
                                TextButton(
                                    onClick = onOpenSettingsForKey,
                                    modifier = Modifier.testTag("exam_setup_add_key_btn")
                                ) {
                                    Text(if (strings.isBn) "Key যোগ করুন" else "Set Key")
                                }
                            }
                        }

                        if (cfg.useUnlimitedAi) {
                            Text(
                                text = if (strings.isBn) "কঠিন্যতার স্তর (Difficulty)" else "Difficulty Level",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    DifficultyLevel.MIXED to (if (strings.isBn) "মিশ্র" else "Mixed"),
                                    DifficultyLevel.EASY to (if (strings.isBn) "সহজ" else "Easy"),
                                    DifficultyLevel.MEDIUM to (if (strings.isBn) "মাঝারি" else "Medium"),
                                    DifficultyLevel.HARD to (if (strings.isBn) "কঠিন" else "Hard")
                                ).forEach { (level, label) ->
                                    FilterChip(
                                        selected = cfg.aiDifficulty == level,
                                        onClick = { onUpdateConfig { it.copy(aiDifficulty = level) } },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("ai_diff_${level.name.lowercase()}")
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = cfg.aiSectionFocus,
                                onValueChange = { txt -> onUpdateConfig { it.copy(aiSectionFocus = txt) } },
                                label = {
                                    Text(
                                        if (strings.isBn) "নির্দিষ্ট ধারা / আদেশ / টপিক (ঐচ্ছিক)"
                                        else "Section / Order / Topic focus (optional)"
                                    )
                                },
                                placeholder = {
                                    Text(if (strings.isBn) "যেমন: Order VII, s.154, Art. 113" else "e.g., Order VII, s.154, Art. 113")
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_section_focus_input")
                            )
                            Text(
                                text = if (strings.isBn)
                                    "উৎপাদিত প্রতিটি প্রশ্ন স্বয়ংক্রিয়ভাবে যাচাই ও অফলাইন প্রশ্নব্যাংকে সংরক্ষিত হয় (একবারে সর্বোচ্চ ৩০টি)।"
                                else "New MCQs are deduplicated against existing questions and auto-saved into your offline bank (max 30 per batch).",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Question Count & Timer & Negative Marking
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (cfg.useUnlimitedAi) {
                                "${strings.questionCountLabel} (AI: 1–30)"
                            } else {
                                "${strings.questionCountLabel} ($activeUnseenPoolCount ${if (strings.isBn) "টি বাকি" else "unseen available"})"
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val options = if (cfg.useUnlimitedAi) listOf(5, 10, 20, 30) else listOf(10, 20, 30, 50)
                            options.forEach { count ->
                                FilterChip(
                                    selected = !cfg.useAllUnseen && cfg.questionCount == count,
                                    onClick = {
                                        customCountText = count.toString()
                                        onUpdateConfig { it.copy(questionCount = count, useAllUnseen = false) }
                                    },
                                    label = { Text("$count") },
                                    modifier = Modifier.testTag("count_chip_$count")
                                )
                            }
                            if (!cfg.useUnlimitedAi) {
                                FilterChip(
                                    selected = cfg.useAllUnseen,
                                    onClick = { onUpdateConfig { it.copy(useAllUnseen = true) } },
                                    label = { Text(strings.allUnseen) },
                                    modifier = Modifier.testTag("count_chip_all")
                                )
                            }
                        }
                        if (!cfg.useAllUnseen) {
                            OutlinedTextField(
                                value = customCountText,
                                onValueChange = { txt ->
                                    customCountText = txt.filter { it.isDigit() }.take(3)
                                    customCountText.toIntOrNull()?.takeIf { it > 0 }?.let { n ->
                                        onUpdateConfig {
                                            it.copy(questionCount = if (cfg.useUnlimitedAi) n.coerceAtMost(30) else n)
                                        }
                                    }
                                },
                                label = { Text("${strings.custom} ${strings.questionCountLabel}") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_count_input")
                            )
                        }

                        // Timer Section
                        Text(text = strings.timerLabel, style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.noTimerPractice,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = cfg.noTimer,
                                onCheckedChange = { checked -> onUpdateConfig { it.copy(noTimer = checked) } },
                                modifier = Modifier.testTag("no_timer_switch")
                            )
                        }
                        if (!cfg.noTimer) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(5, 15, 30, 60).forEach { mins ->
                                    FilterChip(
                                        selected = cfg.timerMinutes == mins,
                                        onClick = {
                                            customTimerText = mins.toString()
                                            onUpdateConfig { it.copy(timerMinutes = mins) }
                                        },
                                        label = { Text("$mins${strings.minutesShort}") },
                                        modifier = Modifier.testTag("timer_chip_$mins")
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = customTimerText,
                                onValueChange = { txt ->
                                    customTimerText = txt.filter { it.isDigit() }.take(3)
                                    customTimerText.toIntOrNull()?.takeIf { it > 0 }?.let { m ->
                                        onUpdateConfig { it.copy(timerMinutes = m) }
                                    }
                                },
                                label = { Text("${strings.custom} (${strings.minutesShort})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_timer_input")
                            )
                        }

                        // Negative Marking Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.negativeMarkingLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = strings.negativeMarkingDesc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = cfg.negativeMarking,
                                onCheckedChange = { checked ->
                                    onUpdateConfig { it.copy(negativeMarking = checked) }
                                },
                                modifier = Modifier.testTag("negative_marking_switch")
                            )
                        }
                    }
                }
            }

            // Live AI Generating Indicator
            if (state.aiGenerating) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, BrassGold)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = BrassGold
                            )
                            Text(
                                text = state.aiLoadingText.ifBlank {
                                    if (strings.isBn) "নতুন প্রশ্ন তৈরি হচ্ছে..." else "Generating fresh questions..."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Friendly AI Error / Offline Fallback Banner
            state.aiErrorMessage?.let { err ->
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = WarningAmber.copy(alpha = 0.14f)),
                        border = BorderStroke(1.dp, WarningAmber)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = WarningAmber)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (state.aiMissingKeyPrompt) {
                                    Button(
                                        onClick = onOpenSettingsForKey,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BrassGold,
                                            contentColor = LegalNavyDark
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("ai_error_set_key_btn")
                                    ) {
                                        Text(if (strings.isBn) "Key যোগ করুন" else "Add API Key", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = onStartOfflineFallback,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("ai_error_offline_fallback_btn")
                                ) {
                                    Text(if (strings.isBn) "অফলাইন পরীক্ষা" else "Use Offline Bank", maxLines = 1)
                                }
                            }
                            TextButton(
                                onClick = onClearAiError,
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(if (strings.isBn) "বন্ধ করুন" else "Dismiss")
                            }
                        }
                    }
                }
            }

            // Start Exam CTA
            item {
                Button(
                    onClick = onStartExam,
                    enabled = !state.aiGenerating,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = LegalNavyDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("begin_exam_button")
                ) {
                    Icon(
                        imageVector = if (cfg.useUnlimitedAi) Icons.Rounded.AutoAwesome else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (cfg.useUnlimitedAi) {
                            if (strings.isBn) "AI দিয়ে পরীক্ষা শুরু করুন" else "Generate & Start Exam"
                        } else strings.startExamNow,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Shortage Alert Dialog (Non-Repeating Engine Guard)
    state.shortagePrompt?.let { prompt ->
        AlertDialog(
            onDismissRequest = onDismissShortage,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = WarningAmber
                )
            },
            title = { Text(strings.shortageTitle) },
            text = {
                Text(
                    if (prompt.available == 0) {
                        if (strings.isBn) "নির্বাচিত আইন/অধ্যায়ের সব প্রশ্ন ইতিমধ্যেই সমাধান করা হয়েছে। পুনরায় শুরু করতে হিস্ট্রি রিসেট করুন অথবা AI মোড চালু করুন।"
                        else "All offline questions in the selected Act(s)/topic(s) have been attempted. Reset seen history or turn on Unlimited AI Mode for fresh questions."
                    } else {
                        if (strings.isBn) "আপনি ${prompt.requested}টি প্রশ্ন চেয়েছেন, কিন্তু মাত্র ${prompt.available}টি নতুন প্রশ্ন বাকি আছে। আপনি কি বাকি প্রশ্নগুলো নিয়েই পরীক্ষা দেবেন নাকি হিস্ট্রি রিসেট করবেন?"
                        else "You requested ${prompt.requested} unseen MCQs, but only ${prompt.available} unseen remain. Take the remaining ${prompt.available} now, or reset history for the selected Act(s)?"
                    }
                )
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (prompt.available > 0) {
                        Button(
                            onClick = onTakeRemaining,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shortage_take_remaining_btn")
                        ) {
                            Text("${strings.takeRemaining} (${prompt.available})")
                        }
                    }
                    OutlinedButton(
                        onClick = onResetAndStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shortage_reset_btn")
                    ) {
                        Text(strings.resetAndStart)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissShortage) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
