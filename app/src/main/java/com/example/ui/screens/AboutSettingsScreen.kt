package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.ActsRegistry
import com.example.data.AppVersion
import com.example.data.BcsRegistry
import com.example.data.GeminiMcqGenerator
import com.example.data.UiStrings
import com.example.model.AppLanguage
import com.example.model.ExamTrack
import com.example.model.PerformanceMode
import com.example.model.ThemeMode
import com.example.model.AiProvider
import com.example.ui.components.AiProviderSettingsCard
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
    onCheckForUpdates: () -> Unit = {},
    onSelectAiProvider: (AiProvider) -> Unit = {},
    onSaveProviderKey: (AiProvider, String) -> Unit = { _, _ -> },
    onSaveProviderModel: (AiProvider, String) -> Unit = { _, _ -> },
    onTestProviderConnection: (AiProvider, String, String) -> Unit = { _, _, _ -> },
    onSaveUserName: (String) -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit = {}
) {
    var pendingResetActId by remember { mutableStateOf<String?>(null) }
    var confirmResetAll by remember { mutableStateOf(false) }
    var showDeveloperPhotoPreview by remember { mutableStateOf(false) }
    val appContext = LocalContext.current
    val hasDeveloperPhoto = remember(appContext) {
        runCatching {
            appContext.resources.getDrawable(R.drawable.developer_photo, appContext.theme) != null
        }.getOrDefault(false)
    }
    var apiKeyDraft by remember(state.geminiApiKey) { mutableStateOf(state.geminiApiKey) }
    var userNameDraft by remember(state.userDisplayName) { mutableStateOf(state.userDisplayName) }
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
                            val goldRing = Color(0xFFE5B85B).copy(alpha = 0.72f)
                            Surface(
                                shape = CircleShape,
                                color = palette.heroStart,
                                border = BorderStroke(2.dp, goldRing),
                                modifier = Modifier
                                    .size(56.dp)
                                    .shadow(
                                        elevation = 6.dp,
                                        shape = CircleShape,
                                        ambientColor = Color(0xFFE5B85B),
                                        spotColor = Color(0xFFE5B85B)
                                    )
                                    .clip(CircleShape)
                                    .clickable {
                                        if (hasDeveloperPhoto) showDeveloperPhotoPreview = true
                                    }
                                    .testTag("developer_avatar_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    // Graceful JM initials fallback behind the photo
                                    Text(
                                        text = "JM",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accent
                                    )
                                    if (hasDeveloperPhoto) {
                                        Image(
                                            painter = painterResource(id = R.drawable.developer_photo),
                                            contentDescription = stringResource(R.string.content_desc_developer_photo),
                                            contentScale = ContentScale.Crop,
                                            alignment = Alignment.TopCenter,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    }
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

            // Optional User Display Name (for Home greeting & streak)
            item {
                val isBn = strings.isBn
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = if (isBn) "আপনার নাম (ঐচ্ছিক)" else "Your Name (for greeting & streak)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (isBn) {
                                        "খালি রাখলে হোম হেডারে 'বিডি বার কাউন্সিল প্রস্তুতি' দেখাবে"
                                    } else {
                                        "Leave empty to show 'BD Bar Council Prep' on Home"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedTextField(
                            value = userNameDraft,
                            onValueChange = { if (it.length <= 40) userNameDraft = it },
                            singleLine = true,
                            placeholder = {
                                Text(if (isBn) "আপনার নাম লিখুন…" else "Enter your name…")
                            },
                            trailingIcon = {
                                if (userNameDraft.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            userNameDraft = ""
                                            onSaveUserName("")
                                        },
                                        modifier = Modifier.testTag("settings_user_name_clear")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = if (isBn) "নাম মুছুন" else "Clear name",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_user_name_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.userDisplayName.isNotBlank()) {
                                TextButton(
                                    onClick = {
                                        userNameDraft = ""
                                        onSaveUserName("")
                                    },
                                    modifier = Modifier.testTag("settings_user_name_reset")
                                ) {
                                    Text(if (isBn) "রিসেট" else "Reset")
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Button(
                                onClick = { onSaveUserName(userNameDraft) },
                                enabled = userNameDraft.trim() != state.userDisplayName,
                                modifier = Modifier.testTag("settings_user_name_save")
                            ) {
                                Text(if (isBn) "সংরক্ষণ" else "Save")
                            }
                        }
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
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val isBn = strings.isBn
                            Text(strings.appearanceLabel, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = when (state.themeMode) {
                                    ThemeMode.AUTO -> if (isBn) {
                                        if (state.ambientWeather.isLive) "অটো (সূর্যোদয় ও সূর্যাস্ত অনুযায়ী)" else "অটো (ডিভাইস ও সময় অনুযায়ী)"
                                    } else {
                                        if (state.ambientWeather.isLive) "Auto (Live sunrise & sunset)" else "Auto (System & local time)"
                                    }
                                    ThemeMode.LIGHT -> strings.lightMode
                                    ThemeMode.DARK -> strings.darkMode
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = state.themeMode == ThemeMode.AUTO,
                                    onClick = { onSetThemeMode(ThemeMode.AUTO) },
                                    label = { Text(if (isBn) "অটো" else "Auto") },
                                    modifier = Modifier.testTag("settings_theme_auto")
                                )
                                FilterChip(
                                    selected = state.themeMode == ThemeMode.LIGHT,
                                    onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                                    label = { Text(if (isBn) "লাইট" else "Light") },
                                    modifier = Modifier.testTag("settings_theme_light")
                                )
                                FilterChip(
                                    selected = state.themeMode == ThemeMode.DARK,
                                    onClick = { onSetThemeMode(ThemeMode.DARK) },
                                    label = { Text(if (isBn) "ডার্ক" else "Dark") },
                                    modifier = Modifier.testTag("settings_theme_dark")
                                )
                            }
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

            // Multi-Provider Free AI Settings Card (Gemini Auto-Discovery + Groq + OpenRouter)
            item {
                AiProviderSettingsCard(
                    config = state.aiProviderConfig,
                    isBn = strings.isBn,
                    offlineQuestionCount = state.allQuestions.size,
                    testing = state.apiKeyTesting,
                    testMessage = state.apiKeyTestMessage,
                    testSuccess = state.apiKeyTestSuccess,
                    onSelectProvider = onSelectAiProvider,
                    onSaveKey = onSaveProviderKey,
                    onSaveModel = onSaveProviderModel,
                    onTestConnection = onTestProviderConnection
                )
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

    if (showDeveloperPhotoPreview && hasDeveloperPhoto) {
        Dialog(onDismissRequest = { showDeveloperPhotoPreview = false }) {
            val goldRing = Color(0xFFE5B85B).copy(alpha = 0.78f)
            GlassCard(
                shape = RoundedCornerShape(26.dp),
                borderColor = goldRing,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .testTag("developer_photo_preview_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.developerLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = { showDeveloperPhotoPreview = false },
                            modifier = Modifier.testTag("developer_photo_preview_close")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.cancel,
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, goldRing),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .shadow(
                                elevation = 10.dp,
                                shape = RoundedCornerShape(20.dp),
                                ambientColor = Color(0xFFE5B85B),
                                spotColor = Color(0xFFE5B85B)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.developer_photo),
                            contentDescription = stringResource(R.string.content_desc_developer_photo),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = strings.developerName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(15.dp)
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
            }
        }
    }
}
