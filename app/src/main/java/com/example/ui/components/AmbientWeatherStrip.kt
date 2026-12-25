package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AmbientWeatherSnapshot
import com.example.data.WeatherConditionKind
import com.example.data.WeatherLocationService
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldChampagne
import com.example.ui.theme.LocalTrackPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Razor-thin, single-line editorial ambient strip at the top of Home:
 * `Fri, 25 Dec • Dhaka • 26°C Clear` (localized cleanly in Bangla mode).
 * Tappable to optionally grant location permission and refresh live weather.
 */
@Composable
fun AmbientWeatherStrip(
    weather: AmbientWeatherSnapshot,
    isLoading: Boolean,
    isBn: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalTrackPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        // Whether granted or denied, WeatherLocationService gracefully resolves location
        onRefresh()
    }

    val dateText = remember(isBn) { WeatherLocationService.formatCompactDate(isBn) }
    val cityText = weather.cityLabel(isBn)
    val tempNumber = if (isBn) {
        WeatherLocationService.toBanglaDigits(weather.temperatureC.toString())
    } else {
        weather.temperatureC.toString()
    }
    val conditionText = weather.conditionLabel(isBn)
    val isDayNow = weather.resolveIsDayNow()

    val inkPrimary = MaterialTheme.colorScheme.onSurface
    val inkMuted = MaterialTheme.colorScheme.onSurfaceVariant
    val dotColor = inkMuted.copy(alpha = 0.45f)
    val brassTint = if (palette.isDark) BrassGoldChampagne else BrassGold

    Box(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interaction,
                indication = null
            ) {
                if (!WeatherLocationService.hasLocationPermission(context)) {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    )
                } else {
                    onRefresh()
                }
            }
            .testTag("home_ambient_weather_strip"),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            shape = CircleShape,
            color = if (palette.isDark) Color(0xFF13161E) else Color(0xFFFFFFFF),
            border = BorderStroke(
                1.dp,
                if (palette.isDark) Color(0x14FFFFFF) else Color(0xFFE6E3DC)
            ),
            shadowElevation = if (palette.isDark) 0.dp else 0.75.dp,
            modifier = Modifier
                .springBounce(pressed, 0.98f)
                .height(32.dp)
                .clip(CircleShape)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.1.sp
                    ),
                    fontWeight = FontWeight.Medium,
                    color = inkPrimary,
                    maxLines = 1,
                    softWrap = false
                )

                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = dotColor
                )

                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = brassTint,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = cityText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    fontWeight = FontWeight.Medium,
                    color = inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )

                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = dotColor
                )

                if (isLoading) {
                    CircularProgressIndicator(
                        strokeWidth = 1.5.dp,
                        color = brassTint,
                        modifier = Modifier.size(12.dp)
                    )
                } else {
                    AnimatedWeatherMicroIcon(
                        kind = weather.kind,
                        isDay = isDayNow,
                        isDarkUi = palette.isDark,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Text(
                    text = "$tempNumber°C $conditionText",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    fontWeight = FontWeight.Medium,
                    color = inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Smooth GPU-composited micro weather glyph:
 * - Clear day: gently rotating sun
 * - Clear night: subtly twinkling crescent moon
 * - Cloud / Partly cloudy / Fog: soft horizontal drift
 * - Rain / Thunder: crisp falling droplet motion
 */
@Composable
private fun AnimatedWeatherMicroIcon(
    kind: WeatherConditionKind,
    isDay: Boolean,
    isDarkUi: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "weatherIconAnim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "weatherPhase"
    )
    val drift by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "weatherDrift"
    )

    val sunColor = if (isDarkUi) Color(0xFFD8B365) else Color(0xFFB0893E)
    val moonColor = if (isDarkUi) Color(0xFFD8B365) else Color(0xFF4C576C)
    val cloudColor = if (isDarkUi) Color(0xFFC5CBD6) else Color(0xFF5A6475)
    val rainColor = if (isDarkUi) Color(0xFF8AA4C8) else Color(0xFF4E6B94)

    Canvas(
        modifier = modifier.graphicsLayer {
            when (kind) {
                WeatherConditionKind.CLOUDY,
                WeatherConditionKind.PARTLY_CLOUDY,
                WeatherConditionKind.FOG -> translationX = drift * 1.4f
                else -> {}
            }
        }
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (kind) {
            WeatherConditionKind.CLEAR -> {
                if (isDay) {
                    val r = w * 0.24f
                    rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
                        for (i in 0 until 8) {
                            val angle = i * (PI / 4.0)
                            val sx = cx + cos(angle).toFloat() * (r + w * 0.11f)
                            val sy = cy + sin(angle).toFloat() * (r + w * 0.11f)
                            val ex = cx + cos(angle).toFloat() * (r + w * 0.22f)
                            val ey = cy + sin(angle).toFloat() * (r + w * 0.22f)
                            drawLine(
                                color = sunColor,
                                start = Offset(sx, sy),
                                end = Offset(ex, ey),
                                strokeWidth = 1.5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    drawCircle(color = sunColor, radius = r, center = Offset(cx, cy))
                } else {
                    val twinkle = 0.72f + 0.28f * ((drift + 1f) / 2f)
                    drawCircle(color = moonColor.copy(alpha = twinkle), radius = w * 0.32f, center = Offset(cx, cy))
                    val cutout = if (isDarkUi) Color(0xFF13161E) else Color.White
                    drawCircle(color = cutout, radius = w * 0.26f, center = Offset(cx + w * 0.14f, cy - h * 0.12f))
                    drawCircle(
                        color = moonColor.copy(alpha = twinkle),
                        radius = w * 0.06f,
                        center = Offset(cx + w * 0.26f, cy - h * 0.24f)
                    )
                }
            }

            WeatherConditionKind.PARTLY_CLOUDY -> {
                if (isDay) {
                    drawCircle(color = sunColor, radius = w * 0.20f, center = Offset(cx - w * 0.14f, cy - h * 0.12f))
                }
                drawRoundRect(
                    color = cloudColor,
                    topLeft = Offset(w * 0.22f, h * 0.42f),
                    size = Size(w * 0.64f, h * 0.34f),
                    cornerRadius = CornerRadius(h * 0.17f, h * 0.17f)
                )
                drawCircle(color = cloudColor, radius = w * 0.19f, center = Offset(w * 0.46f, h * 0.44f))
            }

            WeatherConditionKind.CLOUDY, WeatherConditionKind.FOG -> {
                drawRoundRect(
                    color = cloudColor,
                    topLeft = Offset(w * 0.14f, h * 0.40f),
                    size = Size(w * 0.72f, h * 0.36f),
                    cornerRadius = CornerRadius(h * 0.18f, h * 0.18f)
                )
                drawCircle(color = cloudColor, radius = w * 0.20f, center = Offset(w * 0.40f, h * 0.42f))
                drawCircle(color = cloudColor, radius = w * 0.15f, center = Offset(w * 0.62f, h * 0.46f))
            }

            WeatherConditionKind.RAIN, WeatherConditionKind.THUNDER -> {
                drawRoundRect(
                    color = cloudColor,
                    topLeft = Offset(w * 0.16f, h * 0.22f),
                    size = Size(w * 0.68f, h * 0.34f),
                    cornerRadius = CornerRadius(h * 0.17f, h * 0.17f)
                )
                drawCircle(color = cloudColor, radius = w * 0.18f, center = Offset(w * 0.42f, h * 0.24f))
                val dropShift = (phase * 2f) % 1f
                listOf(0.32f, 0.50f, 0.68f).forEachIndexed { i, rx ->
                    val offsetY = ((dropShift + i * 0.33f) % 1f) * h * 0.24f
                    drawLine(
                        color = rainColor.copy(alpha = 1f - offsetY / (h * 0.28f)),
                        start = Offset(w * rx, h * 0.62f + offsetY),
                        end = Offset(w * (rx - 0.04f), h * 0.76f + offsetY),
                        strokeWidth = 1.6f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherConditionKind.SNOW -> {
                drawCircle(
                    color = cloudColor,
                    radius = w * 0.22f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6f)
                )
            }
        }
    }
}
