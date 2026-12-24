package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UiStrings
import com.example.model.LawAiFilter
import com.example.model.LawAiQuickPrompts
import com.example.ui.components.AiShimmerLoadingCard
import com.example.ui.components.GlassCard
import com.example.ui.components.LawAiAnswerCard
import com.example.ui.theme.BarAccentDark
import com.example.ui.theme.BarAccentLight
import com.example.ui.theme.BarDarkBg
import com.example.ui.theme.LightBackground
import com.example.viewmodel.PrepUiState

@Composable
fun LawAiScreen(
    state: PrepUiState,
    strings: UiStrings,
    onAskQuery: (String) -> Unit,
    onTranslateEntry: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTurnIntoMcqs: (String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearHistory: (Boolean) -> Unit,
    onSetSearchQuery: (String) -> Unit,
    onSetFilter: (LawAiFilter) -> Unit,
    onOpenSettingsForKey: () -> Unit,
    onClearError: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val isDark = state.darkMode
    val isBn = strings.isBn
    val gold = if (isDark) BarAccentDark else BarAccentLight
    val bgColor = if (isDark) BarDarkBg else LightBackground
    val keyboard = LocalSoftwareKeyboardController.current
    var queryInput by rememberSaveable { mutableStateOf("") }

    val bookmarkCount = remember(state.lawAiEntries) { state.lawAiEntries.count { it.isBookmarked } }
    val filteredEntries = remember(state.lawAiEntries, state.lawAiFilter, state.lawAiSearchQuery) {
        val base = when (state.lawAiFilter) {
            LawAiFilter.ALL -> state.lawAiEntries
            LawAiFilter.BOOKMARKS -> state.lawAiEntries.filter { it.isBookmarked }
        }
        val q = state.lawAiSearchQuery.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter { e ->
            e.query.lowercase().contains(q) ||
                e.answer.directAnswer.lowercase().contains(q) ||
                e.answer.relevantActs.any { it.actName.lowercase().contains(q) || it.section.lowercase().contains(q) } ||
                e.answer.caseLaws.any { it.caseName.lowercase().contains(q) }
        }
    }

    val submitQuery: (String) -> Unit = { text ->
        val clean = text.trim()
        if (clean.isNotEmpty()) {
            keyboard?.hide()
            onAskQuery(clean)
            queryInput = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF0A1426), bgColor, Color(0xFF060911))
                    } else {
                        listOf(Color(0xFFFBF9F5), bgColor, Color(0xFFEEF2F7))
                    }
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Luxury Glass Header
            Surface(
                color = if (isDark) Color(0xE00C1324) else Color(0xF5FFFFFF),
                border = BorderStroke(1.dp, gold.copy(alpha = if (isDark) 0.25f else 0.18f)),
                shadowElevation = if (isDark) 0.dp else 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("law_ai_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isBn) "পেছনে যান" else "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = gold.copy(alpha = if (isDark) 0.18f else 0.14f),
                        border = BorderStroke(1.dp, gold.copy(alpha = 0.5f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = gold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "BD Law AI • বাংলাদেশ আইন সহায়ক" else "BD Law AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBn) {
                                "বাংলাদেশ আইন ও নজির গবেষণা • ${state.aiProviderConfig.activeBadgeLabel()}"
                            } else {
                                "Bangladesh Legal Research • ${state.aiProviderConfig.activeBadgeLabel()}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = gold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (state.lawAiEntries.isNotEmpty()) {
                        IconButton(
                            onClick = { onClearHistory(state.lawAiFilter == LawAiFilter.BOOKMARKS) },
                            modifier = Modifier.testTag("law_ai_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = if (isBn) "ইতিহাস মুছুন" else "Clear list",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Main Scrollable Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quick Suggestion Chips
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isBn) "দ্রুত প্রশ্ন নির্বাচন করুন" else "Quick Legal Queries",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(LawAiQuickPrompts.items) { item ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isDark) Color(0xFF131D34) else Color.White,
                                        border = BorderStroke(1.dp, gold.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable(enabled = !state.lawAiLoading) {
                                                submitQuery(item.query)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = gold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // All / Bookmarks Filter + Search
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterPill(
                                    label = if (isBn) "সব ইতিহাস (${state.lawAiEntries.size})" else "All History (${state.lawAiEntries.size})",
                                    selected = state.lawAiFilter == LawAiFilter.ALL,
                                    gold = gold,
                                    isDark = isDark,
                                    onClick = { onSetFilter(LawAiFilter.ALL) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("law_ai_filter_all")
                                )
                                FilterPill(
                                    label = if (isBn) "বুকমার্ক ($bookmarkCount)" else "Bookmarks ($bookmarkCount)",
                                    selected = state.lawAiFilter == LawAiFilter.BOOKMARKS,
                                    gold = gold,
                                    isDark = isDark,
                                    icon = Icons.Rounded.Bookmark,
                                    onClick = { onSetFilter(LawAiFilter.BOOKMARKS) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("law_ai_filter_bookmarks")
                                )
                            }

                            if (state.lawAiEntries.isNotEmpty()) {
                                OutlinedTextField(
                                    value = state.lawAiSearchQuery,
                                    onValueChange = onSetSearchQuery,
                                    placeholder = {
                                        Text(
                                            text = if (isBn) "ধারা, আইন বা প্রশ্ন খুঁজুন..." else "Search saved sections, acts, cases...",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = gold
                                        )
                                    },
                                    trailingIcon = if (state.lawAiSearchQuery.isNotEmpty()) {
                                        {
                                            IconButton(onClick = { onSetSearchQuery("") }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Clear,
                                                    contentDescription = "Clear search"
                                                )
                                            }
                                        }
                                    } else null,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = gold,
                                        unfocusedBorderColor = gold.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("law_ai_search_input")
                                )
                            }
                        }
                    }

                    // Error / Missing Key Banner
                    if (state.lawAiError != null) {
                        item {
                            GlassCard(
                                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (state.lawAiMissingKey) Icons.Rounded.Key else Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = state.lawAiError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (state.lawAiMissingKey) {
                                            Button(
                                                onClick = onOpenSettingsForKey,
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = gold,
                                                    contentColor = Color(0xFF0A1220)
                                                ),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text(
                                                    text = if (isBn) "API Key যোগ করুন" else "Add Gemini API Key",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        TextButton(
                                            onClick = onClearError,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(if (isBn) "বন্ধ করুন" else "Dismiss")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Animated Shimmer Loading Card
                    if (state.lawAiLoading) {
                        item {
                            AiShimmerLoadingCard(
                                statusText = state.lawAiStatusText.ifBlank {
                                    if (isBn) "বাংলাদেশের আইন ও মামলার নজির খোঁজা হচ্ছে..."
                                    else "Searching Bangladesh laws & case precedents..."
                                }
                            )
                        }
                    }

                    // Empty State
                    if (filteredEntries.isEmpty() && !state.lawAiLoading) {
                        item {
                            GlassCard(
                                borderColor = gold.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = gold.copy(alpha = 0.14f),
                                        modifier = Modifier.size(58.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (state.lawAiFilter == LawAiFilter.BOOKMARKS) {
                                                    Icons.Rounded.Bookmark
                                                } else {
                                                    Icons.Rounded.AutoAwesome
                                                },
                                                contentDescription = null,
                                                tint = gold,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = when {
                                            state.lawAiFilter == LawAiFilter.BOOKMARKS ->
                                                if (isBn) "এখনো কোনো উত্তর বুকমার্ক করা হয়নি" else "No Bookmarked Answers Yet"
                                            state.lawAiSearchQuery.isNotBlank() ->
                                                if (isBn) "কোনো মিল পাওয়া যায়নি" else "No Matching Legal Queries"
                                            else ->
                                                if (isBn) "বাংলাদেশের যেকোনো আইন বা ধারা জিজ্ঞাসা করুন" else "Ask Any Bangladeshi Law or Section"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (isBn) {
                                            "উদাহরণ: \"CPC Section 11\", \"CrPC 167\", \"ধারা ৫ তামাদি আইন\" অথবা বাস্তব/পরীক্ষামূলক আইনি প্রশ্ন। সব উত্তর অফলাইনে সংরক্ষিত থাকে।"
                                        } else {
                                            "Try \"CPC Section 11\", \"CrPC 167\", \"Penal Code 300\", or any practical Bar Council / BJS question. Grounded in Bangladesh law with strict anti-hallucination rules."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Structured Legal Answer Cards
                    items(filteredEntries, key = { it.id }) { entry ->
                        LawAiAnswerCard(
                            entry = entry,
                            isDark = isDark,
                            appIsBn = isBn,
                            isTranslating = entry.id in state.lawAiTranslatingIds,
                            isGeneratingMcqs = entry.id in state.lawAiGeneratingMcqIds,
                            onTranslateToggle = { onTranslateEntry(entry.id) },
                            onBookmarkToggle = { onToggleBookmark(entry.id) },
                            onTurnIntoMcqs = { onTurnIntoMcqs(entry.id) },
                            onDelete = { onDeleteEntry(entry.id) },
                            onCopied = onNotify
                        )
                    }
                }
            }

            // Sticky Glass Composer Bar + One-Line Legal Disclaimer
            Surface(
                color = if (isDark) Color(0xEC0C1324) else Color(0xF8FFFFFF),
                border = BorderStroke(1.dp, gold.copy(alpha = if (isDark) 0.28f else 0.20f)),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = queryInput,
                            onValueChange = { queryInput = it },
                            placeholder = {
                                Text(
                                    text = if (isBn) "যেকোনো ধারা বা আইনি প্রশ্ন লিখুন..." else "Ask any BD law section (e.g., CPC s.11)...",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submitQuery(queryInput) }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = gold,
                                unfocusedBorderColor = gold.copy(alpha = 0.30f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("law_ai_query_input")
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (queryInput.isNotBlank() && !state.lawAiLoading) gold else gold.copy(alpha = 0.35f),
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .clickable(enabled = queryInput.isNotBlank() && !state.lawAiLoading) {
                                    submitQuery(queryInput)
                                }
                                .testTag("law_ai_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = if (isBn) "পাঠান" else "Send query",
                                    tint = Color(0xFF0A1220),
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (isBn) {
                            "কেবল পরীক্ষার প্রস্তুতি ও আইন শিক্ষার জন্য — আনুষ্ঠানিক আইনি পরামর্শ নয়।"
                        } else {
                            "For exam preparation and legal education only — not formal legal advice."
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    gold: Color,
    isDark: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) gold.copy(alpha = if (isDark) 0.22f else 0.16f) else if (isDark) Color(0xFF10182A) else Color.White,
        border = BorderStroke(1.dp, if (selected) gold else gold.copy(alpha = 0.20f)),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) gold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) gold else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
