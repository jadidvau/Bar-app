package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.ExamTrack
import com.example.model.LawAct
import com.example.ui.components.DeveloperFooter
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LegalNavy
import com.example.ui.theme.LegalNavyDark
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.PrepUiState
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
    else -> Icons.Rounded.VerifiedUser
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: PrepUiState,
    strings: UiStrings,
    onSelectTrack: (ExamTrack) -> Unit,
    onStartFullMock: () -> Unit,
    onOpenExamsTab: () -> Unit,
    onOpenPdfTab: () -> Unit,
    onSyncCloud: () -> Unit,
    onSetAutoAddCount: (Int) -> Unit,
    onSetAutoAddTarget: (String) -> Unit,
    onAutoAddQuestions: () -> Unit,
    onOpenSettingsForKey: () -> Unit,
    onClearAiError: () -> Unit,
    onSelectAct: (String) -> Unit
) {
    val isBcs = state.activeTrack == ExamTrack.BCS_PRELIM
    val activeUnits = BcsRegistry.unitsForTrack(state.activeTrack)
    val syncDateFmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Dual-Track Switcher Pill Bar (Bar Council vs BCS Prelim)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TrackSwitchPill(
                            title = strings.trackBarCouncil,
                            subtitle = "${state.barTotalUnseen}/${state.allQuestions.size} • -0.25",
                            icon = Icons.Rounded.Gavel,
                            selected = !isBcs,
                            onClick = { onSelectTrack(ExamTrack.BAR_COUNCIL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("track_bar_council_pill")
                        )
                        TrackSwitchPill(
                            title = strings.trackBcsPrelim,
                            subtitle = "${state.bcsTotalUnseen}/${state.bcsQuestions.size} • -0.50",
                            icon = Icons.Rounded.School,
                            selected = isBcs,
                            onClick = { onSelectTrack(ExamTrack.BCS_PRELIM) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("track_bcs_prelim_pill")
                        )
                    }
                }
            }

            // Editorial Hero Banner
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = LegalNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_legal_hero),
                            contentDescription = stringResource(id = R.string.content_desc_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(216.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(216.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            LegalNavyDark.copy(alpha = 0.94f),
                                            LegalNavy.copy(alpha = 0.72f),
                                            LegalNavy.copy(alpha = 0.25f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = BrassGold.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = strings.noRepeatBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrassGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = strings.strictLockBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (isBcs) {
                                    if (strings.isBn) "বিসিএস প্রিলিমিনারি\n১০ম–৫০তম প্রস্তুতি"
                                    else "BCS Preliminary\n10th–50th Mastery"
                                } else {
                                    if (strings.isBn) "বাংলাদেশ বার কাউন্সিল\nMCQ প্রস্তুতি"
                                    else "Bangladesh Bar Council\nMCQ Mastery"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = if (isBcs) {
                                    if (strings.isBn)
                                        "১০টি বিষয় • ${state.bcsQuestions.size}টি প্রশ্ন • ভুল উত্তর -০.৫০"
                                    else "10 Subjects • ${state.bcsQuestions.size} MCQs • -0.50 Penalty"
                                } else {
                                    if (strings.isBn)
                                        "৭টি মূল আইন • ${state.allQuestions.size}টি দ্বিভাষিক প্রশ্ন • -০.২৫"
                                    else "7 Core Laws • ${state.allQuestions.size} Bilingual MCQs • -0.25"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Button(
                                onClick = onStartFullMock,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrassGold,
                                    contentColor = LegalNavyDark
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_start_mock_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBcs) {
                                        if (strings.isBn) "২০০ নম্বরের বিসিএস মক" else "Start 200-Mark BCS Mock"
                                    } else strings.startMockExam,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniCard(
                        label = strings.unseenRemaining,
                        value = "${state.totalUnseenCount}",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        label = strings.attemptedQuestions,
                        value = "${state.totalAttemptedCount}",
                        accent = CorrectEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        label = strings.avgScore,
                        value = "${state.averageScorePercent}%",
                        accent = BrassGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3 Crisp Single-Line Quick Actions (No Text Cutoff)
            item {
                Text(
                    text = strings.quickActions,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenExamsTab,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("home_configure_exam_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.configureExam,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenPdfTab,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("home_import_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.importPdfTitle,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onSyncCloud,
                        enabled = !state.cloudSync.isSyncing,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("home_auto_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.autoSyncShort,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Auto-Sync Cloud Question Bank Card (GitHub 10th–50th BCS)
            item {
                val sync = state.cloudSync
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (sync.isSyncing) BrassGold else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                if (sync.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = BrassGold
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (sync.totalSynced > 0) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                                        contentDescription = null,
                                        tint = if (sync.totalSynced > 0) CorrectEmerald else BrassGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (strings.isBn) "১০ম–৫০তম বিসিএস অটো-সিঙ্ক"
                                        else "10th–50th BCS Auto-Sync",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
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
                        }

                        if (sync.isSyncing && sync.filesTotal > 0) {
                            LinearProgressIndicator(
                                progress = { sync.filesDone.toFloat() / sync.filesTotal.coerceAtLeast(1) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = BrassGold,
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
                            border = BorderStroke(1.dp, BrassGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sync_update_bank_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudSync,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (sync.isSyncing) {
                                    if (strings.isBn) "সিঙ্ক চলছে..." else "Syncing..."
                                } else strings.syncUpdateLabel,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // AI Auto-Find & Add Card (Both Bar Council & BCS Tracks)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (strings.isBn) "AI অটো-ফাইন্ড ও যুক্ত করুন"
                                    else "Auto-Add Fresh Questions (AI)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (!state.hasGeminiKey) {
                                TextButton(
                                    onClick = onOpenSettingsForKey,
                                    modifier = Modifier.testTag("home_ai_set_key_btn")
                                ) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (strings.isBn) "Key দিন" else "Set Key")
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
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = state.autoAddTargetId == "ALL",
                                    onClick = { onSetAutoAddTarget("ALL") },
                                    label = { Text(if (strings.isBn) "সব" else "All") }
                                )
                            }
                            items(activeUnits, key = { "auto_${it.id}" }) { unit ->
                                FilterChip(
                                    selected = state.autoAddTargetId == unit.id,
                                    onClick = { onSetAutoAddTarget(unit.id) },
                                    label = { Text(unit.shortCode, maxLines = 1) }
                                )
                            }
                        }

                        if (state.autoAddGenerating) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = BrassGold
                                )
                                Text(
                                    text = state.autoAddStatusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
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
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassGold,
                                contentColor = LegalNavyDark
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
                                text = if (strings.isBn) {
                                    "${state.autoAddCount}টি নতুন প্রশ্ন অটো-খুঁজে যুক্ত করুন"
                                } else {
                                    "Auto-Find & Add ${state.autoAddCount} New Questions"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Active Track Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isBcs) strings.bcsSubjectsTitle else strings.coreLawsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.activeQuestions.size} ${if (strings.isBn) "প্রশ্ন" else "MCQs"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Act / Subject Cards
            items(activeUnits, key = { it.id }) { unit ->
                ActOverviewCard(
                    act = unit,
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
private fun TrackSwitchPill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) LegalNavy else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) BrassGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) BrassGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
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
private fun ActOverviewCard(
    act: LawAct,
    unseen: Int,
    total: Int,
    strings: UiStrings,
    onClick: () -> Unit
) {
    val attempted = (total - unseen).coerceAtLeast(0)
    val progress = if (total == 0) 0f else attempted.toFloat() / total.toFloat()
    val complete = total > 0 && unseen == 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_act_card_${act.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (complete) CorrectEmerald.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (complete) Icons.Rounded.CheckCircle else unitIcon(act.id),
                    contentDescription = null,
                    tint = if (complete) CorrectEmerald else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = act.shortCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrassGold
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
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (complete) CorrectEmerald else BrassGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (complete) strings.allCaughtUp else strings.unseenFormat(unseen, total),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (complete) CorrectEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = strings.startActExam,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
