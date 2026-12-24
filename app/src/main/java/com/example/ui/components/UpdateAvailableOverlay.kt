package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ApkUpdatePhase
import com.example.data.ApkUpdateProgress
import com.example.data.AppUpdateInfo
import com.example.data.AppVersion
import com.example.ui.theme.LocalTrackPalette
import java.util.Locale

private val EmeraldReady = Color(0xFF10B981)
private val AmberWarn = Color(0xFFF59E0B)
private val ErrorRed = Color(0xFFEF4444)

@Composable
fun UpdateAvailableOverlay(
    updateInfo: AppUpdateInfo?,
    progress: ApkUpdateProgress,
    isBn: Boolean,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onDismiss: () -> Unit,
    onBrowserFallbackAccepted: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalTrackPalette.current

    AnimatedVisibility(
        visible = updateInfo != null,
        enter = fadeIn(tween(220)) + scaleIn(tween(260, easing = FastOutSlowInEasing), initialScale = 0.94f),
        exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.95f)
    ) {
        val info = updateInfo ?: return@AnimatedVisibility
        val isDownloading = progress.isBusy
        val remoteVersionLabel = remember(info.tagName) {
            val cleaned = info.tagName.trim()
            when {
                cleaned.isBlank() || cleaned.equals("latest", ignoreCase = true) -> "Latest"
                cleaned.startsWith("v", ignoreCase = true) -> cleaned
                else -> "v$cleaned"
            }
        }
        val currentVersionLabel = "v${AppVersion.APP_VERSION}"

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.66f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isDownloading,
                    onClick = onDismiss
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                shape = RoundedCornerShape(26.dp),
                borderColor = when (progress.phase) {
                    ApkUpdatePhase.READY, ApkUpdatePhase.INSTALLING -> EmeraldReady.copy(alpha = 0.7f)
                    ApkUpdatePhase.NEEDS_PERMISSION -> AmberWarn.copy(alpha = 0.7f)
                    ApkUpdatePhase.ERROR -> ErrorRed.copy(alpha = 0.65f)
                    else -> palette.accent.copy(alpha = 0.68f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 430.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("update_available_modal")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header with animated icon matching current phase
                    UpdateModalHeader(
                        phase = progress.phase,
                        isBn = isBn,
                        title = info.title,
                        publishedDate = info.publishedAt.take(10),
                        accent = palette.accent,
                        accentSoft = palette.accentSoft
                    )

                    // Version badge: v1.0.x -> v1.0.y
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFEFF4FA),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = currentVersionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.accent.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = remoteVersionLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Dynamic state content with silky AnimatedContent transition
                    AnimatedContent(
                        targetState = progress.phase,
                        transitionSpec = {
                            (fadeIn(tween(200)) + scaleIn(tween(220), initialScale = 0.97f)) togetherWith
                                fadeOut(tween(150))
                        },
                        label = "updateModalPhase"
                    ) { phase ->
                        when (phase) {
                            ApkUpdatePhase.IDLE -> {
                                InitialUpdateContent(
                                    releaseNotes = info.releaseNotes,
                                    isBn = isBn,
                                    isDark = palette.isDark,
                                    accent = palette.accent,
                                    onStartDownload = onStartDownload,
                                    onDismiss = onDismiss
                                )
                            }

                            ApkUpdatePhase.CONNECTING, ApkUpdatePhase.DOWNLOADING -> {
                                DownloadingUpdateContent(
                                    progress = progress,
                                    isBn = isBn,
                                    isDark = palette.isDark,
                                    accent = palette.accent,
                                    onCancel = onCancelDownload
                                )
                            }

                            ApkUpdatePhase.READY,
                            ApkUpdatePhase.NEEDS_PERMISSION,
                            ApkUpdatePhase.INSTALLING -> {
                                ReadyToInstallContent(
                                    progress = progress,
                                    isBn = isBn,
                                    isDark = palette.isDark,
                                    accent = palette.accent,
                                    onInstallNow = onInstallNow,
                                    onDismiss = onDismiss
                                )
                            }

                            ApkUpdatePhase.ERROR, ApkUpdatePhase.CANCELLED -> {
                                ErrorOrCancelledContent(
                                    progress = progress,
                                    isBn = isBn,
                                    isDark = palette.isDark,
                                    accent = palette.accent,
                                    onRetry = onStartDownload,
                                    onBrowserDownload = {
                                        openExternalUrl(context, info.downloadUrl)
                                        onBrowserFallbackAccepted()
                                    },
                                    onDismiss = onDismiss
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateModalHeader(
    phase: ApkUpdatePhase,
    isBn: Boolean,
    title: String,
    publishedDate: String,
    accent: Color,
    accentSoft: Color
) {
    val infinite = rememberInfiniteTransition(label = "updateIconAnim")
    val bounceY by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "downloadBounce"
    )

    val (iconTint, badgeBg, headingText) = when (phase) {
        ApkUpdatePhase.CONNECTING, ApkUpdatePhase.DOWNLOADING -> Triple(
            accent,
            accentSoft,
            if (isBn) "আপডেট ডাউনলোড হচ্ছে..." else "Downloading Update..."
        )
        ApkUpdatePhase.READY, ApkUpdatePhase.INSTALLING -> Triple(
            EmeraldReady,
            EmeraldReady.copy(alpha = 0.16f),
            if (isBn) "ডাউনলোড সম্পন্ন ✓" else "Download Complete ✓"
        )
        ApkUpdatePhase.NEEDS_PERMISSION -> Triple(
            AmberWarn,
            AmberWarn.copy(alpha = 0.16f),
            if (isBn) "অনুমতি প্রয়োজন" else "Permission Needed"
        )
        ApkUpdatePhase.ERROR -> Triple(
            ErrorRed,
            ErrorRed.copy(alpha = 0.16f),
            if (isBn) "ডাউনলোড ব্যর্থ হয়েছে" else "Download Failed"
        )
        ApkUpdatePhase.CANCELLED -> Triple(
            accent,
            accentSoft,
            if (isBn) "ডাউনলোড বাতিল হয়েছে" else "Download Cancelled"
        )
        ApkUpdatePhase.IDLE -> Triple(
            accent,
            accentSoft,
            if (isBn) "নতুন আপডেট পাওয়া গেছে" else "New Update Available"
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = badgeBg,
            border = BorderStroke(1.dp, iconTint.copy(alpha = 0.35f)),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                val icon = when (phase) {
                    ApkUpdatePhase.CONNECTING, ApkUpdatePhase.DOWNLOADING -> Icons.Rounded.Download
                    ApkUpdatePhase.READY, ApkUpdatePhase.INSTALLING -> Icons.Rounded.CheckCircle
                    ApkUpdatePhase.NEEDS_PERMISSION -> Icons.Rounded.Security
                    ApkUpdatePhase.ERROR -> Icons.Rounded.ErrorOutline
                    else -> Icons.Rounded.SystemUpdate
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .size(25.dp)
                        .graphicsLayer {
                            if (phase == ApkUpdatePhase.CONNECTING || phase == ApkUpdatePhase.DOWNLOADING) {
                                translationY = bounceY.dp.toPx()
                            }
                        }
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = headingText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOf(title, publishedDate)
                    .filter { it.isNotBlank() }
                    .joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = iconTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InitialUpdateContent(
    releaseNotes: String,
    isBn: Boolean,
    isDark: Boolean,
    accent: Color,
    onStartDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) Color.White.copy(alpha = 0.05f) else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp, max = 180.dp)
        ) {
            Text(
                text = releaseNotes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .height(48.dp)
                    .testTag("update_later_button")
            ) {
                Text(if (isBn) "পরে" else "Later")
            }
            Button(
                onClick = onStartDownload,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF0A1220)
                ),
                modifier = Modifier
                    .weight(1.45f)
                    .height(48.dp)
                    .shadow(10.dp, RoundedCornerShape(12.dp), ambientColor = accent, spotColor = accent)
                    .testTag("update_now_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBn) "ডাউনলোড ও ইনস্টল" else "Download & Install",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DownloadingUpdateContent(
    progress: ApkUpdateProgress,
    isBn: Boolean,
    isDark: Boolean,
    accent: Color,
    onCancel: () -> Unit
) {
    val hasKnownTotal = progress.totalBytes > 0L
    val rawFraction = if (hasKnownTotal) {
        (progress.downloadedBytes.toFloat() / progress.totalBytes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "apkProgressFraction"
    )
    val infinite = rememberInfiniteTransition(label = "progressShimmer")
    val shimmerShift by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isDark) Color.White.copy(alpha = 0.05f) else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (progress.phase == ApkUpdatePhase.CONNECTING) {
                            if (isBn) "সার্ভারের সাথে সংযোগ হচ্ছে..." else "Connecting to server..."
                        } else if (hasKnownTotal) {
                            "${formatMegabytes(progress.downloadedBytes)} / ${formatMegabytes(progress.totalBytes)} MB"
                        } else {
                            "${formatMegabytes(progress.downloadedBytes)} MB " +
                                if (isBn) "ডাউনলোড হয়েছে" else "downloaded"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (hasKnownTotal) "${progress.percent}%" else "•••",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }

                // GPU-accelerated progress bar with smooth shimmer sweep
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color.White.copy(alpha = 0.11f) else Color(0xFFDDE5EF))
                ) {
                    if (hasKnownTotal) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedFraction.coerceAtLeast(0.02f))
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            accent.copy(alpha = 0.85f),
                                            accent,
                                            Color(0xFFFFE58F)
                                        )
                                    )
                                )
                        ) {
                            // Subtle sheen sweep across filled portion
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationX = size.width * (shimmerShift - 0.5f)
                                    }
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.35f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }
                    } else {
                        // Indeterminate sleek gliding bar when server omits Content-Length
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.36f)
                                .graphicsLayer {
                                    translationX = size.width * (shimmerShift * 2.1f)
                                }
                                .clip(CircleShape)
                                .background(accent)
                        )
                    }
                }

                Text(
                    text = if (isBn) {
                        "ডাউনলোড শেষ হলে স্বয়ংক্রিয়ভাবে অ্যান্ড্রয়েড ইনস্টলার চালু হবে।"
                    } else {
                        "Android installer will launch automatically at 100%."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedButton(
            onClick = onCancel,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("update_cancel_button")
        ) {
            Text(
                text = if (isBn) "ডাউনলোড বাতিল করুন" else "Cancel",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ReadyToInstallContent(
    progress: ApkUpdateProgress,
    isBn: Boolean,
    isDark: Boolean,
    accent: Color,
    onInstallNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val needsPermission = progress.phase == ApkUpdatePhase.NEEDS_PERMISSION
    val highlight = if (needsPermission) AmberWarn else EmeraldReady

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = highlight.copy(alpha = if (isDark) 0.13f else 0.10f),
            border = BorderStroke(1.dp, highlight.copy(alpha = 0.38f)),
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
                    imageVector = if (needsPermission) Icons.Rounded.Security else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = highlight,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (needsPermission) {
                            if (isBn) {
                                "'Install unknown apps' চালু করুন, তারপর Install Update ট্যাপ করুন।"
                            } else {
                                progress.statusMessage
                                    ?: "Allow 'Install unknown apps', then tap Install Update."
                            }
                        } else if (progress.phase == ApkUpdatePhase.INSTALLING) {
                            if (isBn) {
                                "ইনস্টলার খোলা হয়েছে — আবার খুলতে নিচের বাটনে ট্যাপ করুন।"
                            } else {
                                "Installer opened — tap below if it didn't appear."
                            }
                        } else {
                            if (isBn) {
                                "APK ডাউনলোড সম্পন্ন হয়েছে। আপনার ডেটা সুরক্ষিত থাকবে।"
                            } else {
                                "APK ready (${formatMegabytes(progress.downloadedBytes)} MB). Your data stays intact."
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Button(
            onClick = onInstallNow,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (needsPermission) accent else EmeraldReady,
                contentColor = Color(0xFF061612)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .shadow(
                    12.dp,
                    RoundedCornerShape(12.dp),
                    ambientColor = highlight,
                    spotColor = highlight
                )
                .testTag("update_install_now_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.InstallMobile,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isBn) "এখনই আপডেট ইনস্টল করুন" else "Install Update Now",
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .height(48.dp)
                .testTag("update_ready_later_button")
        ) {
            Text(
                text = if (isBn) "পরে ইনস্টল করব" else "Later",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorOrCancelledContent(
    progress: ApkUpdateProgress,
    isBn: Boolean,
    isDark: Boolean,
    accent: Color,
    onRetry: () -> Unit,
    onBrowserDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    val isError = progress.phase == ApkUpdatePhase.ERROR
    val tint = if (isError) ErrorRed else accent

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = tint.copy(alpha = if (isDark) 0.12f else 0.08f),
            border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = progress.statusMessage ?: if (isError) {
                    if (isBn) "APK ডাউনলোড করা যায়নি। পুনরায় চেষ্টা করুন বা ব্রাউজার থেকে ডাউনলোড করুন।"
                    else "Could not download the APK. Retry or download via browser."
                } else {
                    if (isBn) "ডাউনলোড বাতিল করা হয়েছে।" else "Download cancelled."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .height(48.dp)
                    .testTag("update_error_later_button")
            ) {
                Text(if (isBn) "পরে" else "Later")
            }
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF0A1220)
                ),
                modifier = Modifier
                    .weight(1.35f)
                    .height(48.dp)
                    .testTag("update_retry_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBn) "পুনরায় চেষ্টা করুন" else "Retry Download",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        TextButton(
            onClick = onBrowserDownload,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .height(48.dp)
                .testTag("update_browser_fallback_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInBrowser,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isBn) "ব্রাউজার দিয়ে ডাউনলোড করুন" else "Download via Browser",
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatMegabytes(bytes: Long): String {
    val mb = bytes.coerceAtLeast(0L).toDouble() / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f", mb)
}
