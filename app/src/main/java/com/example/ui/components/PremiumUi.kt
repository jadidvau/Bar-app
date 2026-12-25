package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UiStrings
import com.example.model.AppTab
import com.example.model.PerformanceMode
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.LocalTrackPalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

val LocalPerformanceMode = compositionLocalOf { PerformanceMode.AUTO }

const val DEVELOPER_PORTFOLIO_URL = "https://jadidmollikiub.netlify.app/"

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

/**
 * Tactile spring scale press feedback reminiscent of iOS / Linear / Duolingo controls.
 */
fun Modifier.springBounce(pressed: Boolean, pressedScale: Float = 0.96f): Modifier = composed {
    val perfMode = LocalPerformanceMode.current
    if (perfMode == PerformanceMode.BATTERY_SAVER) {
        return@composed this
    }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "springBounce"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Ambient radial gradient blobs behind the app content that cross-fade smoothly with the active track.
 */
@Composable
fun AmbientTrackBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTrackPalette.current
    val perfMode = LocalPerformanceMode.current
    val drift: Float = if (perfMode == PerformanceMode.BATTERY_SAVER) {
        0.35f
    } else {
        val infinite = rememberInfiniteTransition(label = "ambientBreath")
        val animated by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (perfMode == PerformanceMode.ULTRA_SMOOTH) 6000 else 8000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambientDrift"
        )
        animated
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val blobAlpha = if (palette.isDark) 0.22f else 0.14f
            val secondaryAlpha = if (palette.isDark) 0.14f else 0.08f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accent.copy(alpha = blobAlpha), Color.Transparent),
                    center = Offset(w * (0.85f - 0.08f * drift), h * (0.08f + 0.04f * drift)),
                    radius = w * 0.85f
                ),
                center = Offset(w * (0.85f - 0.08f * drift), h * (0.08f + 0.04f * drift)),
                radius = w * 0.85f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.secondaryGlow.copy(alpha = secondaryAlpha), Color.Transparent),
                    center = Offset(w * (0.12f + 0.06f * drift), h * (0.28f - 0.05f * drift)),
                    radius = w * 0.75f
                ),
                center = Offset(w * (0.12f + 0.06f * drift), h * (0.28f - 0.05f * drift)),
                radius = w * 0.75f
            )
            if (palette.isDark) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.accent.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.92f),
                        radius = w * 0.7f
                    ),
                    center = Offset(w * 0.5f, h * 0.92f),
                    radius = w * 0.7f
                )
            }
        }
        content()
    }
}

/**
 * Animated Executive Glassmorphism Card with optional tactile spring press.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTrackPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val strokeColor = borderColor ?: if (palette.isDark) Color(0x18FFFFFF) else Color(0xFFE2E8F0)

    Surface(
        shape = shape,
        color = palette.glassSurface,
        border = BorderStroke(1.dp, strokeColor),
        shadowElevation = if (palette.isDark) 0.dp else 4.dp,
        modifier = modifier
            .then(if (onClick != null) Modifier.springBounce(pressed, 0.975f) else Modifier)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = androidx.compose.material3.ripple(color = palette.accent),
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        Box(
            modifier = Modifier.background(
                if (palette.isDark) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.055f),
                            Color.Transparent
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            palette.glassSurface
                        )
                    )
                }
            ),
            content = content
        )
    }
}

/**
 * Smooth animated count-up metric number.
 */
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    suffix: String = "",
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animatable = remember { Animatable(0f) }
    LaunchedEffect(targetValue) {
        animatable.animateTo(
            targetValue = targetValue.toFloat(),
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
    }
    Text(
        text = "${animatable.value.toInt()}$suffix",
        style = style,
        color = color,
        maxLines = 1,
        modifier = modifier
    )
}

/**
 * Circular animated progress ring for Act/Subject mastery cards & Results score gauge.
 */
@Composable
fun CircularProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    strokeWidth: Dp = 5.dp,
    trackColor: Color? = null,
    indicatorColor: Color? = null,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val palette = LocalTrackPalette.current
    val anim = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        anim.animateTo(
            targetValue = progress.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
        )
    }
    val resolvedTrack = trackColor ?: if (palette.isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0)
    val resolvedInd = indicatorColor ?: palette.accent

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = resolvedTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(resolvedInd, resolvedInd.copy(alpha = 0.72f), resolvedInd)
                ),
                startAngle = -90f,
                sweepAngle = 360f * anim.value,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        centerContent()
    }
}

/**
 * Floating diagonal shimmer strip for hero CTA buttons and AI generation loading state.
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    baseColor: Color = Color.White.copy(alpha = 0.06f),
    highlightColor: Color = Color.White.copy(alpha = 0.22f),
    durationMs: Int = 1500
) {
    val infinite = rememberInfiniteTransition(label = "shimmer")
    val shift by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerShift"
    )
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(baseColor, highlightColor, baseColor),
                start = Offset(shift * 400f, 0f),
                end = Offset(shift * 400f + 260f, 220f)
            )
        )
    )
}

/**
 * Sleek animated shimmer card shown while Gemini generates fresh MCQs.
 */
@Composable
fun AiShimmerLoadingCard(
    statusText: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrackPalette.current
    GlassCard(
        borderColor = palette.accent.copy(alpha = 0.6f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ShimmerBox(
                baseColor = Color.Transparent,
                highlightColor = palette.accent.copy(alpha = 0.18f),
                durationMs = 1400,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.accentSoft,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = statusText.ifBlank { "Generating fresh MCQs..." },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                ShimmerBox(
                    baseColor = palette.accent.copy(alpha = 0.10f),
                    highlightColor = palette.accent.copy(alpha = 0.30f),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                ShimmerBox(
                    baseColor = palette.accent.copy(alpha = 0.08f),
                    highlightColor = palette.accent.copy(alpha = 0.24f),
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
            }
        }
    }
}

/**
 * Floating frosted-glass pill bottom dock with animated sliding active pill indicator.
 */
@Composable
fun FloatingGlassBottomDock(
    currentTab: AppTab,
    strings: UiStrings,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrackPalette.current
    val items = listOf(
        Triple(AppTab.HOME, strings.navHome, Icons.Rounded.Home to Icons.Outlined.Home),
        Triple(AppTab.BANK, strings.navBank, Icons.Rounded.MenuBook to Icons.Outlined.MenuBook),
        Triple(AppTab.EXAMS, strings.navExams, Icons.Rounded.Quiz to Icons.Outlined.Quiz),
        Triple(AppTab.HISTORY, strings.navHistory, Icons.Rounded.History to Icons.Outlined.History),
        Triple(AppTab.ABOUT, strings.navAbout, Icons.Rounded.Person to Icons.Outlined.Person)
    )
    val selectedIndex = items.indexOfFirst { it.first == currentTab }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = palette.dockSurface,
            border = BorderStroke(
                1.dp,
                if (palette.isDark) palette.accent.copy(alpha = 0.28f) else Color(0xFFDDE4EE)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .shadow(
                    elevation = if (palette.isDark) 18.dp else 14.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = palette.accent.copy(alpha = 0.25f),
                    spotColor = if (palette.isDark) Color.Black else palette.accent.copy(alpha = 0.18f)
                )
                .height(66.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabWidth = maxWidth / items.size
                val pillOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "bottomNavPill"
                )

                // Sliding active pill
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = if (palette.isDark) 0.26f else 0.20f),
                                    palette.accent.copy(alpha = if (palette.isDark) 0.12f else 0.10f)
                                )
                            )
                        )
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    items.forEach { (tab, label, icons) ->
                        val selected = currentTab == tab
                        val tint by animateColorAsState(
                            targetValue = if (selected) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(220),
                            label = "dockTint_${tab.name}"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.08f else 0.94f,
                            animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
                            label = "dockScale_${tab.name}"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onSelectTab(tab) }
                                )
                                .testTag("nav_${tab.name.lowercase()}"),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (selected) icons.first else icons.second,
                                contentDescription = label,
                                tint = tint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clickable glass button opening Developer Portfolio externally.
 */
@Composable
fun PortfolioLinkButton(
    strings: UiStrings,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalTrackPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.accentSoft,
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
        modifier = modifier
            .height(48.dp)
            .springBounce(pressed, 0.96f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = palette.accent)
            ) { openExternalUrl(context, DEVELOPER_PORTFOLIO_URL) }
            .testTag("developer_portfolio_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (strings.isBn) "ডেভেলপার পোর্টফোলিও ভিজিট করুন" else "Visit Developer Portfolio",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = "Open portfolio website",
                tint = palette.accent,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Celebratory confetti burst overlay rendered on Canvas when scoring 70% or higher.
 */
@Composable
fun ConfettiBurstOverlay(
    trigger: Boolean,
    modifier: Modifier = Modifier
) {
    if (!trigger) return
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val rng = Random(42)
        val colors = listOf(
            Color(0xFFE5B85B),
            Color(0xFF10B981),
            Color(0xFF38BDF8),
            Color(0xFFF472B6),
            Color(0xFFA78BFA),
            Color(0xFFFBBF24)
        )
        List(56) { i ->
            val angle = rng.nextFloat() * PI.toFloat() * 2f
            val speed = 0.25f + rng.nextFloat() * 0.75f
            ConfettiParticle(
                angle = angle,
                speed = speed,
                size = 6f + rng.nextFloat() * 8f,
                color = colors[i % colors.size],
                spin = (rng.nextFloat() - 0.5f) * 540f,
                startX = 0.5f + (rng.nextFloat() - 0.5f) * 0.2f
            )
        }
    }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val alpha = (1f - p * p).coerceIn(0f, 1f)
        particles.forEach { pt ->
            val originX = w * pt.startX
            val originY = h * 0.24f
            val vx = cos(pt.angle) * pt.speed * w * 0.55f
            val vy = sin(pt.angle) * pt.speed * h * 0.30f - h * 0.14f
            val x = originX + vx * p
            val y = originY + vy * p + h * 0.52f * p * p
            rotate(degrees = pt.spin * p, pivot = Offset(x, y)) {
                drawRect(
                    color = pt.color.copy(alpha = alpha),
                    topLeft = Offset(x - pt.size / 2f, y - pt.size / 2f),
                    size = Size(pt.size, pt.size * 0.62f)
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val angle: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val spin: Float,
    val startX: Float
)

/**
 * Quick ~0.85s flagship branded splash overlay shown on initial launch.
 */
@Composable
fun BrandedSplashOverlay(
    visible: Boolean,
    strings: UiStrings,
    onFinished: () -> Unit
) {
    val palette = LocalTrackPalette.current
    LaunchedEffect(Unit) {
        delay(850L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + scaleIn(tween(380), initialScale = 0.94f),
        exit = fadeOut(tween(360)) + scaleOut(tween(360), targetScale = 1.04f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A1426), Color(0xFF070B14))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.accent.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.44f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width / 2f, size.height * 0.44f),
                    radius = size.width * 0.65f
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(32.dp)
            ) {
                AppLogo(
                    size = 92.dp,
                    animatedGlow = true,
                    useRasterHighDetail = true
                )
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.appSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE5B85B),
                    textAlign = TextAlign.Center
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${strings.developerLabel}: ${strings.developerName}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = strings.institutionName,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE5B85B).copy(alpha = 0.85f)
                )
            }
        }
    }
}
