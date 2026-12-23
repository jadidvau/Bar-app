package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CustomJobTrack
import com.example.model.ExamTrack
import com.example.ui.components.AmbientTrackBackground
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalTrackPalette
import com.example.viewmodel.PrepUiState

@Composable
fun MoreJobsHubScreen(
    state: PrepUiState,
    statsForTrack: (String) -> Pair<Int, Int>,
    onSelectTrack: (String) -> Unit,
    onCreateTrack: (name: String, subjectsCsv: String, negativePenalty: Double) -> Unit,
    onDeleteTrack: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val palette = LocalTrackPalette.current
    val isBn = state.language.isBangla
    var showCreateDialog by remember { mutableStateOf(false) }

    AmbientTrackBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("more_jobs_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isBn) "ফিরে যান" else "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBn) "আরও চাকরি ও কাস্টম ট্র্যাক" else "More Jobs Hub",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isBn) "প্রতিটি ট্র্যাকের আলাদা প্রশ্নব্যাংক, ইতিহাস ও AI সিঙ্ক"
                        else "Isolated question bank, seen history & AI generator per exam",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Create Custom Track Hero CTA
                item {
                    GlassCard(
                        borderColor = palette.accent.copy(alpha = 0.5f),
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_custom_track_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(palette.accentSoft, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = if (isBn) "নতুন ট্র্যাক" else "Create track",
                                    tint = palette.accent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "+ নতুন কাস্টম পরীক্ষার ট্র্যাক তৈরি করুন"
                                    else "+ Create Custom Exam Track",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.accent
                                )
                                Text(
                                    text = if (isBn) "যেকোনো পরীক্ষার নাম ও বিষয় যোগ করে AI, PDF বা JSON দিয়ে সাজান"
                                    else "Name any exam & subjects, then plug into AI Auto-Add, PDF & JSON/CSV",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Ready-Made Bangladesh Govt Templates Header
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBn) "রেডি-মেড পরীক্ষার টেমপ্লেট ও আপনার ট্র্যাক"
                            else "Ready-Made Templates & Your Tracks",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(state.customJobTracks, key = { it.id }) { track ->
                    val (total, unseen) = remember(track.id, state.customJobQuestions.size, state.activeCustomJobId) {
                        if (track.id == state.activeCustomJobId) {
                            state.customJobQuestions.size to state.customJobTotalUnseen
                        } else {
                            statsForTrack(track.id)
                        }
                    }
                    val isSelected = state.activeTrack == ExamTrack.CUSTOM_JOBS && state.activeCustomJobId == track.id
                    JobTrackCard(
                        track = track,
                        isBn = isBn,
                        isSelected = isSelected,
                        totalQuestions = total,
                        unseenQuestions = unseen,
                        onSelect = { onSelectTrack(track.id) },
                        onDelete = if (!track.isTemplate) ({ onDeleteTrack(track.id) }) else null
                    )
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showCreateDialog) {
        CreateCustomTrackDialog(
            isBn = isBn,
            onDismiss = { showCreateDialog = false },
            onCreate = { name, subjectsCsv, penalty ->
                showCreateDialog = false
                onCreateTrack(name, subjectsCsv, penalty)
            }
        )
    }
}

@Composable
private fun JobTrackCard(
    track: CustomJobTrack,
    isBn: Boolean,
    isSelected: Boolean,
    totalQuestions: Int,
    unseenQuestions: Int,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val palette = LocalTrackPalette.current
    val icon = when (track.id) {
        "bjs_judge" -> Icons.Rounded.Balance
        "primary_teacher", "ntrca_teacher" -> Icons.Rounded.School
        "nsi_officer" -> Icons.Rounded.Security
        else -> Icons.Rounded.WorkOutline
    }

    GlassCard(
        borderColor = if (isSelected) palette.accent else null,
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("job_track_card_${track.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(palette.accentSoft, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isBn) track.nameBn else track.nameEn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = if (isBn) "নির্বাচিত" else "Selected",
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isBn) track.descriptionBn else track.descriptionEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_job_track_${track.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = if (isBn) "ট্র্যাক মুছুন" else "Delete track",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (isBn) "${track.subjects.size} বিষয়" else "${track.subjects.size} Subjects",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.accentSoft
                    ) {
                        Text(
                            text = if (isBn) "$totalQuestions প্রশ্ন ($unseenQuestions নতুন)"
                            else "$totalQuestions MCQs ($unseenQuestions new)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = if (isSelected) {
                        if (isBn) "সক্রিয়" else "Active"
                    } else {
                        if (isBn) "নির্বাচন →" else "Open →"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = palette.accent
                )
            }
        }
    }
}

@Composable
private fun CreateCustomTrackDialog(
    isBn: Boolean,
    onDismiss: () -> Unit,
    onCreate: (name: String, subjectsCsv: String, negativePenalty: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subjects by remember { mutableStateOf("Bangla, English, Math, GK") }
    var penalty by remember { mutableDoubleStateOf(0.25) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBn) "নতুন পরীক্ষার ট্র্যাক তৈরি করুন" else "Create Custom Exam Track",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isBn) "পরীক্ষার নাম (যেমন: Petrobangla)" else "Exam Name (e.g., Petrobangla)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_track_name_input")
                )
                OutlinedTextField(
                    value = subjects,
                    onValueChange = { subjects = it },
                    label = { Text(if (isBn) "বিষয়সমূহ (কমা দিয়ে)" else "Subjects (comma-separated)") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_track_subjects_input")
                )
                Text(
                    text = if (isBn) "নেগেটিভ মার্কিং" else "Negative Marking",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.0 to "None", 0.25 to "-0.25", 0.50 to "-0.50").forEach { (value, label) ->
                        FilterChip(
                            selected = penalty == value,
                            onClick = { penalty = value },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, subjects, penalty) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = LocalTrackPalette.current.accent),
                modifier = Modifier.testTag("confirm_create_custom_track")
            ) {
                Text(
                    text = if (isBn) "তৈরি করুন" else "Create",
                    color = LocalTrackPalette.current.accentOnAccent
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বাতিল" else "Cancel")
            }
        }
    )
}
