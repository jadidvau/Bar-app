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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import com.example.data.UiStrings
import com.example.model.ParsedMcqDraft
import com.example.ui.theme.BrassGold
import com.example.ui.theme.LegalNavyDark
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.PrepUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PdfImportScreen(
    state: PrepUiState,
    strings: UiStrings,
    onPickPdf: (Uri, String) -> Unit,
    onSetTargetAct: (String) -> Unit,
    onToggleDraft: (String) -> Unit,
    onUpdateDraft: (ParsedMcqDraft) -> Unit,
    onSaveSelected: () -> Unit
) {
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
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                                    text = strings.pdfHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = strings.selectTargetAct,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ActsRegistry.allActs.forEach { act ->
                                        FilterChip(
                                            selected = state.pdfTargetActId == act.id,
                                            onClick = { onSetTargetAct(act.id) },
                                            label = { Text(act.shortCode) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrassGold,
                                        contentColor = LegalNavyDark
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
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    text = ActsRegistry.findById(draft.actId)?.shortCode ?: "LAW",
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
