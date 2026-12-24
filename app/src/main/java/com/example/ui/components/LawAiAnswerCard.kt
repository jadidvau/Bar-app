package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LawAiEntry
import com.example.ui.theme.BarAccentDark
import com.example.ui.theme.BarAccentLight
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LocalTrackPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LawAiAnswerCard(
    entry: LawAiEntry,
    isDark: Boolean,
    appIsBn: Boolean,
    isTranslating: Boolean,
    isGeneratingMcqs: Boolean,
    onTranslateToggle: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onTurnIntoMcqs: () -> Unit,
    onDelete: () -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalTrackPalette.current
    val gold = if (isDark) BarAccentDark else BarAccentLight
    val ans = entry.activeAnswer
    val ansBn = ans.isBangla
    val timeFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }
    var visible by remember(entry.id) { mutableStateOf(false) }
    LaunchedEffect(entry.id) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(tween(280)) { it / 12 }
    ) {
        GlassCard(
            shape = RoundedCornerShape(22.dp),
            borderColor = gold.copy(alpha = if (isDark) 0.34f else 0.28f),
            modifier = modifier
                .fillMaxWidth()
                .testTag("law_ai_answer_card_${entry.id}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: User Query + Meta + Delete
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = gold.copy(alpha = if (isDark) 0.16f else 0.12f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Gavel,
                                contentDescription = null,
                                tint = gold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.query,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = timeFmt.format(Date(entry.timestampMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (ans.usedGrounding) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CorrectEmerald.copy(alpha = 0.14f),
                                    border = BorderStroke(0.5.dp, CorrectEmerald.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = CorrectEmerald,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = if (ansBn) "ওয়েব যাচাইকৃত" else "Search Grounded",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            fontWeight = FontWeight.SemiBold,
                                            color = CorrectEmerald
                                        )
                                    }
                                }
                            }
                            if (ans.modelUsed.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = gold.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = ans.modelUsed,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = gold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("law_ai_delete_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = if (appIsBn) "মুছে ফেলুন" else "Delete entry",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(color = gold.copy(alpha = 0.16f))

                // 1. Direct Answer (মূল উত্তর)
                SectionBlockHeader(
                    icon = Icons.Rounded.AutoAwesome,
                    title = if (ansBn) "মূল উত্তর" else "Direct Answer",
                    tint = gold
                )
                Text(
                    text = ans.directAnswer,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // 2. Relevant Acts & Sections
                if (ans.relevantActs.isNotEmpty()) {
                    SectionBlockHeader(
                        icon = Icons.Rounded.AccountBalance,
                        title = if (ansBn) "সংশ্লিষ্ট আইন ও ধারা" else "Relevant Acts & Sections",
                        tint = if (isDark) Color(0xFF93C5FD) else Color(0xFF0F2942)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ans.relevantActs.forEach { ref ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Color.White.copy(alpha = 0.05f) else Color(0xFFF1F5F9),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFD6DFEB)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (ref.actName.isNotBlank()) {
                                            Text(
                                                text = listOf(ref.actName, ref.year).filter { it.isNotBlank() }.joinToString(", "),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (ref.section.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = gold.copy(alpha = 0.18f),
                                                border = BorderStroke(0.6.dp, gold.copy(alpha = 0.45f))
                                            ) {
                                                Text(
                                                    text = ref.section,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = gold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (ref.rule.isNotBlank()) {
                                        Text(
                                            text = ref.rule,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Related Case Laws & Precedents
                if (ans.caseLaws.isNotEmpty()) {
                    SectionBlockHeader(
                        icon = Icons.Rounded.Gavel,
                        title = if (ansBn) "সংশ্লিষ্ট মামলা / নজির" else "Related Case Laws & Precedents",
                        tint = if (isDark) Color(0xFFFBBF24) else Color(0xFF9A6B12)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ans.caseLaws.forEach { c ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = gold.copy(alpha = if (isDark) 0.08f else 0.06f),
                                border = BorderStroke(0.8.dp, gold.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = c.caseName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (c.court.isNotBlank() || c.citation.isNotBlank()) {
                                        Text(
                                            text = listOf(c.court, c.citation).filter { it.isNotBlank() }.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = gold
                                        )
                                    }
                                    if (c.ratio.isNotBlank()) {
                                        Text(
                                            text = c.ratio,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Cross-References & Related Laws
                if (ans.crossReferences.isNotEmpty()) {
                    SectionBlockHeader(
                        icon = Icons.Rounded.Link,
                        title = if (ansBn) "সম্পর্কিত অন্যান্য আইন" else "Cross-References & Related Laws",
                        tint = if (isDark) Color(0xFF5EEAD4) else Color(0xFF0F766E)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ans.crossReferences.forEach { xref ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) Color(0xFF14B8A6).copy(alpha = 0.12f) else Color(0xFFE6F7F5),
                                border = BorderStroke(0.6.dp, Color(0xFF14B8A6).copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = xref,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // 5. Bar Council / BJS Exam Tip
                if (ans.examTip.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = gold.copy(alpha = if (isDark) 0.14f else 0.10f),
                        border = BorderStroke(1.dp, gold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = gold,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = if (ansBn) "পরীক্ষার টিপস (বার কাউন্সিল / বিজেএস)" else "Bar Council / BJS Exam Tip",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = gold
                                )
                                Text(
                                    text = ans.examTip,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // 6. Grounding / Sources
                if (ans.groundingSources.isNotEmpty()) {
                    SectionBlockHeader(
                        icon = Icons.Rounded.Public,
                        title = if (ansBn) "সূত্র ও রেফারেন্স" else "Grounding & Sources",
                        tint = CorrectEmerald
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ans.groundingSources.forEach { src ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CorrectEmerald.copy(alpha = 0.12f),
                                border = BorderStroke(0.8.dp, CorrectEmerald.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { openExternalUrl(context, src.url) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = src.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CorrectEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInNew,
                                        contentDescription = "Open source",
                                        tint = CorrectEmerald,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = gold.copy(alpha = 0.14f))

                // Interactive Action Row
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Translate Toggle
                    LawActionChip(
                        label = if (isTranslating) {
                            if (appIsBn) "অনুবাদ হচ্ছে..." else "Translating..."
                        } else if (ans.isBangla) {
                            "Translate to English"
                        } else {
                            "বাংলায় দেখুন"
                        },
                        icon = Icons.Rounded.Translate,
                        tint = if (isDark) Color(0xFF93C5FD) else palette.heroStart,
                        loading = isTranslating,
                        onClick = onTranslateToggle,
                        modifier = Modifier.testTag("law_ai_translate_${entry.id}")
                    )

                    // Copy Answer
                    LawActionChip(
                        label = if (appIsBn) "কপি করুন" else "Copy Answer",
                        icon = Icons.Rounded.ContentCopy,
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("BD Law AI", entry.toShareableText()))
                            onCopied(if (appIsBn) "উত্তর ক্লিপবোর্ডে কপি করা হয়েছে।" else "Answer copied to clipboard!")
                        },
                        modifier = Modifier.testTag("law_ai_copy_${entry.id}")
                    )

                    // Save to Bookmarks
                    LawActionChip(
                        label = if (entry.isBookmarked) {
                            if (appIsBn) "সংরক্ষিত" else "Bookmarked"
                        } else {
                            if (appIsBn) "বুকমার্ক" else "Save"
                        },
                        icon = if (entry.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        tint = if (entry.isBookmarked) gold else MaterialTheme.colorScheme.onSurface,
                        filled = entry.isBookmarked,
                        onClick = onBookmarkToggle,
                        modifier = Modifier.testTag("law_ai_bookmark_${entry.id}")
                    )

                    // Turn into 5 MCQs
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = gold,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isGeneratingMcqs, onClick = onTurnIntoMcqs)
                            .testTag("law_ai_mcqs_${entry.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isGeneratingMcqs) {
                                CircularProgressIndicator(
                                    color = Color(0xFF0A1220),
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = Color(0xFF0A1220),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                text = when {
                                    isGeneratingMcqs -> if (appIsBn) "তৈরি হচ্ছে..." else "Generating..."
                                    entry.generatedMcqsCount > 0 -> if (appIsBn) "+৫ MCQ (${entry.generatedMcqsCount} যুক্ত)" else "Turn into 5 MCQs (${entry.generatedMcqsCount})"
                                    else -> if (appIsBn) "৫টি MCQ বানান" else "Turn into 5 MCQs"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0A1220)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionBlockHeader(
    icon: ImageVector,
    title: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = tint.copy(alpha = 0.14f),
            modifier = Modifier.size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = tint
        )
    }
}

@Composable
private fun LawActionChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    loading: Boolean = false,
    filled: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrackPalette.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (filled) tint.copy(alpha = 0.18f) else if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFF1F5F9),
        border = BorderStroke(
            0.8.dp,
            if (filled) tint.copy(alpha = 0.5f) else if (palette.isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFD6DFEB)
        ),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !loading, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = tint,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1
            )
        }
    }
}
