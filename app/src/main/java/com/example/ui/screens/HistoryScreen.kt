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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.data.UiStrings
import com.example.model.ExamAttempt
import com.example.model.ExamTrack
import com.example.ui.components.GlassCard
import com.example.ui.components.formatDuration
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LocalTrackPalette
import com.example.ui.theme.WrongCrimson
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<ExamAttempt>,
    selectedTrack: ExamTrack,
    barCount: Int,
    bcsCount: Int,
    bankCount: Int,
    policeSiCount: Int,
    customJobCount: Int,
    customJobLabel: String,
    strings: UiStrings,
    onSelectTrack: (ExamTrack) -> Unit,
    onOpenAttempt: (ExamAttempt) -> Unit,
    onDeleteAttempt: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val palette = LocalTrackPalette.current
    var confirmClear by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedTrack == ExamTrack.BAR_COUNCIL,
                    onClick = { onSelectTrack(ExamTrack.BAR_COUNCIL) },
                    label = { Text("${if (strings.isBn) "বার" else "Bar"} ($barCount)", maxLines = 1) },
                    modifier = Modifier.testTag("history_track_bar"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = Color(0xFF0A1220)
                    )
                )
            }
            item {
                FilterChip(
                    selected = selectedTrack == ExamTrack.BCS_PRELIM,
                    onClick = { onSelectTrack(ExamTrack.BCS_PRELIM) },
                    label = { Text("${if (strings.isBn) "বিসিএস" else "BCS"} ($bcsCount)", maxLines = 1) },
                    modifier = Modifier.testTag("history_track_bcs"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = Color(0xFF0A1220)
                    )
                )
            }
            item {
                FilterChip(
                    selected = selectedTrack == ExamTrack.BANK_JOB,
                    onClick = { onSelectTrack(ExamTrack.BANK_JOB) },
                    label = { Text("${strings.trackBankJob} ($bankCount)", maxLines = 1) },
                    modifier = Modifier.testTag("history_track_bank"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = Color(0xFF0A1220)
                    )
                )
            }
            item {
                FilterChip(
                    selected = selectedTrack == ExamTrack.POLICE_SI,
                    onClick = { onSelectTrack(ExamTrack.POLICE_SI) },
                    label = { Text("${if (strings.isBn) "পুলিশ এসআই" else "Police SI"} ($policeSiCount)", maxLines = 1) },
                    modifier = Modifier.testTag("history_track_police_si"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = Color(0xFF0A1220)
                    )
                )
            }
            item {
                FilterChip(
                    selected = selectedTrack == ExamTrack.CUSTOM_JOBS,
                    onClick = { onSelectTrack(ExamTrack.CUSTOM_JOBS) },
                    label = { Text("$customJobLabel ($customJobCount)", maxLines = 1) },
                    modifier = Modifier.testTag("history_track_custom"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = Color(0xFF0A1220)
                    )
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            if (history.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = strings.historyEmptyTitle,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.historyEmptyHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.historyTitle} (${history.size})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = { confirmClear = true },
                                modifier = Modifier.testTag("history_clear_all_btn")
                            ) {
                                Text(strings.clearHistory, color = WrongCrimson)
                            }
                        }
                    }

                items(history, key = { it.id }) { attempt ->
                    GlassCard(
                        shape = RoundedCornerShape(18.dp),
                        borderColor = (if (attempt.passed) CorrectEmerald else WrongCrimson).copy(alpha = 0.25f),
                        onClick = { onOpenAttempt(attempt) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_item_${attempt.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = (if (attempt.passed) CorrectEmerald else WrongCrimson).copy(alpha = 0.14f),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${String.format(Locale.US, "%.0f", attempt.percentage)}%",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (attempt.passed) CorrectEmerald else WrongCrimson
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (strings.isBn) attempt.titleBn else attempt.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = dateFmt.format(Date(attempt.timestampMillis)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "${String.format(Locale.US, "%.2f", attempt.finalScore)}/${attempt.totalQuestions}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accent
                                    )
                                    Text(
                                        text = "✓ ${attempt.correctCount}  ✗ ${attempt.wrongCount}  • ${formatDuration(attempt.timeTakenSeconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeleteAttempt(attempt.id) },
                                modifier = Modifier.testTag("delete_history_${attempt.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.delete,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            icon = { Icon(Icons.Rounded.Quiz, contentDescription = null) },
            title = { Text(strings.clearHistory) },
            text = {
                Text(
                    if (strings.isBn) "সব পরীক্ষার সংরক্ষিত ইতিহাস স্থায়ীভাবে মুছে ফেলতে চান?"
                    else "Permanently delete all saved exam history records?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        onClearAll()
                    }
                ) {
                    Text(strings.delete, color = WrongCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
