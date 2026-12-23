package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActsRegistry
import com.example.data.AppVersion
import com.example.data.BcsRegistry
import com.example.data.GeminiMcqGenerator
import com.example.data.UiStrings
import com.example.model.AppLanguage
import com.example.model.ExamTrack
import com.example.model.PerformanceMode
import com.example.ui.components.AppLogo
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.GlassCard
import com.example.ui.components.PortfolioLinkButton
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LegalNavy
import com.example.ui.theme.LegalNavyDark
import com.example.ui.theme.LocalTrackPalette
import com.example.ui.theme.WrongCrimson
import com.example.viewmodel.PrepUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AboutSettingsScreen(
    state: PrepUiState,
    strings: UiStrings,
    onToggleDarkMode: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetPerformanceMode: (PerformanceMode) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onTestApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onSaveGeminiModel: (String) -> Unit,
    onImportJson: (Uri) -> Unit,
    onExportJson: (Uri) -> Unit,
    onResetAct: (String) -> Unit,
    onResetAll: () -> Unit,
    onCheckForUpdates: () -> Unit = {}
) {
    var pendingResetActId by remember { mutableStateOf<String?>(null) }
    var confirmResetAll by remember { mutableStateOf(false) }
    var apiKeyDraft by remember(state.geminiApiKey) { mutableStateOf(state.geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    val presetModels = GeminiMcqGenerator.PRESET_MODELS
    var modelMenuExpanded by remember { mutableStateOf(false) }
    var useCustomModelInput by remember(state.geminiModel) {
        mutableStateOf(state.geminiModel !in presetModels)
    }
    var customModelDraft by remember(state.geminiModel) {
        mutableStateOf(if (state.geminiModel !in presetModels) state.geminiModel else "")
    }

    val jsonImporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onImportJson) }

    val jsonExporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportJson) }

    val palette = LocalTrackPalette.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // App Identity Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.heroStart,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(palette.heroStart, palette.heroMid, palette.heroEnd)
                                )
                            )
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppLogo(
                            size = 84.dp,
                            animatedGlow = true,
                            useRasterHighDetail = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.appSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.accent
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = strings.aboutDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "v${AppVersion.APP_VERSION} • com.jadidmollik.barcouncilprep",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onCheckForUpdates,
                            enabled = !state.checkingForUpdate,
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("check_for_updates_button")
                        ) {
                            if (state.checkingForUpdate) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = palette.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (strings.isBn) "আপডেট চেক করুন" else "Check for Updates",
                                color = palette.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        state.updateStatusMessage?.let { msg ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // Executive Glass Developer Profile Card + Portfolio Link
            item {
                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    borderColor = palette.accent.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.heroStart,
                                border = BorderStroke(1.5.dp, palette.accent.copy(alpha = 0.75f)),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "JM",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accent
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.developerLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = strings.developerName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.institutionName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.accent,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                        PortfolioLinkButton(
                            strings = strings,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Appearance & Language Settings
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(strings.appearanceLabel, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (state.darkMode) strings.darkMode else strings.lightMode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.darkMode,
                                onCheckedChange = { onToggleDarkMode() },
                                modifier = Modifier.testTag("settings_dark_mode_switch")
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = state.language == AppLanguage.EN,
                                onClick = { onSetLanguage(AppLanguage.EN) },
                                label = { Text("English") },
                                modifier = Modifier.testTag("settings_lang_en")
                            )
                            FilterChip(
                                selected = state.language == AppLanguage.BN,
                                onClick = { onSetLanguage(AppLanguage.BN) },
                                label = { Text("বাংলা") },
                                modifier = Modifier.testTag("settings_lang_bn")
                            )
                        }
                    }
                }
            }

            // Performance & Adaptive High Refresh Rate Card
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (strings.isBn) "পারফরম্যান্স ও ডিসপ্লে" else "Performance & Display",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.accent.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${state.detectedRefreshRateHz} Hz",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        val statusBadge = when (state.performanceMode) {
                            PerformanceMode.BATTERY_SAVER -> if (strings.isBn)
                                "শনাক্তকৃত ডিসপ্লে: ${state.detectedRefreshRateHz} Hz • ব্যাটারি সেভার সক্রিয়"
                            else "Detected Display: ${state.detectedRefreshRateHz} Hz • Battery Saver Active"
                            PerformanceMode.ULTRA_SMOOTH -> if (strings.isBn)
                                "শনাক্তকৃত ডিসপ্লে: ${state.detectedRefreshRateHz} Hz • সর্বোচ্চ স্মুথনেস সক্রিয়"
                            else "Detected Display: ${state.detectedRefreshRateHz} Hz • Ultra Smooth ON"
                            PerformanceMode.AUTO -> if (strings.isBn)
                                "শনাক্তকৃত ডিসপ্লে: ${state.detectedRefreshRateHz} Hz • Adaptive Smoothness ON"
                            else "Detected Display: ${state.detectedRefreshRateHz} Hz • Adaptive Smoothness ON"
                        }
                        Text(
                            text = statusBadge,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val modeOptions = listOf(
                                PerformanceMode.AUTO to (if (strings.isBn) "অটো" else "Auto"),
                                PerformanceMode.ULTRA_SMOOTH to (if (strings.isBn) "আল্ট্রা স্মুথ" else "Ultra Smooth"),
                                PerformanceMode.BATTERY_SAVER to (if (strings.isBn) "ব্যাটারি সেভার" else "Battery Saver")
                            )
                            modeOptions.forEach { (mode, label) ->
                                FilterChip(
                                    selected = state.performanceMode == mode,
                                    onClick = { onSetPerformanceMode(mode) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("settings_perf_${mode.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Optional Gemini API Key Card (Unlimited AI Mode)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f))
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
                                Icon(Icons.Rounded.Key, contentDescription = null, tint = BrassGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (strings.isBn) "Gemini API Key (ঐচ্ছিক)" else "Gemini API Key (Optional)",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (state.hasGeminiKey) CorrectEmerald.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (state.hasGeminiKey) {
                                        if (strings.isBn) "সক্রিয়" else "Configured"
                                    } else {
                                        if (strings.isBn) "সেট নেই" else "Not Set"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.hasGeminiKey) CorrectEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = if (strings.isBn)
                                "সীমাহীন নতুন AI প্রশ্ন ও Bare Act PDF থেকে MCQ তৈরির জন্য আপনার নিজস্ব Gemini API Key দিন। এটি কেবল আপনার ডিভাইসেই সংরক্ষিত থাকে। অফলাইনে ${state.allQuestions.size}টি প্রশ্ন কোনো Key ছাড়াই কাজ করে।"
                            else "Add your own Gemini API key to unlock unlimited on-demand MCQs and Bare Act PDF/text generation. Stored privately on this device only. All ${state.allQuestions.size} MCQs work offline without a key.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = { apiKeyDraft = it },
                            label = { Text("Gemini API Key") },
                            placeholder = { Text("AIza...") },
                            singleLine = true,
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showApiKey = !showApiKey },
                                    modifier = Modifier.testTag("toggle_api_key_visibility_btn")
                                ) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showApiKey) "Hide API Key" else "Show API Key"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_api_key_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onSaveApiKey(apiKeyDraft) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrassGold,
                                    contentColor = LegalNavyDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_api_key_button")
                            ) {
                                Text(
                                    if (strings.isBn) "Key সংরক্ষণ" else "Save Key",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = { onTestApiKey(apiKeyDraft) },
                                enabled = !state.apiKeyTesting && (apiKeyDraft.isNotBlank() || state.hasGeminiKey),
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(48.dp)
                                    .testTag("test_api_key_button")
                            ) {
                                if (state.apiKeyTesting) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = palette.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.NetworkCheck,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (strings.isBn) "Key টেস্ট করুন" else "Test API Key",
                                    color = palette.accent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                        if (state.hasGeminiKey || apiKeyDraft.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    apiKeyDraft = ""
                                    onClearApiKey()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("clear_api_key_button")
                            ) {
                                Text(if (strings.isBn) "API Key মুছে ফেলুন" else "Clear API Key", maxLines = 1)
                            }
                        }

                        state.apiKeyTestMessage?.let { msg ->
                            val statusColor = when (state.apiKeyTestSuccess) {
                                true -> CorrectEmerald
                                false -> WrongCrimson
                                null -> palette.accent
                            }
                            val statusIcon = when (state.apiKeyTestSuccess) {
                                true -> Icons.Rounded.CheckCircle
                                false -> Icons.Rounded.ErrorOutline
                                null -> Icons.Rounded.AutoAwesome
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = statusColor.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("api_key_test_result")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = statusIcon,
                                        contentDescription = null,
                                        tint = statusColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = statusColor
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (strings.isBn) "AI মডেল (ঐচ্ছিক)" else "AI Model (Optional)",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.accent.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = state.geminiModel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = if (strings.isBn)
                                "অ্যাপ রিবিল্ড না করেই যেকোনো সময় Gemini মডেল পরিবর্তন করুন। ডিফল্ট: ${GeminiMcqGenerator.DEFAULT_MODEL}"
                            else "Switch Gemini models anytime without rebuilding the app. Default: ${GeminiMcqGenerator.DEFAULT_MODEL}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        ExposedDropdownMenuBox(
                            expanded = modelMenuExpanded,
                            onExpandedChange = { modelMenuExpanded = !modelMenuExpanded }
                        ) {
                            val customLabel = if (strings.isBn) "কাস্টম মডেল আইডি..." else "Custom model ID..."
                            val selectedDisplay = if (useCustomModelInput) customLabel else state.geminiModel
                            OutlinedTextField(
                                value = selectedDisplay,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(if (strings.isBn) "সক্রিয় AI মডেল" else "Active AI Model") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelMenuExpanded) },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("gemini_model_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = modelMenuExpanded,
                                onDismissRequest = { modelMenuExpanded = false }
                            ) {
                                presetModels.forEach { preset ->
                                    val label = if (preset == GeminiMcqGenerator.DEFAULT_MODEL) {
                                        if (strings.isBn) "$preset (ডিফল্ট)" else "$preset (Default)"
                                    } else {
                                        preset
                                    }
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            useCustomModelInput = false
                                            modelMenuExpanded = false
                                            onSaveGeminiModel(preset)
                                        },
                                        modifier = Modifier.testTag("gemini_model_option_$preset")
                                    )
                                }
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(customLabel) },
                                    onClick = {
                                        useCustomModelInput = true
                                        if (customModelDraft.isBlank()) {
                                            customModelDraft = state.geminiModel
                                        }
                                        modelMenuExpanded = false
                                    },
                                    modifier = Modifier.testTag("gemini_model_option_custom")
                                )
                            }
                        }

                        if (useCustomModelInput) {
                            OutlinedTextField(
                                value = customModelDraft,
                                onValueChange = { customModelDraft = it },
                                label = { Text(if (strings.isBn) "কাস্টম মডেল নাম" else "Custom Model ID") },
                                placeholder = { Text(GeminiMcqGenerator.DEFAULT_MODEL) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gemini_custom_model_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val cleaned = GeminiMcqGenerator.normalizeModelId(customModelDraft)
                                        customModelDraft = cleaned
                                        onSaveGeminiModel(cleaned)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrassGold,
                                        contentColor = LegalNavyDark
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("save_custom_model_button")
                                ) {
                                    Text(
                                        if (strings.isBn) "মডেল সংরক্ষণ করুন" else "Save Model",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        useCustomModelInput = false
                                        customModelDraft = ""
                                        onSaveGeminiModel(GeminiMcqGenerator.DEFAULT_MODEL)
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("reset_default_model_button")
                                ) {
                                    Text(if (strings.isBn) "ডিফল্ট" else "Reset")
                                }
                            }
                        }
                    }
                }
            }

            // JSON Import / Export Tools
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
                            Icon(Icons.Rounded.Code, contentDescription = null, tint = BrassGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (strings.isBn) "JSON / CSV প্রশ্নব্যাংক ইমপোর্ট ও এক্সপোর্ট"
                                else "JSON / CSV Import & Export",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        val activeTrackLabel = when (state.activeTrack) {
                            ExamTrack.BAR_COUNCIL -> if (strings.isBn) "বার কাউন্সিল" else "Bar Council"
                            ExamTrack.BCS_PRELIM -> if (strings.isBn) "বিসিএস প্রিলিমিনারি" else "BCS Prelim"
                            ExamTrack.BANK_JOB -> strings.trackBankJob
                            ExamTrack.POLICE_SI -> if (strings.isBn) "পুলিশ এসআই" else "Police SI"
                            ExamTrack.CUSTOM_JOBS -> if (strings.isBn) state.activeCustomJobTrack.nameBn else state.activeCustomJobTrack.nameEn
                        }
                        Text(
                            text = "Bar: ${state.allQuestions.size} • BCS: ${state.bcsQuestions.size} • Bank: ${state.bankQuestions.size} • SI: ${state.policeSiQuestions.size} • ${state.activeCustomJobTrack.shortEn}: ${state.customJobQuestions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (strings.isBn) "ডিফল্ট ইমপোর্ট ট্র্যাক: $activeTrackLabel"
                            else "Imports default to active track: $activeTrackLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    jsonImporter.launch(
                                        arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain")
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("import_json_button")
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (strings.isBn) "JSON / CSV ইমপোর্ট" else "Import JSON/CSV", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    val fname = when (state.activeTrack) {
                                        ExamTrack.BCS_PRELIM -> "bcs_prelim_mcqs.json"
                                        ExamTrack.BANK_JOB -> "bd_bank_job_mcqs.json"
                                        ExamTrack.POLICE_SI -> "bd_police_si_mcqs.json"
                                        ExamTrack.CUSTOM_JOBS -> "${state.activeCustomJobId}_mcqs.json"
                                        ExamTrack.BAR_COUNCIL -> "bd_bar_council_mcqs.json"
                                    }
                                    jsonExporter.launch(fname)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_json_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.exportJson, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Reset Attempted Questions Section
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
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = WrongCrimson)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.resetSectionTitle, style = MaterialTheme.typography.titleSmall)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BcsRegistry.unitsForTrack(state.activeTrack, state.activeCustomJobTrack).forEach { unit ->
                                OutlinedButton(
                                    onClick = { pendingResetActId = unit.id },
                                    modifier = Modifier.testTag("reset_act_${unit.id}")
                                ) {
                                    Text(unit.shortCode)
                                }
                            }
                        }
                        Button(
                            onClick = { confirmResetAll = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WrongCrimson,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reset_all_seen_button")
                        ) {
                            Text(
                                when (state.activeTrack) {
                                    ExamTrack.BCS_PRELIM -> if (strings.isBn) "সব ১০টি বিসিএস বিষয় রিসেট করুন" else "Reset All 10 BCS Subjects"
                                    ExamTrack.BANK_JOB -> if (strings.isBn) "সব ৬টি ব্যাংক বিষয় রিসেট করুন" else "Reset All 6 Bank Subjects"
                                    ExamTrack.POLICE_SI -> if (strings.isBn) "সব ৫টি পুলিশ এসআই বিষয় রিসেট করুন" else "Reset All 5 Police SI Subjects"
                                    ExamTrack.CUSTOM_JOBS -> if (strings.isBn) "${state.activeCustomJobTrack.shortBn} রিসেট করুন" else "Reset ${state.activeCustomJobTrack.shortEn}"
                                    ExamTrack.BAR_COUNCIL -> strings.resetAllSeen
                                }
                            )
                        }
                    }
                }
            }

            item {
                DeveloperFooter(strings = strings)
            }
        }
    }

    pendingResetActId?.let { actId ->
        val actName = BcsRegistry.findUnitAnywhere(actId, state.customJobTracks)?.let {
            if (strings.isBn) it.nameBn else it.nameEn
        } ?: actId
        AlertDialog(
            onDismissRequest = { pendingResetActId = null },
            title = { Text(strings.resetConfirmTitle) },
            text = { Text(actName) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetAct(actId)
                        pendingResetActId = null
                    }
                ) {
                    Text(strings.resetConfirmBtn, color = WrongCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingResetActId = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (confirmResetAll) {
        AlertDialog(
            onDismissRequest = { confirmResetAll = false },
            title = { Text(strings.resetConfirmTitle) },
            text = {
                Text(
                    when (state.activeTrack) {
                        ExamTrack.BCS_PRELIM -> {
                            if (strings.isBn) "সব ১০টি বিসিএস বিষয়ের সমাধানকৃত প্রশ্ন হিস্ট্রি রিসেট করতে চান?"
                            else "Reset seen/attempted tracking for all 10 BCS subjects? This cannot be undone."
                        }
                        ExamTrack.BANK_JOB -> {
                            if (strings.isBn) "সব ৬টি ব্যাংক বিষয়ের সমাধানকৃত প্রশ্ন হিস্ট্রি রিসেট করতে চান?"
                            else "Reset seen/attempted tracking for all 6 Bank Job subjects? This cannot be undone."
                        }
                        ExamTrack.POLICE_SI -> {
                            if (strings.isBn) "সব ৫টি পুলিশ এসআই বিষয়ের সমাধানকৃত প্রশ্ন হিস্ট্রি রিসেট করতে চান?"
                            else "Reset seen/attempted tracking for all 5 Police SI subjects? This cannot be undone."
                        }
                        ExamTrack.CUSTOM_JOBS -> {
                            if (strings.isBn) "${state.activeCustomJobTrack.nameBn}-এর সমাধানকৃত প্রশ্ন হিস্ট্রি রিসেট করতে চান?"
                            else "Reset seen/attempted tracking for ${state.activeCustomJobTrack.nameEn}? This cannot be undone."
                        }
                        ExamTrack.BAR_COUNCIL -> {
                            if (strings.isBn) "সব ৭টি আইনের সমাধানকৃত প্রশ্ন হিস্ট্রি রিসেট করতে চান?"
                            else "Reset seen/attempted tracking for all 7 Acts? This cannot be undone."
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetAll()
                        confirmResetAll = false
                    }
                ) {
                    Text(strings.resetConfirmBtn, color = WrongCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetAll = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
