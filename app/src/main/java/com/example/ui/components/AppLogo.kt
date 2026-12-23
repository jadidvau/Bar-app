package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Sovereign Crest luxury emblem — matte deep obsidian-navy squircle with double-line brushed
 * royal gold shield, central pillar, balanced scales of justice, and five-point sovereign star.
 */
@Composable
fun AppLogo(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    animatedGlow: Boolean = true,
    useRasterHighDetail: Boolean = false
) {
    val cornerRadius = size * 0.27f
    val borderAlpha = if (animatedGlow) {
        val infinite = rememberInfiniteTransition(label = "logoGlow")
        val pulse by infinite.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.92f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "logoGlowAlpha"
        )
        pulse
    } else 0.7f

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = Color(0xFF060A14),
        border = BorderStroke(
            width = if (size >= 72.dp) 1.5.dp else 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF5D88A).copy(alpha = borderAlpha),
                    Color(0xFFE5B85B).copy(alpha = borderAlpha * 0.65f),
                    Color(0xFFF5D88A).copy(alpha = borderAlpha * 0.9f)
                )
            )
        ),
        shadowElevation = if (size >= 64.dp) 12.dp else 4.dp,
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF13203A),
                            Color(0xFF0B1326),
                            Color(0xFF060A14)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (useRasterHighDetail) {
                Image(
                    painter = painterResource(id = R.drawable.ic_sovereign_crest_png),
                    contentDescription = "Sovereign Crest Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(cornerRadius))
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_sovereign_crest),
                    contentDescription = "Sovereign Crest Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(size * 0.04f)
                )
            }
        }
    }
}
