package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DailyGkArticle
import com.example.model.DailyGkCategory
import com.example.model.DailyGkDayArchive
import com.example.model.DailyGkImportance
import com.example.ui.theme.LocalTrackPalette

private val GkEmerald = Color(0xFF10B981)
private val GkGold = Color(0xFFE5B85B)

private fun categoryAccent(cat: DailyGkCategory): Color = when (cat) {
    DailyGkCategory.BANGLADESH -> Color(0xFF10B981)
    DailyGkCategory.INTERNATIONAL -> Color(0xFF3B82F6)
    DailyGkCategory.ECONOMY_BANK -> Color(0xFFF59E0B)
    DailyGkCategory.LAW_JUDICIARY -> Color(0xFFE5B85B)
    DailyGkCategory.SCIENCE_TECH -> Color(0xFF8B5CF6)
    DailyGkCategory.SPORTS -> Color(0xFF06B6D4)
    DailyGkCategory.ALL -> Color(0xFF10B981)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyGkArticleCard(
    article: DailyGkArticle,
    isBn: Boolean,
    showDateBadge: Boolean,
    onToggleBookmark: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val palette = LocalTrackPalette.current
    val catColor = categoryAccent(article.category)
    val isHigh = article.importance == DailyGkImportance.HIGH

    GlassCard(
        shape = RoundedCornerShape(20.dp),
        borderColor = if (isHigh) GkGold.copy(alpha = 0.55f) else palette.accent.copy(alpha = 0.25f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top badges: category, importance, optional date
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = catColor.copy(alpha = if (palette.isDark) 0.20f else 0.14f),
                    border = BorderStroke(1.dp, catColor.copy(alpha = 0.42f))
                ) {
                    Text(
                        text = if (isBn) article.category.labelBn else article.category.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = catColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (isHigh) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GkGold.copy(alpha = if (palette.isDark) 0.22f else 0.16f),
                        border = BorderStroke(1.dp, GkGold.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = if (isBn) "★ গুরুত্বপূর্ণ" else "★ High",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GkGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                if (showDateBadge) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFEFF4FA)
                    ) {
                        Text(
                            text = article.dateKey,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Headline
            Text(
                text = article.headlineBn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 23.sp
            )

            // Summary
            if (article.summaryBn.isNotBlank()) {
                Text(
                    text = article.summaryBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp
                )
            }

            // One-line exam key fact callout
            if (article.keyFactBn.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GkEmerald.copy(alpha = if (palette.isDark) 0.12f else 0.09f),
                    border = BorderStroke(1.dp, GkEmerald.copy(alpha = 0.34f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = GkEmerald,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(16.dp)
                        )
                        Text(
                            text = article.keyFactBn,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bottom row: Source portal + 48dp accessible actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (palette.isDark) Color.White.copy(alpha = 0.07f) else Color(0xFFF1F5F9),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = article.sourceName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("daily_gk_bookmark_${article.id}")
                    ) {
                        Icon(
                            imageVector = if (article.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (article.isBookmarked) "Remove bookmark" else "Bookmark",
                            tint = if (article.isBookmarked) GkGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    if (article.sourceUrl.startsWith("http")) {
                        IconButton(
                            onClick = { openExternalUrl(context, article.sourceUrl) },
                            modifier = Modifier.testTag("daily_gk_read_${article.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = "Read full news",
                                tint = palette.accent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(article.toShareableText()))
                            onNotify(if (isBn) "GK কার্ড কপি হয়েছে!" else "Copied GK card!")
                        },
                        modifier = Modifier.testTag("daily_gk_copy_${article.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            runCatching {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, article.toShareableText())
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Daily GK"))
                            }
                        },
                        modifier = Modifier.testTag("daily_gk_share_${article.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyGkQuizDayCard(
    archive: DailyGkDayArchive,
    isToday: Boolean,
    isBn: Boolean,
    onStartQuiz: () -> Unit,
    onAddToBanks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrackPalette.current
    val highlight = if (isToday) GkEmerald else palette.accent

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        borderColor = highlight.copy(alpha = if (isToday) 0.62f else 0.35f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = highlight.copy(alpha = if (palette.isDark) 0.20f else 0.14f),
                    border = BorderStroke(1.dp, highlight.copy(alpha = 0.50f)),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = highlight,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isToday) {
                                if (isBn) "আজকের ডেইলি কুইজ" else "Today's Daily Quiz"
                            } else {
                                if (isBn) "কুইজ আর্কাইভ • ${archive.dateKey}" else "Quiz • ${archive.dateKey}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isToday) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = GkEmerald.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = if (isBn) "লাইভ" else "LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = GkEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (isBn) {
                            "${archive.quizQuestions.size}টি বাংলা MCQ • ওয়ান-ক্লিক লক-ইন, টাইমার ও ব্যাখ্যাসহ"
                        } else {
                            "${archive.quizQuestions.size} Bangla MCQs • One-Click Lock-In, timer & explanations"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Preview first question
            archive.quizQuestions.firstOrNull()?.let { first ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (palette.isDark) Color.White.copy(alpha = 0.05f) else Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Q1: ${first.questionBn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Button(
                onClick = onStartQuiz,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = highlight,
                    contentColor = Color(0xFF061612)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("start_daily_gk_quiz_${archive.dateKey}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBn) "কুইজ শুরু করুন" else "Start Daily Quiz",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onAddToBanks,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, (if (archive.quizAddedToBank) GkEmerald else palette.accent).copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_daily_gk_quiz_bank_${archive.dateKey}")
            ) {
                Icon(
                    imageVector = if (archive.quizAddedToBank) Icons.Rounded.CheckCircle else Icons.Rounded.PlaylistAdd,
                    contentDescription = null,
                    tint = if (archive.quizAddedToBank) GkEmerald else palette.accent,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (archive.quizAddedToBank) {
                        if (isBn) "BCS/Bank প্রশ্নব্যাংকে যুক্ত হয়েছে ✓" else "Added to BCS/Bank Question Bank ✓"
                    } else {
                        if (isBn) "BCS/Bank প্রশ্নব্যাংকে যুক্ত করুন" else "Add to BCS/Bank Question Bank"
                    },
                    color = if (archive.quizAddedToBank) GkEmerald else palette.accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
