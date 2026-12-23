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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.BankCategory
import com.example.model.DifficultyLevel
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.model.ExamTrack
import com.example.ui.components.AiShimmerLoadingCard
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LegalNavyDark
import com.example.ui.theme.LocalTrackPalette
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.PrepUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamsConfigScreen(
    state: PrepUiState,
    strings: UiStrings,
    onSelectTrack: (ExamTrack) -> Unit,
    onOpenMoreJobs: () -> Unit,
    onUpdateConfig: ((ExamConfig) -> ExamConfig) -> Unit,
    onStartExam: () -> Unit,
    onStartBcsOfficialMock: () -> Unit,
    onStartBankOfficialMock: () -> Unit,
    onStartPoliceSiOfficialMock: () -> Unit,
    onStartOfflineFallback: () -> Unit,
    onAutoAddQuestions: () -> Unit,
    onSetAutoAddCount: (Int) -> Unit,
    onSetAutoAddBankCategory: (String) -> Unit,
    onSetAutoAddDifficulty: (DifficultyLevel) -> Unit,
    onOpenSettingsForKey: () -> Unit,
    onClearAiError: () -> Unit,
    onDismissShortage: () -> Unit,
    onTakeRemaining: () -> Unit,
    onResetAndStart: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val track = state.activeTrack
    val isBcs = track == ExamTrack.BCS_PRELIM
    val isBank = track == ExamTrack.BANK_JOB
    val isPoliceSi = track == ExamTrack.POLICE_SI
    val isCustomJob = track == ExamTrack.CUSTOM_JOBS
    val units = BcsRegistry.unitsForTrack(track, state.activeCustomJobTrack)
    val cfg = state.examConfig
    val penaltyText = String.format(Locale.US, "-%.2f", cfg.negativePenalty)

    var customCountText by remember(cfg.questionCount) { mutableStateOf(cfg.questionCount.toString()) }
    var customTimerText by remember(cfg.timerMinutes) { mutableStateOf(cfg.timerMinutes.toString()) }

    val activeQuestionsPool = state.questionsForTrack(track)
    val activeSeenPool = state.seenIdsForTrack(track)
    val bcsBatches = remember(state.bcsQuestions) { state.availableBcsBatches() }

    val activeUnseenPoolCount = remember(
        activeQuestionsPool, activeSeenPool, cfg.selectedActIds, cfg.selectedTopics,
        cfg.selectedBcsBatches, cfg.selectedBankCategories, cfg.mode, isBcs, isBank
    ) {
        activeQuestionsPool.count { q ->
            q.actId in cfg.selectedActIds &&
                q.id !in activeSeenPool &&
                (cfg.mode != ExamMode.TOPIC_WISE || cfg.selectedTopics.isEmpty() || q.topicEn in cfg.selectedTopics) &&
                (!isBcs || cfg.selectedBcsBatches.isEmpty() || q.bcsBatch in cfg.selectedBcsBatches) &&
                (!isBank || cfg.selectedBankCategories.isEmpty() || q.bankCategory in cfg.selectedBankCategories)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Track Selector + Official BCS 200M/120m Preset
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = track == ExamTrack.BAR_COUNCIL,
                                    onClick = { onSelectTrack(ExamTrack.BAR_COUNCIL) },
                                    label = { Text(if (strings.isBn) "বার" else "Bar Council", maxLines = 1) },
                                    modifier = Modifier.testTag("exams_track_bar_chip"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = androidx.compose.ui.graphics.Color(0xFF0A1220)
                                    )
                                )
                            }
                            item {
                                FilterChip(
                                    selected = isBcs,
                                    onClick = { onSelectTrack(ExamTrack.BCS_PRELIM) },
                                    label = { Text(if (strings.isBn) "বিসিএস" else "BCS Prelim", maxLines = 1) },
                                    modifier = Modifier.testTag("exams_track_bcs_chip"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = androidx.compose.ui.graphics.Color(0xFF0A1220)
                                    )
                                )
                            }
                            item {
                                FilterChip(
                                    selected = isBank,
                                    onClick = { onSelectTrack(ExamTrack.BANK_JOB) },
                                    label = { Text(strings.trackBankJob, maxLines = 1) },
                                    modifier = Modifier.testTag("exams_track_bank_chip"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = androidx.compose.ui.graphics.Color(0xFF0A1220)
                                    )
                                )
                            }
                            item {
                                FilterChip(
                                    selected = isPoliceSi,
                                    onClick = { onSelectTrack(ExamTrack.POLICE_SI) },
                                    label = { Text(if (strings.isBn) "পুলিশ এসআই" else "Police SI", maxLines = 1) },
                                    modifier = Modifier.testTag("exams_track_police_si_chip"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = androidx.compose.ui.graphics.Color(0xFF0A1220)
                                    )
                                )
                            }
                            if (isCustomJob) {
                                item {
                                    FilterChip(
                                        selected = true,
                                        onClick = {},
                                        label = {
                                            Text(
                                                if (strings.isBn) state.activeCustomJobTrack.shortBn else state.activeCustomJobTrack.shortEn,
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("exams_track_custom_chip"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accent,
                                            selectedLabelColor = androidx.compose.ui.graphics.Color(0xFF0A1220)
                                        )
                                    )
                                }
                            }
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = onOpenMoreJobs,
                                    label = { Text(if (strings.isBn) "আরও চাকরি +" else "More Jobs +", maxLines = 1) },
                                    modifier = Modifier.testTag("exams_track_more_jobs_chip")
                                )
                            }
                        }
                        if (isBcs) {
                            OutlinedButton(
                                onClick = onStartBcsOfficialMock,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BrassGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("bcs_official_200m_preset_btn")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (strings.isBn) "অফিশিয়াল ২০০ নম্বর / ১২০ মি. মক (-০.৫০)"
                                    else "Official 200-Mark / 120-Min Mock (-0.50)",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isBank) {
                            OutlinedButton(
                                onClick = onStartBankOfficialMock,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BrassGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("bank_official_100m_preset_btn")
                            ) {
                                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (strings.isBn) "পূর্ণাঙ্গ ১০০ নম্বর / ৬০ মি. ব্যাংক মক (-০.২৫)"
                                    else "Official 100-Mark / 60-Min Bank Mock (-0.25)",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isPoliceSi) {
                            OutlinedButton(
                                onClick = onStartPoliceSiOfficialMock,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("police_si_official_100m_preset_btn")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (strings.isBn) "পূর্ণাঙ্গ ১০০ নম্বর / ৬০ মি. এসআই মক (-০.২৫)"
                                    else "Official 100-Mark / 60-Min SI Mock (-0.25)",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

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
                                ExamMode.FULL_ACT to (if (isBcs || isBank) (if (strings.isBn) "একক বিষয়" else "Subject") else strings.modeFullAct),
                                ExamMode.MULTI_ACT to (if (isBcs || isBank) (if (strings.isBn) "পূর্ণাঙ্গ মক" else "Full Mock") else strings.modeMultiAct)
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
                                                        units.map { u -> u.id }.toSet()
                                                    else it.selectedActIds,
                                                    selectedTopics = emptySet()
                                                )
                                                else -> it.copy(
                                                    mode = mode,
                                                    selectedActIds = setOf(
                                                        it.selectedActIds.firstOrNull { id -> units.any { u -> u.id == id } }
                                                            ?: units.first().id
                                                    ),
                                                    selectedTopics = emptySet()
                                                )
                                            }
                                        }
                                    },
                                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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

            // BCS Batch Filter (10th–50th BCS)
            if (isBcs && bcsBatches.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (strings.isBn) "বিসিএস ব্যাচ ফিল্টার (১০ম–৫০তম)" else "BCS Batch Filter (10th–50th)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = cfg.selectedBcsBatches.isEmpty(),
                                        onClick = { onUpdateConfig { it.copy(selectedBcsBatches = emptySet()) } },
                                        label = { Text(if (strings.isBn) "সব ব্যাচ" else "All Batches") },
                                        modifier = Modifier.testTag("bcs_batch_all")
                                    )
                                }
                                items(bcsBatches, key = { it }) { batch ->
                                    val selected = batch in cfg.selectedBcsBatches
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateConfig {
                                                val next = if (selected) it.selectedBcsBatches - batch
                                                else it.selectedBcsBatches + batch
                                                it.copy(selectedBcsBatches = next)
                                            }
                                        },
                                        label = { Text(batch) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bank Category Filter (BB / Combined / State-Owned / Private)
            if (isBank) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (strings.isBn) "ব্যাংক ক্যাটাগরি ফিল্টার" else "Bank Category Filter",
                                style = MaterialTheme.typography.titleSmall
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = cfg.selectedBankCategories.isEmpty(),
                                    onClick = { onUpdateConfig { it.copy(selectedBankCategories = emptySet()) } },
                                    label = { Text(if (strings.isBn) "সব ব্যাংক (${state.bankTotalUnseen})" else "All (${state.bankTotalUnseen})") },
                                    modifier = Modifier.testTag("bank_cat_filter_all")
                                )
                                BankCategory.entries.forEach { cat ->
                                    val selected = cat.id in cfg.selectedBankCategories
                                    val catUnseen = state.bankCategoryUnseenCount(cat.id)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateConfig {
                                                val next = if (selected) it.selectedBankCategories - cat.id
                                                else it.selectedBankCategories + cat.id
                                                it.copy(selectedBankCategories = next)
                                            }
                                        },
                                        label = { Text("${if (strings.isBn) cat.shortBn else cat.shortEn} ($catUnseen)") },
                                        modifier = Modifier.testTag("bank_cat_filter_${cat.id.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Act / Subject Selection Card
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
                                text = when {
                                    isBcs -> if (cfg.mode == ExamMode.MULTI_ACT) (if (strings.isBn) "বিষয় নির্বাচন করুন" else "Select Subjects")
                                        else (if (strings.isBn) "একটি বিষয় নির্বাচন করুন" else "Select a Subject")
                                    isBank -> if (cfg.mode == ExamMode.MULTI_ACT) (if (strings.isBn) "ব্যাংক বিষয় নির্বাচন করুন" else "Select Bank Subjects")
                                        else (if (strings.isBn) "একটি ব্যাংক বিষয় নির্বাচন করুন" else "Select a Subject")
                                    else -> if (cfg.mode == ExamMode.MULTI_ACT) strings.selectActs else strings.selectAct
                                },
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (cfg.mode == ExamMode.MULTI_ACT) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(
                                        onClick = {
                                            onUpdateConfig {
                                                it.copy(selectedActIds = units.map { u -> u.id }.toSet())
                                            }
                                        },
                                        modifier = Modifier.testTag("select_all_acts_btn")
                                    ) {
                                        Text(
                                            when {
                                                isBcs -> if (strings.isBn) "সব ১০টি" else "All 10"
                                                isBank -> if (strings.isBn) "সব ৬টি" else "All 6"
                                                else -> strings.selectAll7
                                            }
                                        )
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
                        units.forEach { unit ->
                            val selected = unit.id in cfg.selectedActIds
                            val unseen = state.unseenCountForUnit(unit.id, track)
                            val total = state.totalCountForUnit(unit.id, track)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateConfig {
                                            if (cfg.mode == ExamMode.MULTI_ACT) {
                                                val next = if (selected) it.selectedActIds - unit.id else it.selectedActIds + unit.id
                                                it.copy(selectedActIds = next)
                                            } else {
                                                it.copy(selectedActIds = setOf(unit.id), selectedTopics = emptySet())
                                            }
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                                    .testTag("select_act_${unit.id}"),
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
                                        text = if (strings.isBn) unit.nameBn else unit.nameEn,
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
                val unitId = cfg.selectedActIds.first()
                val topics = state.topicsForUnit(unitId, track)
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = strings.selectTopics, style = MaterialTheme.typography.titleSmall)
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
                                    val unseen = state.unseenCountForTopic(unitId, topicEn, track)
                                    val total = state.totalCountForTopic(unitId, topicEn, track)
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

            // Unlimited AI Exam Mode + Quick Auto-Add Card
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
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (strings.isBn) "নতুন সীমাহীন প্রশ্ন তৈরি (AI)"
                                        else "Generate Fresh Unlimited Questions",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (strings.isBn) "Gemini API দিয়ে পুনরাবৃত্তিমুক্ত নতুন প্রশ্ন"
                                        else "On-demand non-repeating MCQs via Gemini API",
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

                        // Quick Auto-Find & Add Button right inside Exams tab
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(10, 20, 50).forEach { n ->
                                FilterChip(
                                    selected = state.autoAddCount == n,
                                    onClick = { onSetAutoAddCount(n) },
                                    label = { Text("$n") }
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (!state.hasGeminiKey) {
                                TextButton(onClick = onOpenSettingsForKey) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (strings.isBn) "Key দিন" else "Set Key")
                                }
                            }
                        }
                        if (isBank) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = state.autoAddBankCategory == "ALL",
                                        onClick = { onSetAutoAddBankCategory("ALL") },
                                        label = { Text(if (strings.isBn) "সব ব্যাংক" else "All Banks") }
                                    )
                                }
                                items(BankCategory.entries, key = { "ex_ai_${it.id}" }) { cat ->
                                    FilterChip(
                                        selected = state.autoAddBankCategory == cat.id,
                                        onClick = { onSetAutoAddBankCategory(cat.id) },
                                        label = { Text(if (strings.isBn) cat.shortBn else cat.shortEn) }
                                    )
                                }
                            }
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
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onAutoAddQuestions,
                            enabled = !state.autoAddGenerating,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BrassGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("exams_auto_add_btn")
                        ) {
                            if (state.autoAddGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = BrassGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(state.autoAddStatusText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBank) {
                                        if (strings.isBn) "অটো-ফাইন্ড ও ${state.autoAddCount}টি নতুন ব্যাংক প্রশ্ন যুক্ত"
                                        else "Auto-Find & Add ${state.autoAddCount} New Bank Questions"
                                    } else {
                                        if (strings.isBn) "অটো-ফাইন্ড ও ${state.autoAddCount}টি নতুন প্রশ্ন যুক্ত"
                                        else "Auto-Find & Add ${state.autoAddCount} New Questions"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (cfg.useUnlimitedAi) {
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
                                        if (isBcs || isBank) {
                                            if (strings.isBn) "নির্দিষ্ট টপিক (ঐচ্ছিক)" else "Topic focus (optional)"
                                        } else {
                                            if (strings.isBn) "নির্দিষ্ট ধারা / আদেশ / টপিক (ঐচ্ছিক)"
                                            else "Section / Order / Topic focus (optional)"
                                        }
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_section_focus_input")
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
                            val options = when {
                                cfg.useUnlimitedAi -> listOf(5, 10, 20, 30)
                                isBcs -> listOf(20, 50, 100, 200)
                                isBank -> listOf(20, 50, 75, 100)
                                else -> listOf(10, 20, 30, 50)
                            }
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
                                val presets = when {
                                    isBcs -> listOf(15, 30, 60, 120)
                                    isBank -> listOf(15, 30, 45, 60)
                                    else -> listOf(5, 15, 30, 60)
                                }
                                presets.forEach { mins ->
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

                        // Dynamic Negative Marking Toggle (-0.25 Bar Council / -0.50 BCS)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (strings.isBn) "নেগেটিভ মার্কিং ($penaltyText)"
                                    else "Negative Marking ($penaltyText)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (strings.isBn)
                                        "প্রতিটি ভুল উত্তরের জন্য ${String.format(Locale.US, "%.2f", track.defaultNegativePenalty)} নম্বর কাটা যাবে"
                                    else "Deduct ${String.format(Locale.US, "%.2f", track.defaultNegativePenalty)} marks for every incorrect answer",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = cfg.negativeMarking,
                                onCheckedChange = { checked ->
                                    onUpdateConfig {
                                        it.copy(
                                            negativeMarking = checked,
                                            negativePenalty = track.defaultNegativePenalty
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("negative_marking_switch")
                            )
                        }
                    }
                }
            }

            if (state.aiGenerating) {
                item {
                    AiShimmerLoadingCard(statusText = state.aiLoadingText)
                }
            }

            (state.aiErrorMessage ?: state.autoAddError)?.let { err ->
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
                                Text(text = err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (state.aiMissingKeyPrompt || state.autoAddMissingKey) {
                                    Button(
                                        onClick = onOpenSettingsForKey,
                                        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = LegalNavyDark),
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
                            TextButton(onClick = onClearAiError, modifier = Modifier.align(Alignment.End)) {
                                Text(if (strings.isBn) "বন্ধ করুন" else "Dismiss")
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onStartExam,
                    enabled = !state.aiGenerating && !state.autoAddGenerating,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = androidx.compose.ui.graphics.Color(0xFF0A1220)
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

    // Shortage Alert Dialog with Auto-Find & Add shortcut when pool drops low
    state.shortagePrompt?.let { prompt ->
        AlertDialog(
            onDismissRequest = onDismissShortage,
            icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = WarningAmber) },
            title = { Text(strings.shortageTitle) },
            text = {
                Text(
                    if (prompt.available == 0) {
                        if (strings.isBn) "নির্বাচিত অংশের সব প্রশ্ন ইতিমধ্যেই সমাধান করা হয়েছে। রিসেট করুন অথবা AI দিয়ে নতুন প্রশ্ন যুক্ত করুন।"
                        else "All offline questions in this selection have been attempted. Reset seen history or auto-add fresh AI questions."
                    } else {
                        if (strings.isBn) "আপনি ${prompt.requested}টি প্রশ্ন চেয়েছেন, কিন্তু মাত্র ${prompt.available}টি নতুন প্রশ্ন বাকি আছে।"
                        else "You requested ${prompt.requested} unseen MCQs, but only ${prompt.available} remain."
                    }
                )
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.hasGeminiKey && prompt.available < 10) {
                        Button(
                            onClick = {
                                onDismissShortage()
                                onAutoAddQuestions()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = LegalNavyDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shortage_auto_add_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (strings.isBn) "AI দিয়ে ২০টি নতুন প্রশ্ন যুক্ত করুন" else "Auto-Find & Add 20 New Questions")
                        }
                    }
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
