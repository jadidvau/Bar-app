package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UiStrings
import com.example.model.DifficultyLevel
import com.example.model.ExamTrack
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LocalTrackPalette
import com.example.viewmodel.PrepUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackSwitcherBottomSheet(
    state: PrepUiState,
    strings: UiStrings,
    onSelectTrack: (ExamTrack) -> Unit,
    onOpenMoreJobs: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val isBn = strings.isBn
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (palette.isDark) Color(0xFF0E1525) else Color.White,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isBn) "আপনার পরীক্ষার ট্র্যাক নির্বাচন করুন" else "Choose Active Exam Track",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            val entries = listOf(
                Triple(ExamTrack.BAR_COUNCIL, if (isBn) "বার কাউন্সিল" else "Bar Council", "${state.allQuestions.size} Law MCQs • -0.25"),
                Triple(ExamTrack.BCS_PRELIM, if (isBn) "বিসিএস প্রিলি" else "BCS Prelim", "${state.bcsQuestions.size} MCQs • -0.50"),
                Triple(ExamTrack.BANK_JOB, if (isBn) "ব্যাংক জব" else "Bank Job", "${state.bankQuestions.size} MCQs • -0.25"),
                Triple(ExamTrack.POLICE_SI, if (isBn) "পুলিশ SI" else "Police SI", "${state.policeSiQuestions.size} MCQs • -0.25"),
                Triple(
                    ExamTrack.CUSTOM_JOBS,
                    if (isBn) state.activeCustomJobTrack.nameBn else state.activeCustomJobTrack.nameEn,
                    "${state.customJobQuestions.size} MCQs • Custom Track"
                )
            )

            entries.forEach { (track, title, subtitle) ->
                val selected = state.activeTrack == track
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) palette.accent.copy(alpha = 0.16f) else if (palette.isDark) Color.White.copy(alpha = 0.04f) else Color(0xFFF3F6FA),
                    border = BorderStroke(
                        if (selected) 1.5.dp else 1.dp,
                        if (selected) palette.accent else palette.accent.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectTrack(track)
                            onDismiss()
                        }
                        .testTag("sheet_track_${track.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = palette.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenMoreJobs()
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sheet_open_more_jobs")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.accent)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBn) "আরও সরকারি/বেসরকারি চাকরি +" else "Explore More Jobs Hub +",
                    color = palette.accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AutoSyncBottomSheet(
    state: PrepUiState,
    strings: UiStrings,
    onSyncCloud: () -> Unit,
    onSetAutoAddCount: (Int) -> Unit,
    onSetAutoAddDifficulty: (DifficultyLevel) -> Unit,
    onAutoAddQuestions: () -> Unit,
    onOpenSettingsForKey: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val isBn = strings.isBn
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val syncFmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (palette.isDark) Color(0xFF0E1525) else Color.White,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isBn) "ক্লাউড সিঙ্ক ও AI প্রশ্ন সংযোজন" else "Cloud Sync & AI Auto-Add",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Cloud Sync Card (5,108+ BCS bank)
            GlassCard(
                shape = RoundedCornerShape(18.dp),
                borderColor = CorrectEmerald.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (state.cloudSync.isSyncing) Icons.Rounded.CloudSync else Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = CorrectEmerald,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) "BCS ক্লাউড প্রশ্নব্যাংক সিঙ্ক" else "BCS Cloud Bank Sync",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val syncText = if (state.cloudSync.lastSyncedAtMillis > 0L) {
                                "${state.cloudSync.totalSynced} synced • ${syncFmt.format(Date(state.cloudSync.lastSyncedAtMillis))}"
                            } else {
                                "${state.bcsQuestions.size} MCQs ready"
                            }
                            Text(
                                text = syncText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = onSyncCloud,
                        enabled = !state.cloudSync.isSyncing,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CorrectEmerald,
                            contentColor = Color(0xFF041C14)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sheet_sync_cloud_button")
                    ) {
                        if (state.cloudSync.isSyncing) {
                            CircularProgressIndicator(strokeWidth = 2.dp, color = Color(0xFF041C14), modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(19.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBn) "এখনই সিঙ্ক করুন" else "Sync Cloud Question Bank",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // AI Auto-Find & Add Card
            GlassCard(
                shape = RoundedCornerShape(18.dp),
                borderColor = palette.accent.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) "AI নতুন প্রশ্ন খুঁজুন ও যোগ করুন" else "AI Auto-Find & Add Questions",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.aiProviderConfig.activeBadgeLabel(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent
                            )
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 20).forEach { count ->
                            FilterChip(
                                selected = state.autoAddCount == count,
                                onClick = { onSetAutoAddCount(count) },
                                label = { Text("$count Q") }
                            )
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyLevel.entries.forEach { diff ->
                            FilterChip(
                                selected = state.autoAddDifficulty == diff,
                                onClick = { onSetAutoAddDifficulty(diff) },
                                label = { Text(diff.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }

                    if (state.hasAnyAiKey) {
                        Button(
                            onClick = {
                                onAutoAddQuestions()
                                onDismiss()
                            },
                            enabled = !state.autoAddGenerating,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.accentOnAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sheet_auto_add_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "${state.autoAddCount}টি নতুন প্রশ্ন তৈরি করুন" else "Generate ${state.autoAddCount} New MCQs",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        TextButton(
                            onClick = {
                                onDismiss()
                                onOpenSettingsForKey()
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "ফ্রি Gemini/Groq API Key যোগ করুন" else "Add Free AI Key in Settings",
                                color = palette.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
