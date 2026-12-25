package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.ExamTrack
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalTrackPalette
import com.example.viewmodel.PrepUiState

private fun bankSubjectIcon(unitId: String): ImageVector = when (unitId) {
    "cpc_1908" -> Icons.Rounded.AccountBalance
    "crpc_1898" -> Icons.Rounded.Gavel
    "penal_1860" -> Icons.Rounded.Shield
    "evidence_1872" -> Icons.Rounded.MenuBook
    "sra_1877" -> Icons.Rounded.Balance
    "limitation_1908" -> Icons.Rounded.Schedule
    "bcs_bangla", "bank_bangla", "psi_bangla" -> Icons.Rounded.Translate
    "bcs_english", "bank_english", "psi_english" -> Icons.Rounded.MenuBook
    "bcs_bd_affairs", "bank_gk" -> Icons.Rounded.AccountBalance
    "bcs_intl_affairs" -> Icons.Rounded.Public
    "bcs_geography" -> Icons.Rounded.Terrain
    "bcs_science" -> Icons.Rounded.Science
    "bcs_ict", "bank_ict" -> Icons.Rounded.Computer
    "bcs_math", "bank_math", "psi_gk_math" -> Icons.Rounded.Calculate
    "bcs_mental", "bank_analytical", "psi_psychology" -> Icons.Rounded.Psychology
    "bcs_ethics" -> Icons.Rounded.Balance
    "psi_law" -> Icons.Rounded.Shield
    else -> Icons.Rounded.VerifiedUser
}

/**
 * Clean Question Bank (প্রশ্নব্যাংক) tab: browse all 5 exam tracks and every Act/Subject
 * with mastery progress, instant Read (Study Mode), and Quick Exam buttons.
 */
@Composable
fun QuestionBankScreen(
    state: PrepUiState,
    strings: UiStrings,
    onSelectTrack: (ExamTrack) -> Unit,
    onOpenMoreJobs: () -> Unit,
    onReadSubject: (String) -> Unit,
    onStartSubjectExam: (String) -> Unit,
    onOpenAutoSync: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val isBn = strings.isBn
    val units = BcsRegistry.unitsForTrack(state.activeTrack, state.activeCustomJobTrack)
    val total = state.activeQuestions.size
    val unseen = state.activeTotalUnseen
    val done = (total - unseen).coerceAtLeast(0)
    val progress = if (total > 0) done.toFloat() / total.toFloat() else 0f

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "প্রশ্নব্যাংক ও বিষয়সমূহ" else "Question Bank",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isBn) {
                                "${total}টি মোট প্রশ্ন • ${unseen}টি এখনো বাকি"
                            } else {
                                "$total total MCQs • $unseen unseen remaining"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAutoSync,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bank_auto_sync_button")
                    ) {
                        Text(
                            text = if (isBn) "অটো-সিঙ্ক" else "Sync / AI",
                            color = palette.accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Track Switcher Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tracks = listOf(
                        ExamTrack.BAR_COUNCIL to (if (isBn) "বার কাউন্সিল" else "Bar Council"),
                        ExamTrack.BCS_PRELIM to (if (isBn) "বিসিএস (${state.bcsQuestions.size})" else "BCS (${state.bcsQuestions.size})"),
                        ExamTrack.BANK_JOB to (if (isBn) "ব্যাংক জব" else "Bank Job"),
                        ExamTrack.POLICE_SI to (if (isBn) "পুলিশ SI" else "Police SI"),
                        ExamTrack.CUSTOM_JOBS to (if (isBn) state.activeCustomJobTrack.shortBn else state.activeCustomJobTrack.shortEn)
                    )
                    items(tracks) { (track, label) ->
                        FilterChip(
                            selected = state.activeTrack == track,
                            onClick = { onSelectTrack(track) },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent.copy(alpha = 0.22f),
                                selectedLabelColor = palette.accent
                            ),
                            modifier = Modifier.testTag("bank_track_${track.name.lowercase()}")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onOpenMoreJobs,
                            label = { Text(if (isBn) "আরও +" else "More Jobs +") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("bank_more_jobs_chip")
                        )
                    }
                }
            }

            // Overall Track Mastery Card
            item {
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    borderColor = palette.accent.copy(alpha = 0.42f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isBn) "সামগ্রিক প্রস্তুতি" else "Track Mastery",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(progress * 100).toInt()}% ($done/$total)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = palette.accent,
                            trackColor = palette.accent.copy(alpha = 0.16f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            // Subject / Act Cards
            items(units, key = { it.id }) { unit ->
                val count = state.activeQuestions.count { it.actId == unit.id }
                val unseenCount = state.unseenCountForUnit(unit.id, state.activeTrack)
                val unitDone = (count - unseenCount).coerceAtLeast(0)
                val unitPct = if (count > 0) unitDone.toFloat() / count.toFloat() else 0f

                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    borderColor = palette.accent.copy(alpha = 0.24f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onReadSubject(unit.id) }
                        .testTag("bank_subject_${unit.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = palette.accentSoft,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = bankSubjectIcon(unit.id),
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) unit.nameBn else unit.nameEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isBn) {
                                        "মোট $count • বাকি $unseenCount • ${(unitPct * 100).toInt()}% সম্পন্ন"
                                    } else {
                                        "$count MCQs • $unseenCount left • ${(unitPct * 100).toInt()}% done"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { unitPct },
                            color = palette.accent,
                            trackColor = palette.accent.copy(alpha = 0.14f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onReadSubject(unit.id) },
                                shape = RoundedCornerShape(11.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("bank_read_${unit.id}")
                            ) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBn) "পড়ুন" else "Read", maxLines = 1)
                            }
                            Button(
                                onClick = { onStartSubjectExam(unit.id) },
                                shape = RoundedCornerShape(11.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = palette.accentOnAccent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("bank_exam_${unit.id}")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isBn) "পরীক্ষা" else "Exam", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
