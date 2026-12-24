package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UiStrings
import com.example.model.DailyGkCategory
import com.example.model.DailyGkTab
import com.example.ui.components.AiShimmerLoadingCard
import com.example.ui.components.AmbientTrackBackground
import com.example.ui.components.DailyGkArticleCard
import com.example.ui.components.DailyGkQuizDayCard
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalTrackPalette
import com.example.viewmodel.PrepUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val GkEmerald = Color(0xFF10B981)
private val GkAmber = Color(0xFFF59E0B)

@Composable
fun DailyGkScreen(
    state: PrepUiState,
    strings: UiStrings,
    onRefresh: () -> Unit,
    onSetTab: (DailyGkTab) -> Unit,
    onSetCategory: (DailyGkCategory) -> Unit,
    onSetSearchQuery: (String) -> Unit,
    onSelectArchiveDate: (String?) -> Unit,
    onToggleBookmark: (String, String) -> Unit,
    onStartQuiz: (String) -> Unit,
    onAddQuizToBanks: (String) -> Unit,
    onOpenSettingsForKey: () -> Unit,
    onClearError: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val palette = LocalTrackPalette.current
    val isBn = strings.isBn
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }
    val todayArchive = state.todayGkArchive
    val query = state.dailyGkSearchQuery.trim().lowercase()

    val matchesFilter: (com.example.model.DailyGkArticle) -> Boolean = { a ->
        val catOk = state.dailyGkCategory == DailyGkCategory.ALL || a.category == state.dailyGkCategory
        val searchOk = query.isBlank() ||
            a.headlineBn.lowercase().contains(query) ||
            a.headlineEn.lowercase().contains(query) ||
            a.summaryBn.lowercase().contains(query) ||
            a.keyFactBn.lowercase().contains(query) ||
            a.sourceName.lowercase().contains(query) ||
            a.dateKey.lowercase().contains(query)
        catOk && searchOk
    }

    val todayArticles = remember(todayArchive, state.dailyGkCategory, query) {
        todayArchive?.articles?.filter(matchesFilter).orEmpty()
    }
    val archivedArticles = remember(state.dailyGkArchives, state.dailyGkSelectedArchiveDate, state.dailyGkCategory, query) {
        state.dailyGkArchives
            .filter { state.dailyGkSelectedArchiveDate == null || it.dateKey == state.dailyGkSelectedArchiveDate }
            .flatMap { it.articles }
            .filter(matchesFilter)
    }
    val bookmarkedArticles = remember(state.dailyGkArchives, state.dailyGkCategory, query) {
        state.dailyGkBookmarkedArticles.filter(matchesFilter)
    }
    val quizArchives = remember(state.dailyGkArchives, query) {
        state.dailyGkArchives.filter { day ->
            day.quizQuestions.isNotEmpty() && (
                query.isBlank() ||
                    day.dateKey.contains(query) ||
                    day.quizQuestions.any { q ->
                        q.questionBn.lowercase().contains(query) || q.sourceName.lowercase().contains(query)
                    }
                )
        }
    }

    AmbientTrackBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    color = if (palette.isDark) Color(0xCC0A1120) else Color(0xE6FFFFFF),
                    border = BorderStroke(0.5.dp, palette.accent.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 8.dp, top = 40.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("daily_gk_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) "দৈনিক সাম্প্রতিক GK" else "Daily GK & News",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = when {
                                state.dailyGkLoading -> state.dailyGkStatusText.ifBlank {
                                    if (isBn) "আপডেট হচ্ছে..." else "Updating..."
                                }
                                todayArchive != null -> {
                                    val timeStr = dateFmt.format(Date(todayArchive.lastUpdatedMillis))
                                    val srcCount = todayArchive.sourcesFetched.size
                                    if (isBn) "আপডেট: $timeStr • ${srcCount}টি পোর্টাল"
                                    else "Updated $timeStr • $srcCount portals"
                                }
                                else -> if (isBn) "BCS, Bank ও Bar Council প্রস্তুতি" else "Live BD news & exam GK feed"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = GkEmerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onRefresh,
                            enabled = !state.dailyGkLoading,
                            modifier = Modifier.testTag("refresh_daily_gk_button")
                        ) {
                            if (state.dailyGkLoading) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = GkEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh Today's GK",
                                    tint = GkEmerald
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Subtle No-Key banner when showing raw headlines
                    if (!state.hasAnyAiKey || (todayArchive != null && !todayArchive.aiCurated && state.dailyGkMissingKeyHint)) {
                        item {
                            GlassCard(
                                shape = RoundedCornerShape(16.dp),
                                borderColor = GkAmber.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = GkAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (isBn) {
                                            "বাংলা GK সারাংশ ও ডেইলি কুইজ বানাতে Settings-এ ফ্রি Gemini/Groq API key যোগ করুন।"
                                        } else {
                                            "Add a free Gemini/Groq API key in Settings to auto-generate Bangla GK summaries & Daily Quiz."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = onOpenSettingsForKey,
                                        modifier = Modifier.testTag("daily_gk_add_key_button")
                                    ) {
                                        Text(
                                            text = if (isBn) "যোগ করুন" else "Add Key",
                                            color = GkAmber,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Inline error/warning banner
                    state.dailyGkError?.let { errMsg ->
                        item {
                            GlassCard(
                                shape = RoundedCornerShape(14.dp),
                                borderColor = Color(0xFFEF4444).copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = errMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = onClearError) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Dismiss",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Loading shimmer card while fetching/curating
                    if (state.dailyGkLoading) {
                        item {
                            AiShimmerLoadingCard(
                                statusText = state.dailyGkStatusText.ifBlank {
                                    if (isBn) "খবর সংগ্রহ ও GK প্রস্তুত হচ্ছে..." else "Fetching news & curating GK..."
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // 4 Interactive Feed Tabs
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DailyGkTab.entries.forEach { tab ->
                                val selected = state.dailyGkTab == tab
                                val badgeCount = when (tab) {
                                    DailyGkTab.TODAY -> todayArchive?.articles?.size ?: 0
                                    DailyGkTab.ARCHIVE -> state.dailyGkArchives.size
                                    DailyGkTab.BOOKMARKS -> state.dailyGkTotalSavedCount
                                    DailyGkTab.QUIZ -> state.dailyGkArchives.count { it.quizQuestions.isNotEmpty() }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GkEmerald else if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFF1F5F9),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) GkEmerald else palette.accent.copy(alpha = 0.22f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSetTab(tab) }
                                        .testTag("daily_gk_tab_${tab.name.lowercase()}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isBn) tab.labelBn else tab.labelEn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color(0xFF061612) else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = badgeCount.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (selected) Color(0xFF061612).copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Offline Instant Search Bar
                    item {
                        OutlinedTextField(
                            value = state.dailyGkSearchQuery,
                            onValueChange = onSetSearchQuery,
                            placeholder = {
                                Text(
                                    if (isBn) "খবর, দেশ, ব্যক্তি, আইন বা তারিখ খুঁজুন..."
                                    else "Search GK, person, country, law or date..."
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = GkEmerald)
                            },
                            trailingIcon = {
                                if (state.dailyGkSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSetSearchQuery("") }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily_gk_search_input")
                        )
                    }

                    // Category filter chips (hidden on Quiz tab)
                    if (state.dailyGkTab != DailyGkTab.QUIZ) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(DailyGkCategory.entries) { cat ->
                                    val selected = state.dailyGkCategory == cat
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSetCategory(cat) },
                                        label = {
                                            Text(
                                                text = if (isBn) cat.labelBn else if (cat == DailyGkCategory.ALL) "All" else cat.labelBn,
                                                maxLines = 1
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GkEmerald.copy(alpha = 0.22f),
                                            selectedLabelColor = GkEmerald
                                        ),
                                        modifier = Modifier.testTag("daily_gk_cat_${cat.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    // Archive date selector chips
                    if (state.dailyGkTab == DailyGkTab.ARCHIVE && state.dailyGkArchives.isNotEmpty()) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = state.dailyGkSelectedArchiveDate == null,
                                        onClick = { onSelectArchiveDate(null) },
                                        label = { Text(if (isBn) "সব তারিখ" else "All Dates") }
                                    )
                                }
                                items(state.dailyGkArchives, key = { it.dateKey }) { day ->
                                    FilterChip(
                                        selected = state.dailyGkSelectedArchiveDate == day.dateKey,
                                        onClick = { onSelectArchiveDate(day.dateKey) },
                                        label = { Text("${day.dateKey} (${day.articles.size})") }
                                    )
                                }
                            }
                        }
                    }

                    // Tab body content
                    when (state.dailyGkTab) {
                        DailyGkTab.TODAY -> {
                            if (todayArticles.isEmpty() && !state.dailyGkLoading) {
                                item {
                                    EmptyDailyGkCard(
                                        isBn = isBn,
                                        message = if (isBn) {
                                            "আজকের GK এখনো লোড হয়নি। রিফ্রেশ বাটনে ট্যাপ করুন।"
                                        } else {
                                            "No GK cards for today yet. Tap Refresh to fetch live Bangladeshi news."
                                        },
                                        actionLabel = if (isBn) "আজকের GK আনুন" else "Refresh Today's GK",
                                        onAction = onRefresh
                                    )
                                }
                            } else {
                                // Show quick quiz shortcut banner on Today tab when quiz exists
                                if (todayArchive != null && todayArchive.quizQuestions.isNotEmpty()) {
                                    item {
                                        DailyGkQuizDayCard(
                                            archive = todayArchive,
                                            isToday = true,
                                            isBn = isBn,
                                            onStartQuiz = { onStartQuiz(todayArchive.dateKey) },
                                            onAddToBanks = { onAddQuizToBanks(todayArchive.dateKey) }
                                        )
                                    }
                                }
                                items(todayArticles, key = { it.id }) { article ->
                                    DailyGkArticleCard(
                                        article = article,
                                        isBn = isBn,
                                        showDateBadge = false,
                                        onToggleBookmark = { onToggleBookmark(article.dateKey, article.id) },
                                        onNotify = onNotify
                                    )
                                }
                            }
                        }

                        DailyGkTab.ARCHIVE -> {
                            if (archivedArticles.isEmpty()) {
                                item {
                                    EmptyDailyGkCard(
                                        isBn = isBn,
                                        message = if (isBn) {
                                            "আর্কাইভে কোনো ম্যাচিং GK পাওয়া যায়নি।"
                                        } else {
                                            "No archived GK entries match your filter."
                                        },
                                        actionLabel = if (isBn) "আজকের GK আপডেট করুন" else "Fetch Today's GK",
                                        onAction = onRefresh
                                    )
                                }
                            } else {
                                items(archivedArticles, key = { it.id }) { article ->
                                    DailyGkArticleCard(
                                        article = article,
                                        isBn = isBn,
                                        showDateBadge = true,
                                        onToggleBookmark = { onToggleBookmark(article.dateKey, article.id) },
                                        onNotify = onNotify
                                    )
                                }
                            }
                        }

                        DailyGkTab.BOOKMARKS -> {
                            if (bookmarkedArticles.isEmpty()) {
                                item {
                                    EmptyDailyGkCard(
                                        isBn = isBn,
                                        message = if (isBn) {
                                            "কোনো GK বুকমার্ক করা হয়নি। গুরুত্বপূর্ণ কার্ডে বুকমার্ক আইকনে ট্যাপ করুন।"
                                        } else {
                                            "No saved GK yet. Tap the bookmark icon on important stories to save them offline."
                                        },
                                        actionLabel = if (isBn) "আজকের GK দেখুন" else "Browse Today's GK",
                                        onAction = { onSetTab(DailyGkTab.TODAY) }
                                    )
                                }
                            } else {
                                items(bookmarkedArticles, key = { it.id }) { article ->
                                    DailyGkArticleCard(
                                        article = article,
                                        isBn = isBn,
                                        showDateBadge = true,
                                        onToggleBookmark = { onToggleBookmark(article.dateKey, article.id) },
                                        onNotify = onNotify
                                    )
                                }
                            }
                        }

                        DailyGkTab.QUIZ -> {
                            if (quizArchives.isEmpty()) {
                                item {
                                    EmptyDailyGkCard(
                                        isBn = isBn,
                                        message = if (!state.hasAnyAiKey) {
                                            if (isBn) "ডেইলি কুইজ তৈরি করতে Settings-এ একটি ফ্রি Gemini/Groq API key যোগ করুন।"
                                            else "Add a free Gemini/Groq API key in Settings to generate daily Bangla quizzes."
                                        } else {
                                            if (isBn) "এখনো কোনো ডেইলি কুইজ নেই। রিফ্রেশ ট্যাপ করে আজকের কুইজ তৈরি করুন।"
                                            else "No daily quiz generated yet. Tap Refresh to generate today's quiz."
                                        },
                                        actionLabel = if (!state.hasAnyAiKey) {
                                            if (isBn) "API Key যোগ করুন" else "Open Settings"
                                        } else {
                                            if (isBn) "রিফ্রেশ করুন" else "Generate Today's Quiz"
                                        },
                                        onAction = if (!state.hasAnyAiKey) onOpenSettingsForKey else onRefresh
                                    )
                                }
                            } else {
                                items(quizArchives, key = { "quiz_${it.dateKey}" }) { day ->
                                    DailyGkQuizDayCard(
                                        archive = day,
                                        isToday = day.dateKey == state.todayGkDateKey,
                                        isBn = isBn,
                                        onStartQuiz = { onStartQuiz(day.dateKey) },
                                        onAddToBanks = { onAddQuizToBanks(day.dateKey) }
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun EmptyDailyGkCard(
    isBn: Boolean,
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val palette = LocalTrackPalette.current
    GlassCard(
        shape = RoundedCornerShape(20.dp),
        borderColor = palette.accent.copy(alpha = 0.28f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Newspaper,
                contentDescription = null,
                tint = GkEmerald,
                modifier = Modifier.size(38.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GkEmerald,
                    contentColor = Color(0xFF061612)
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
