package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActsRegistry
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.data.bank.BankRegistry
import com.example.model.BankCategory
import com.example.model.DifficultyLevel
import com.example.model.ExamTrack
import com.example.model.ParsedMcqDraft
import com.example.ui.components.AiShimmerLoadingCard
import com.example.ui.theme.BrassGold
import com.example.ui.theme.LegalNavyDark
import com.example.ui.theme.LocalTrackPalette
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.PrepUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PdfImportScreen(
    state: PrepUiState,
    strings: UiStrings,
    onPickPdf: (Uri, String) -> Unit,
    onSetTargetTrack: (ExamTrack) -> Unit,
    onSetTargetBankCategory: (String) -> Unit,
    onSetTargetAct: (String) -> Unit,
    onToggleDraft: (String) -> Unit,
    onUpdateDraft: (ParsedMcqDraft) -> Unit,
    onSaveSelected: () -> Unit,
    onSetPasteText: (String) -> Unit,
    onSetAiCount: (Int) -> Unit,
    onSetAiDifficulty: (DifficultyLevel) -> Unit,
    onUseLoadedPdfText: () -> Unit,
    onGenerateFromBareAct: () -> Unit,
    onOpenSettingsForKey: () -> Unit,
    onClearAiError: () -> Unit
) {
    val palette = LocalTrackPalette.current
    val isBankTarget = state.pdfTargetTrack == ExamTrack.BANK_JOB
    val isPoliceTarget = state.pdfTargetTrack == ExamTrack.POLICE_SI
    val isCustomTarget = state.pdfTargetTrack == ExamTrack.CUSTOM_JOBS
    val context = LocalContext.current
    var activeSubTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var readerFontSize by remember { mutableIntStateOf(15) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var name = "selected.pdf"
            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && idx >= 0) {
                        name = cursor.getString(idx) ?: name
                    }
                }
            }
            onPickPdf(uri, name)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeSubTab) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text(strings.pdfTabExtractor, maxLines = 1) },
                modifier = Modifier.testTag("pdf_tab_extractor")
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text(strings.pdfTabReader, maxLines = 1) },
                modifier = Modifier.testTag("pdf_tab_reader")
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            if (activeSubTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Card 1: Upload Bare Act PDF
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = BrassGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.importPdfTitle, style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = if (isBankTarget) {
                                        if (strings.isBn) "ব্যাংক জব PDF (যেমন: Biddabari, Satt Academy) আপলোড করে স্বয়ংক্রিয়ভাবে প্রশ্নব্যাংকে যুক্ত করুন।"
                                        else "Upload past-year Bank Job PDFs (e.g., Biddabari, Satt Academy) or Bare Acts to extract & tag MCQs."
                                    } else strings.pdfHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (strings.isBn) "কোন ট্র্যাকে যুক্ত হবে?" else "Assign to Track",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = state.pdfTargetTrack == ExamTrack.BAR_COUNCIL,
                                            onClick = { onSetTargetTrack(ExamTrack.BAR_COUNCIL) },
                                            label = { Text(strings.trackBarCouncil, maxLines = 1) },
                                            modifier = Modifier.testTag("pdf_track_bar_chip")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = isBankTarget,
                                            onClick = { onSetTargetTrack(ExamTrack.BANK_JOB) },
                                            label = { Text(strings.trackBankJob, maxLines = 1) },
                                            modifier = Modifier.testTag("pdf_track_bank_chip")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = isPoliceTarget,
                                            onClick = { onSetTargetTrack(ExamTrack.POLICE_SI) },
                                            label = { Text(if (strings.isBn) "পুলিশ এসআই" else "Police SI", maxLines = 1) },
                                            modifier = Modifier.testTag("pdf_track_police_si_chip")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = isCustomTarget,
                                            onClick = { onSetTargetTrack(ExamTrack.CUSTOM_JOBS) },
                                            label = {
                                                Text(
                                                    if (strings.isBn) state.activeCustomJobTrack.shortBn else state.activeCustomJobTrack.shortEn,
                                                    maxLines = 1
                                                )
                                            },
                                            modifier = Modifier.testTag("pdf_track_custom_chip")
                                        )
                                    }
                                }
                                if (isBankTarget) {
                                    Text(
                                        text = if (strings.isBn) "ব্যাংক ক্যাটাগরি নির্বাচন করুন" else "Select Bank Category",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        BankCategory.entries.forEach { cat ->
                                            FilterChip(
                                                selected = state.pdfTargetBankCategory == cat.id,
                                                onClick = { onSetTargetBankCategory(cat.id) },
                                                label = { Text(if (strings.isBn) cat.shortBn else cat.shortEn) }
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isBankTarget) {
                                        if (strings.isBn) "ব্যাংক বিষয় নির্বাচন করুন" else "Select Bank Subject"
                                    } else strings.selectTargetAct,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val units = BcsRegistry.unitsForTrack(state.pdfTargetTrack, state.activeCustomJobTrack)
                                    units.forEach { unit ->
                                        FilterChip(
                                            selected = state.pdfTargetActId == unit.id,
                                            onClick = { onSetTargetAct(unit.id) },
                                            label = { Text(unit.shortCode) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = androidx.compose.ui.graphics.Color(0xFF0A1220)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("pick_pdf_button")
                                ) {
                                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.pickPdfButton, fontWeight = FontWeight.Bold)
                                }
                                if (state.pdfExtracting) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Reading ${state.pdfFileName}...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }

                    // Card 2: Bare Act PDF / Section Text -> Unlimited AI MCQ Generator
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, BrassGold.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = BrassGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isBankTarget) {
                                                if (strings.isBn) "ব্যাংক জব AI প্রশ্ন জেনারেটর" else "Bank Job AI MCQ Generator"
                                            } else {
                                                if (strings.isBn) "Bare Act AI প্রশ্ন জেনারেটর" else "Bare Act AI MCQ Generator"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Text(
                                    text = if (isBankTarget) {
                                        if (strings.isBn)
                                            "যেকোনো ব্যাংক পরীক্ষার প্রশ্ন বা নোটের টেক্সট পেস্ট করে ধাপে ধাপে ব্যাখ্যাসহ নতুন MCQ তৈরি করুন।"
                                        else "Paste Bank Job study notes or uploaded PDF text (Biddabari, Satt Academy, etc.) to generate tagged MCQs with step-by-step math."
                                    } else {
                                        if (strings.isBn)
                                            "যেকোনো Bare Act-এর ধারা/অধ্যায়ের টেক্সট পেস্ট করুন বা আপলোডকৃত PDF ব্যবহার করে নতুন MCQ তৈরি করে সরাসরি প্রশ্নব্যাংকে সংরক্ষণ করুন।"
                                        else "Paste any Bare Act section text or use your uploaded PDF to generate unique MCQs and save them straight to the non-repeating bank."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (state.pdfRawText.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = onUseLoadedPdfText,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("use_loaded_pdf_text_btn")
                                    ) {
                                        Text(
                                            if (strings.isBn) "লোডকৃত PDF টেক্সট ব্যবহার করুন"
                                            else "Use Loaded PDF Text (${state.pdfRawText.length} chars)"
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = state.bareActPasteText,
                                    onValueChange = onSetPasteText,
                                    label = {
                                        Text(
                                            if (isBankTarget) {
                                                if (strings.isBn) "ব্যাংক প্রশ্ন বা স্টাডি টেক্সট পেস্ট করুন"
                                                else "Paste Bank Question / Study Text"
                                            } else {
                                                if (strings.isBn) "ধারা বা Bare Act টেক্সট পেস্ট করুন"
                                                else "Paste Bare Act Section / Text"
                                            }
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            if (isBankTarget) {
                                                if (strings.isBn) "যেমন: Bangladesh Bank AD Math / Banking excerpt..."
                                                else "e.g., Bangladesh Bank AD / Combined Bank note or MCQ excerpt..."
                                            } else {
                                                if (strings.isBn) "যেমন: Section 154 CrPC — Every information relating to..."
                                                else "e.g., Section 154 CrPC — Every information relating to..."
                                            }
                                        )
                                    },
                                    minLines = 4,
                                    maxLines = 8,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bare_act_paste_input")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (strings.isBn) "সংখ্যা:" else "Count:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    listOf(5, 10, 15, 20).forEach { count ->
                                        FilterChip(
                                            selected = state.bareActAiCount == count,
                                            onClick = { onSetAiCount(count) },
                                            label = { Text("$count") },
                                            modifier = Modifier.testTag("bare_act_count_$count")
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        DifficultyLevel.MIXED to (if (strings.isBn) "মিশ্র" else "Mixed"),
                                        DifficultyLevel.EASY to (if (strings.isBn) "সহজ" else "Easy"),
                                        DifficultyLevel.MEDIUM to (if (strings.isBn) "মাঝারি" else "Medium"),
                                        DifficultyLevel.HARD to (if (strings.isBn) "কঠিন" else "Hard")
                                    ).forEach { (diff, label) ->
                                        FilterChip(
                                            selected = state.bareActAiDifficulty == diff,
                                            onClick = { onSetAiDifficulty(diff) },
                                            label = { Text(label) }
                                        )
                                    }
                                }

                                state.aiErrorMessage?.let { err ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = WarningAmber.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, WarningAmber),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(err, style = MaterialTheme.typography.bodySmall)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (state.aiMissingKeyPrompt) {
                                                    TextButton(onClick = onOpenSettingsForKey) {
                                                        Text(if (strings.isBn) "API Key সেট করুন" else "Set API Key")
                                                    }
                                                }
                                                TextButton(onClick = onClearAiError) {
                                                    Text(if (strings.isBn) "বন্ধ করুন" else "Dismiss")
                                                }
                                            }
                                        }
                                    }
                                }

                                if (state.aiGenerating) {
                                    AiShimmerLoadingCard(
                                        statusText = state.aiLoadingText.ifBlank { "Generating MCQs..." }
                                    )
                                }

                                Button(
                                    onClick = onGenerateFromBareAct,
                                    enabled = !state.aiGenerating,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = androidx.compose.ui.graphics.Color(0xFF0A1220)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("generate_from_bare_act_btn")
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (state.aiGenerating) {
                                            if (strings.isBn) "তৈরি হচ্ছে..." else "Generating..."
                                        } else if (isBankTarget) {
                                            if (strings.isBn) "এই টেক্সট থেকে ব্যাংক MCQ তৈরি করুন"
                                            else "Generate Bank MCQs from Text"
                                        } else {
                                            if (strings.isBn) "এই আইন/ধারা থেকে MCQ তৈরি করুন"
                                            else "Generate MCQs from This Act/Section"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (state.pdfScannedWarning) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = WarningAmber.copy(alpha = 0.14f)),
                                border = BorderStroke(1.dp, WarningAmber)
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = WarningAmber)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(strings.pdfNoTextTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(strings.pdfNoTextBody, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }

                    if (state.pdfDrafts.isNotEmpty()) {
                        val selectedCount = state.pdfDrafts.count { it.selected }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${strings.extractedCount}: ${state.pdfDrafts.size}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Button(
                                    onClick = onSaveSelected,
                                    enabled = selectedCount > 0,
                                    modifier = Modifier.testTag("save_pdf_drafts_button")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${strings.saveSelectedToBank} ($selectedCount)")
                                }
                            }
                        }
                        items(state.pdfDrafts, key = { it.id }) { draft ->
                            PdfDraftEditorCard(
                                draft = draft,
                                onToggle = { onToggleDraft(draft.id) },
                                onUpdate = onUpdateDraft
                            )
                        }
                    }
                }
            } else {
                // Study Reader Tab
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            placeholder = { Text(strings.searchInText) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { readerFontSize = (readerFontSize - 1).coerceAtLeast(12) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Smaller text")
                        }
                        IconButton(onClick = { readerFontSize = (readerFontSize + 1).coerceAtMost(24) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Larger text")
                        }
                    }

                    if (state.pdfRawText.isBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.readerEmptyHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    } else {
                        val paragraphs = remember(state.pdfRawText, searchQuery) {
                            val all = state.pdfRawText.split(Regex("""\n{2,}""")).filter { it.isNotBlank() }
                            if (searchQuery.isBlank()) all
                            else all.filter { it.contains(searchQuery, ignoreCase = true) }
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 108.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(paragraphs.size) { idx ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = paragraphs[idx].trim(),
                                        fontSize = readerFontSize.sp,
                                        lineHeight = (readerFontSize + 8).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(14.dp)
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

@Composable
private fun PdfDraftEditorCard(
    draft: ParsedMcqDraft,
    onToggle: () -> Unit,
    onUpdate: (ParsedMcqDraft) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = draft.selected, onCheckedChange = { onToggle() })
                Text(
                    text = BcsRegistry.findUnitAnywhere(draft.actId)?.shortCode ?: "MCQ",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrassGold,
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedTextField(
                value = draft.questionText,
                onValueChange = { onUpdate(draft.copy(questionText = it)) },
                label = { Text("Question") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = draft.reference,
                onValueChange = { onUpdate(draft.copy(reference = it)) },
                label = { Text("Section / Reference") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("A", "B", "C", "D").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = draft.correctIndex == idx,
                        onClick = { onUpdate(draft.copy(correctIndex = idx)) },
                        label = { Text(label) }
                    )
                }
            }
            OutlinedTextField(
                value = draft.explanation,
                onValueChange = { onUpdate(draft.copy(explanation = it)) },
                label = { Text("Explanation") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
