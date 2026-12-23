package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BcsRegistry
import com.example.data.UiStrings
import com.example.model.ActiveExamSession
import com.example.ui.components.AmbientTrackBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.formatDuration
import com.example.ui.components.optionLetter
import com.example.ui.theme.LocalTrackPalette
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
    BackHandler { onToggleSubmitConfirm(true) }

    val palette = LocalTrackPalette.current
    val isNoTimer = session.config.noTimer
    val remSec = session.remainingSeconds
    val totalTimerSec = (session.config.timerMinutes * 60).coerceAtLeast(1)
    val timerFraction = if (isNoTimer) 1f else (remSec.toFloat() / totalTimerSec.toFloat()).coerceIn(0f, 1f)
    val isCritical = !isNoTimer && remSec < 60
    val isWarning = !isNoTimer && remSec in 60..299

    val timerBg by animateColorAsState(
        targetValue = when {
            isNoTimer -> if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)
            isCritical -> WrongCrimson
            isWarning -> WarningAmber
            else -> palette.heroStart
        },
        animationSpec = tween(320),
        label = "timerBg"
    )
    val timerFg = if (isNoTimer) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
    val timerRingColor = when {
        isNoTimer -> palette.accent
        isCritical -> Color.White
        isWarning -> Color(0xFF0A1220)
        else -> palette.accent
    }

    val pulseTransition = rememberInfiniteTransition(label = "timerPulse")
    val criticalPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isCritical) 1.06f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "criticalScale"
    )

    AmbientTrackBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Glass Top Exam Bar
            Surface(
                color = palette.dockSurface.copy(alpha = if (palette.isDark) 0.86f else 0.92f),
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
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        // Live Urgency Timer Pill with Circular Ring
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = timerBg,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isCritical -> Color.White.copy(alpha = 0.55f)
                                    isWarning -> Color.White.copy(alpha = 0.3f)
                                    else -> palette.accent.copy(alpha = 0.55f)
                                }
                            ),
                            modifier = Modifier
                                .graphicsLayer {
                                    val s = if (isCritical) criticalPulse else 1f
                                    scaleX = s
                                    scaleY = s
                                }
                                .testTag("exam_timer_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokePx = 2.dp.toPx()
                                        val inset = strokePx / 2f
                                        drawArc(
                                            color = timerFg.copy(alpha = 0.25f),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = Size(size.width - strokePx, size.height - strokePx),
                                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = timerRingColor,
                                            startAngle = -90f,
                                            sweepAngle = 360f * timerFraction,
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = Size(size.width - strokePx, size.height - strokePx),
                                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = timerFg,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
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
                        color = palette.accent,
                        trackColor = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)
                    )
                }
            }

            // Sliding Question Area (60fps Horizontal Slide on Next/Prev/Jump)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = session.currentIndex,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        val slideIn = slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { w ->
                            if (forward) w / 4 else -w / 4
                        } + fadeIn(tween(220))
                        val slideOut = slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { w ->
                            if (forward) -w / 4 else w / 4
                        } + fadeOut(tween(160))
                        slideIn togetherWith slideOut
                    },
                    label = "questionSlide"
                ) { qIndex ->
                    val current = session.questions.getOrNull(qIndex) ?: return@AnimatedContent
                    val act = BcsRegistry.findUnitAnywhere(current.question.actId)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Act & Topic Badges
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.heroStart,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = act?.shortCode ?: "LAW",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.accentSoft
                            ) {
                                Text(
                                    text = if (strings.isBn) current.question.topicBn else current.question.topicEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Glass Question Card
                        GlassCard(
                            shape = RoundedCornerShape(22.dp),
                            borderColor = palette.accent.copy(alpha = 0.30f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (strings.isBn) current.question.questionBn else current.question.questionEn,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(20.dp)
                            )
                        }

                        // One-Click Lock Warning Strip
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (current.isLocked) palette.accentSoft
                            else if (palette.isDark) Color.White.copy(alpha = 0.05f)
                            else Color(0xFFF1F5F9),
                            border = if (current.isLocked) BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (current.isLocked) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (current.isLocked) {
                                        if (strings.isBn) "উত্তর লক করা হয়েছে — পরিবর্তন করা যাবে না।"
                                        else "Answer locked — cannot be changed or undone."
                                    } else strings.lockNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (current.isLocked) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // 4 Shuffled Options with Dramatic One-Click Lock-In Animation
                        val optionsList = if (strings.isBn) current.question.optionsBn else current.question.optionsEn
                        current.optionOrder.forEachIndexed { displayPos, origIdx ->
                            val optionText = optionsList.getOrElse(origIdx) { "" }
                            val isSelectedAndLocked = current.lockedDisplayIndex == displayPos
                            val isDisabledOther = current.isLocked && !isSelectedAndLocked

                            val optAlpha by animateFloatAsState(
                                targetValue = if (isDisabledOther) 0.42f else 1f,
                                animationSpec = tween(260),
                                label = "optAlpha_${qIndex}_$displayPos"
                            )
                            val optScale by animateFloatAsState(
                                targetValue = if (isSelectedAndLocked) 1.015f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "optScale_${qIndex}_$displayPos"
                            )
                            val cardColor by animateColorAsState(
                                targetValue = if (isSelectedAndLocked) palette.heroStart else palette.glassSurface,
                                animationSpec = tween(240),
                                label = "optBg_${qIndex}_$displayPos"
                            )
                            val contentColor by animateColorAsState(
                                targetValue = if (isSelectedAndLocked) Color.White else MaterialTheme.colorScheme.onSurface,
                                animationSpec = tween(220),
                                label = "optFg_${qIndex}_$displayPos"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = when {
                                    isSelectedAndLocked -> palette.accent
                                    palette.isDark -> Color(0x22FFFFFF)
                                    else -> Color(0xFFDDE4EE)
                                },
                                animationSpec = tween(240),
                                label = "optBorder_${qIndex}_$displayPos"
                            )

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = cardColor,
                                border = BorderStroke(if (isSelectedAndLocked) 2.dp else 1.dp, borderColor),
                                shadowElevation = if (isSelectedAndLocked) 8.dp else if (palette.isDark) 0.dp else 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        alpha = optAlpha
                                        scaleX = optScale
                                        scaleY = optScale
                                    }
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !current.isLocked) {
                                        onLockOption(qIndex, displayPos)
                                    }
                                    .testTag("exam_option_$displayPos")
                            ) {
                                Box {
                                    if (isSelectedAndLocked) {
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(
                                                            palette.accent.copy(alpha = 0.22f),
                                                            Color.Transparent
                                                        )
                                                    )
                                                )
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 15.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelectedAndLocked) palette.accent
                                                    else if (palette.isDark) Color.White.copy(alpha = 0.08f)
                                                    else Color(0xFFF1F5F9)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = optionLetter(displayPos, strings.isBn),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelectedAndLocked) Color(0xFF0A1220)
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
                                        AnimatedVisibility(
                                            visible = isSelectedAndLocked,
                                            enter = scaleIn(
                                                spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
                                            ) + fadeIn(tween(180))
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Surface(
                                                    shape = CircleShape,
                                                    color = palette.accent.copy(alpha = 0.22f),
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Lock,
                                                            contentDescription = strings.optionLocked,
                                                            tint = palette.accent,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            // Bottom Glass Navigation Action Bar
            Surface(
                color = palette.dockSurface.copy(alpha = if (palette.isDark) 0.90f else 0.95f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                    HorizontalDivider(
                        color = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)
                    )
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
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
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
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = Color(0xFF0A1220)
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
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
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
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    NavLegendDot(color = palette.heroStart, label = "${strings.answered} (${session.answeredCount})")
                    NavLegendDot(color = MaterialTheme.colorScheme.surfaceVariant, label = "${strings.unanswered} (${session.unansweredCount})")
                    NavLegendDot(color = palette.accent, label = strings.currentQ)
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
                        val bg = if (qInst.isLocked) palette.heroStart else MaterialTheme.colorScheme.surfaceVariant
                        val fg = if (qInst.isLocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = if (isCurrent) BorderStroke(2.5.dp, palette.accent) else null,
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
                        containerColor = palette.accent,
                        contentColor = Color(0xFF0A1220)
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
