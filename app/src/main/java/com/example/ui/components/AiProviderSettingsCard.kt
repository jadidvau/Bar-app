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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiProviderRouter
import com.example.model.AiProvider
import com.example.model.AiProviderConfig
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LegalNavyDark
import com.example.ui.theme.LocalTrackPalette
import com.example.ui.theme.WrongCrimson

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiProviderSettingsCard(
    config: AiProviderConfig,
    isBn: Boolean,
    offlineQuestionCount: Int,
    testing: Boolean,
    testMessage: String?,
    testSuccess: Boolean?,
    onSelectProvider: (AiProvider) -> Unit,
    onSaveKey: (AiProvider, String) -> Unit,
    onSaveModel: (AiProvider, String) -> Unit,
    onTestConnection: (AiProvider, String, String) -> Unit
) {
    val palette = LocalTrackPalette.current
    val provider = config.activeProvider
    val savedKey = config.keyFor(provider)
    val savedModel = config.modelFor(provider)

    var keyDraft by remember(provider, savedKey) { mutableStateOf(savedKey) }
    var showKey by remember(provider) { mutableStateOf(false) }

    val availableModels = remember(provider, config.discoveredGeminiModels) {
        if (provider == AiProvider.GEMINI && config.discoveredGeminiModels.isNotEmpty()) {
            (listOf("auto") + config.discoveredGeminiModels).distinct()
        } else {
            provider.presetModels
        }
    }

    var modelMenuExpanded by remember(provider) { mutableStateOf(false) }
    var useCustomModel by remember(provider, savedModel, availableModels) {
        mutableStateOf(savedModel.isNotBlank() && savedModel !in availableModels)
    }
    var customModelDraft by remember(provider, savedModel) {
        mutableStateOf(if (savedModel !in availableModels) savedModel else "")
    }
    val backupCount = (config.orderedProvidersWithKeys().size - if (config.hasActiveKey) 1 else 0).coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = BrassGold)
                    Text(
                        text = if (isBn) "AI প্রোভাইডার ও API Key" else "AI Provider & Keys (Free)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (config.hasAnyKey) CorrectEmerald.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (config.hasAnyKey) {
                            if (backupCount > 0) "${config.orderedProvidersWithKeys().size} Ready" else if (isBn) "সক্রিয়" else "Ready"
                        } else {
                            if (isBn) "সেট নেই" else "Not Set"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (config.hasAnyKey) CorrectEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = if (isBn)
                    "একটি ফ্রি Gemini, Groq বা OpenRouter API Key দিন। একটি ব্যস্ত থাকলে অন্য সংরক্ষিত প্রোভাইডার স্বয়ংক্রিয়ভাবে ব্যাকআপ হিসেবে কাজ করবে। অফলাইনে $offlineQuestionCount টি প্রশ্ন Key ছাড়াই চলে।"
                else "Add any free Gemini, Groq, or OpenRouter key. If one provider is busy or unavailable, the app automatically fails over to any other saved key. All $offlineQuestionCount MCQs work offline.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // AI Provider Segmented Selector
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiProvider.entries.forEach { item ->
                    val selected = item == provider
                    val hasItemKey = config.keyFor(item).isNotBlank()
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) palette.accent.copy(alpha = if (palette.isDark) 0.22f else 0.16f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            width = if (selected) 1.4.dp else 1.dp,
                            color = if (selected) palette.accent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectProvider(item) }
                            .testTag("ai_provider_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (hasItemKey) CorrectEmerald else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(8.dp)
                            ) {}
                            Text(
                                text = item.shortEn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) palette.accent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Provider Caption + Failover Note
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.accent.copy(alpha = if (palette.isDark) 0.10f else 0.08f),
                border = BorderStroke(0.6.dp, palette.accent.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when (provider) {
                        AiProvider.GEMINI -> if (config.discoveredGeminiModels.isNotEmpty()) {
                            if (isBn) "${provider.labelBn} • ${config.discoveredGeminiModels.size}টি লাইভ মডেল শনাক্ত হয়েছে (Auto-Discovery সক্রিয়)"
                            else "${provider.labelEn} • ${config.discoveredGeminiModels.size} live models auto-discovered (24h cache)"
                        } else {
                            if (isBn) "${provider.labelBn} • টেস্ট বা প্রথম ব্যবহারে লাইভ মডেল স্বয়ংক্রিয়ভাবে খুঁজবে"
                            else "${provider.labelEn} • Auto-discovers live v1beta models on first call or Test"
                        }
                        AiProvider.GROQ -> if (isBn)
                            "${provider.labelBn} • আল্ট্রা-ফাস্ট OpenAI-সামঞ্জস্যপূর্ণ এন্ডপয়েন্ট"
                        else "${provider.labelEn} • Ultra-fast free endpoint (api.groq.com)"
                        AiProvider.OPENROUTER -> if (isBn)
                            "${provider.labelBn} • ফ্রি ওপেন-সোর্স মডেল (:free)"
                        else "${provider.labelEn} • Free open-source models (openrouter.ai)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            // API Key Input
            OutlinedTextField(
                value = keyDraft,
                onValueChange = { keyDraft = it },
                label = { Text("${provider.shortEn} API Key") },
                placeholder = { Text(provider.keyHint) },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(
                        onClick = { showKey = !showKey },
                        modifier = Modifier.testTag("toggle_api_key_visibility_btn")
                    ) {
                        Icon(
                            imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showKey) "Hide API Key" else "Show API Key"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gemini_api_key_input")
            )

            // Save Key + Test Connection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSaveKey(provider, keyDraft) },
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
                        text = if (isBn) "Key সংরক্ষণ" else "Save Key",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = {
                        val effectiveModel = if (useCustomModel) customModelDraft else savedModel
                        onTestConnection(provider, keyDraft, effectiveModel)
                    },
                    enabled = !testing && (keyDraft.isNotBlank() || savedKey.isNotBlank()),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("test_api_key_button")
                ) {
                    if (testing) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.NetworkCheck,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBn) "সংযোগ টেস্ট" else "Test Connection",
                        color = palette.accent,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (savedKey.isNotBlank() || keyDraft.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        keyDraft = ""
                        onSaveKey(provider, "")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("clear_api_key_button")
                ) {
                    Text(if (isBn) "${provider.shortEn} Key মুছে ফেলুন" else "Clear ${provider.shortEn} Key", maxLines = 1)
                }
            }

            // Live Test Result Pill
            testMessage?.let { msg ->
                val statusColor = when (testSuccess) {
                    true -> CorrectEmerald
                    false -> WrongCrimson
                    null -> palette.accent
                }
                val statusIcon = when (testSuccess) {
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

            // Model Dropdown & Custom Model ID Input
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
                        text = if (isBn) "${provider.shortEn} মডেল" else "${provider.shortEn} Model",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (savedModel == "auto") "Auto (Live)" else savedModel.substringAfterLast("/"),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = palette.accent,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            ExposedDropdownMenuBox(
                expanded = modelMenuExpanded,
                onExpandedChange = { modelMenuExpanded = !modelMenuExpanded }
            ) {
                val customLabel = if (isBn) "কাস্টম মডেল আইডি..." else "Custom model ID..."
                val selectedDisplay = when {
                    useCustomModel -> customLabel
                    savedModel == "auto" -> if (isBn) "Auto (সেরা লাইভ মডেল)" else "Auto (Best live model)"
                    else -> savedModel
                }
                OutlinedTextField(
                    value = selectedDisplay,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (isBn) "সক্রিয় মডেল" else "Active Model") },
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
                    availableModels.forEach { preset ->
                        val label = when {
                            preset == "auto" -> if (isBn) "Auto (সেরা লাইভ মডেল)" else "Auto (Best live model)"
                            preset == provider.defaultModel -> if (isBn) "$preset (ডিফল্ট)" else "$preset (Default)"
                            else -> preset
                        }
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                useCustomModel = false
                                modelMenuExpanded = false
                                onSaveModel(provider, preset)
                            }
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text(customLabel) },
                        onClick = {
                            useCustomModel = true
                            if (customModelDraft.isBlank()) customModelDraft = savedModel
                            modelMenuExpanded = false
                        }
                    )
                }
            }

            if (useCustomModel) {
                OutlinedTextField(
                    value = customModelDraft,
                    onValueChange = { customModelDraft = it },
                    label = { Text(if (isBn) "কাস্টম মডেল নাম" else "Custom Model ID") },
                    placeholder = { Text(provider.defaultModel) },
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
                            val cleaned = AiProviderRouter.normalizeModelId(customModelDraft, provider)
                            customModelDraft = cleaned
                            onSaveModel(provider, cleaned)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassGold,
                            contentColor = LegalNavyDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (isBn) "মডেল সংরক্ষণ" else "Save Model", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            useCustomModel = false
                            customModelDraft = ""
                            onSaveModel(provider, provider.defaultModel)
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (isBn) "ডিফল্ট" else "Reset")
                    }
                }
            }
        }
    }
}
