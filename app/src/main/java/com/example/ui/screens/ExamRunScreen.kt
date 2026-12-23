package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.ActiveExamSession
import com.example.ui.components.formatDuration
import com.example.ui.components.optionLetter
import com.example.ui.theme.BrassGold
import com.example.ui.theme.LegalNavy
import com.example.ui.theme.LegalNavyDark
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WrongCrimson

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamRunScreen(
    session: ActiveExamSession,
    strings: UiStrings,
    showNavigator: Boolean,
    showSubmitConfirm: Boolean,
    onLockOption: (Int, Int) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onToggleNavigator: (Boolean) -> Unit,
    onToggleSubmitConfirm: (Boolean) -> Unit,
    onConfirmSubmit: () -> Unit
) {
    // Intercept hardware back to prompt submission instead of accidentally losing progress
    BackHandler {
        onToggleSubmitConfirm(true)
    }

    val current = session.questions.getOrNull(session.currentIndex) ?: return
    val act = BcsRegistry.findUnitAnywhere(current.question.actId)
    val isNoTimer = session.config.noTimer
    val remSec = session.remainingSeconds
    val timerBg by animateColorAsState(
        targetValue = when {
            isNoTimer -> MaterialTheme.colorScheme.surfaceVariant
            remSec < 60 -> WrongCrimson
            remSec < 300 -> WarningAmber
            else -> LegalNavy
        },
        label = "timerBg"
    )
    val timerFg = if (isNoTimer) MaterialTheme.colorScheme.onSurfaceVariant else Color.White

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky Top Exam Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onToggleSubmitConfirm(true) },
                        modifier = Modifier.testTag("exam_exit_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Q ${session.currentIndex + 1} / ${session.questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (strings.isBn) session.titleBn else session.titleEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    // Live Timer Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = timerBg,
                        modifier = Modifier.testTag("exam_timer_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = timerFg,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isNoTimer) formatDuration(session.elapsedSeconds) else formatDuration(remSec),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = timerFg
                            )
                        }
                    }
                    IconButton(
                        onClick = { onToggleNavigator(true) },
                        modifier = Modifier.testTag("exam_navigator_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = strings.navigatorTitle
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (session.answeredCount.toFloat() / session.questions.size.coerceAtLeast(1)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = BrassGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // Question Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Act & Topic Badge
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = act?.shortCode ?: "LAW",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = if (strings.isBn) current.question.topicBn else current.question.topicEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Question Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (strings.isBn) current.question.questionBn else current.question.questionEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(18.dp)
                    )
                }

                // One-Click Lock Warning Strip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (current.isLocked) LegalNavy.copy(alpha = 0.08f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (current.isLocked) BrassGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (current.isLocked) {
                                if (strings.isBn) "উত্তর লক করা হয়েছে — পরিবর্তন করা যাবে না।"
                                else "Answer locked — cannot be changed or undone."
                            } else strings.lockNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 4 Shuffled Options with STRICT One-Click Lock-In
                val optionsList = if (strings.isBn) current.question.optionsBn else current.question.optionsEn
                current.optionOrder.forEachIndexed { displayPos, origIdx ->
                    val optionText = optionsList.getOrElse(origIdx) { "" }
                    val isSelectedAndLocked = current.lockedDisplayIndex == displayPos
                    val isDisabledOther = current.isLocked && !isSelectedAndLocked

                    val cardColor = when {
                        isSelectedAndLocked -> LegalNavy
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val contentColor = when {
                        isSelectedAndLocked -> Color.White
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    val border = when {
                        isSelectedAndLocked -> BorderStroke(2.dp, BrassGold)
                        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cardColor,
                        border = border,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (isDisabledOther) 0.45f else 1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !current.isLocked) {
                                onLockOption(session.currentIndex, displayPos)
                            }
                            .testTag("exam_option_$displayPos")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelectedAndLocked) BrassGold
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = optionLetter(displayPos, strings.isBn),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelectedAndLocked) LegalNavyDark
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = contentColor,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelectedAndLocked) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = strings.optionLocked,
                                    tint = BrassGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Navigation Action Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPrev,
                        enabled = session.currentIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("exam_prev_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.previous)
                    }
                    Button(
                        onClick = { onToggleSubmitConfirm(true) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassGold,
                            contentColor = LegalNavyDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("exam_submit_button")
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.submitExam, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onNext,
                        enabled = session.currentIndex < session.questions.lastIndex,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("exam_next_button")
                    ) {
                        Text(strings.next)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    // Question Navigator Sheet
    if (showNavigator) {
        ModalBottomSheet(onDismissRequest = { onToggleNavigator(false) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = strings.navigatorTitle,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    NavLegendDot(color = LegalNavy, label = "${strings.answered} (${session.answeredCount})")
                    NavLegendDot(color = MaterialTheme.colorScheme.surfaceVariant, label = "${strings.unanswered} (${session.unansweredCount})")
                    NavLegendDot(color = BrassGold, label = strings.currentQ)
                }
                Spacer(modifier = Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 52.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(session.questions) { index, qInst ->
                        val isCurrent = index == session.currentIndex
                        val bg = if (qInst.isLocked) LegalNavy else MaterialTheme.colorScheme.surfaceVariant
                        val fg = if (qInst.isLocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = if (isCurrent) BorderStroke(2.5.dp, BrassGold) else null,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onJumpTo(index) }
                                .testTag("nav_q_$index")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Submit Confirmation Dialog
    if (showSubmitConfirm) {
        AlertDialog(
            onDismissRequest = { onToggleSubmitConfirm(false) },
            title = { Text(strings.submitConfirmTitle) },
            text = {
                Text(
                    if (strings.isBn)
                        "মোট প্রশ্ন: ${session.questions.size}\nউত্তরিত (লককৃত): ${session.answeredCount}\nঅনুত্তরিত: ${session.unansweredCount}"
                    else "Total Questions: ${session.questions.size}\nLocked / Answered: ${session.answeredCount}\nUnanswered: ${session.unansweredCount}"
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmSubmit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = LegalNavyDark
                    ),
                    modifier = Modifier.testTag("confirm_submit_exam_button")
                ) {
                    Text(strings.confirmSubmit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { onToggleSubmitConfirm(false) }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun NavLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
