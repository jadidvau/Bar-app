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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.ui.theme.BrassGold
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
                            text = "${strings.questionCountLabel} ($activeUnseenPoolCount ${if (strings.isBn) "টি বাকি" else "unseen available"})",
                            style = MaterialTheme.typography.titleSmall
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(10, 20, 30, 50).forEach { count ->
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
                            FilterChip(
                                selected = cfg.useAllUnseen,
                                onClick = { onUpdateConfig { it.copy(useAllUnseen = true) } },
                                label = { Text(strings.allUnseen) },
                                modifier = Modifier.testTag("count_chip_all")
                            )
                        }
                        if (!cfg.useAllUnseen) {
                            OutlinedTextField(
                                value = customCountText,
                                onValueChange = { txt ->
                                    customCountText = txt.filter { it.isDigit() }.take(3)
                                    customCountText.toIntOrNull()?.takeIf { it > 0 }?.let { n ->
                                        onUpdateConfig { it.copy(questionCount = n) }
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

            // Start Exam CTA
            item {
                Button(
                    onClick = onStartExam,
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
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.startExamNow,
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
                        if (strings.isBn) "নির্বাচিত আইন/অধ্যায়ের সব প্রশ্ন ইতিমধ্যেই সমাধান করা হয়েছে। পুনরায় শুরু করতে এই আইনের হিস্ট্রি রিসেট করুন।"
                        else "All questions in the selected Act(s)/topic(s) have already been attempted. Reset seen history for these Act(s) to take a fresh exam."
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
