package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GyroVector
import com.example.ui.theme.AlertRose
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.LuminousVioletBright
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.TelemetryCodeSmall
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun SpatialGyroScopeCard(
    reticleX: Float,
    reticleY: Float,
    outputGyro: GyroVector,
    isConnected: Boolean,
    isGyroAvailable: Boolean,
    sensorName: String,
    recenterPulse: Int,
    modifier: Modifier = Modifier,
) {
    val recenterWave = remember { Animatable(0f) }
    LaunchedEffect(recenterPulse) {
        if (recenterPulse > 0) {
            recenterWave.snapTo(0f)
            recenterWave.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scope_pulse")
    val ambientPulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scope_glow",
    )

    val scopeDescription = stringResource(R.string.cd_gyro_scope)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = ObsidianSurface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = if (isConnected) {
                    listOf(ElectricBlue.copy(alpha = 0.7f), LuminousViolet.copy(alpha = 0.7f))
                } else {
                    listOf(ObsidianOutline, ObsidianOutline.copy(alpha = 0.5f))
                }
            ),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isGyroAvailable) Icons.Rounded.Sensors else Icons.Rounded.SensorsOff,
                        contentDescription = null,
                        tint = when {
                            !isGyroAvailable -> AlertRose
                            isConnected -> ElectricBlueBright
                            else -> LuminousVioletBright
                        },
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.section_spatial_scope),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isConnected) {
                        SignalEmerald.copy(alpha = 0.16f)
                    } else {
                        ObsidianBase
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isConnected) SignalEmerald.copy(alpha = 0.45f) else ObsidianOutline,
                    ),
                ) {
                    Text(
                        text = when {
                            !isGyroAvailable -> "OFFLINE"
                            isConnected -> "GAME · LIVE"
                            else -> "PREVIEW"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            !isGyroAvailable -> AlertRose
                            isConnected -> SignalEmerald
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 196.dp, max = 236.dp)
                    .aspectRatio(1.45f, matchHeightConstraintsFirst = true)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianBase)
                    .semantics { contentDescription = scopeDescription },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = min(size.width, size.height) * 0.43f
                    val motionMagnitude = sqrt(
                        outputGyro.x * outputGyro.x +
                            outputGyro.y * outputGyro.y +
                            outputGyro.z * outputGyro.z
                    ).coerceIn(0f, 6f)

                    // Subtle atmospheric radial aura behind the crosshair
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (isConnected) {
                                    ElectricBlue.copy(alpha = 0.16f * ambientPulse)
                                } else {
                                    LuminousViolet.copy(alpha = 0.11f)
                                },
                                LuminousViolet.copy(alpha = 0.05f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = maxRadius * 1.45f,
                        ),
                        radius = maxRadius * 1.45f,
                        center = center,
                    )

                    // Concentric radar rings
                    val ringRadii = listOf(maxRadius, maxRadius * 0.66f, maxRadius * 0.33f)
                    ringRadii.forEachIndexed { index, r ->
                        drawCircle(
                            color = if (index == 0) {
                                ElectricBlue.copy(alpha = 0.32f)
                            } else {
                                ObsidianOutline.copy(alpha = 0.7f)
                            },
                            radius = r,
                            center = center,
                            style = Stroke(
                                width = if (index == 0) 1.5.dp.toPx() else 1.dp.toPx(),
                                pathEffect = if (index == 1) {
                                    PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                                } else null,
                            ),
                        )
                    }

                    // Degree tick marks around outer perimeter
                    for (deg in 0 until 360 step 15) {
                        val rad = Math.toRadians(deg.toDouble())
                        val isCardinal = deg % 90 == 0
                        val inner = maxRadius - if (isCardinal) 10.dp.toPx() else 5.dp.toPx()
                        val start = Offset(
                            x = center.x + (cos(rad) * inner).toFloat(),
                            y = center.y + (sin(rad) * inner).toFloat(),
                        )
                        val end = Offset(
                            x = center.x + (cos(rad) * maxRadius).toFloat(),
                            y = center.y + (sin(rad) * maxRadius).toFloat(),
                        )
                        drawLine(
                            color = if (isCardinal) {
                                ElectricBlueBright.copy(alpha = 0.65f)
                            } else {
                                ObsidianOutline
                            },
                            start = start,
                            end = end,
                            strokeWidth = if (isCardinal) 1.6.dp.toPx() else 1.dp.toPx(),
                        )
                    }

                    // Precision axis crosshairs
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ElectricBlue.copy(alpha = 0.45f),
                                Color.Transparent,
                            ),
                            startX = center.x - maxRadius,
                            endX = center.x + maxRadius,
                        ),
                        start = Offset(center.x - maxRadius, center.y),
                        end = Offset(center.x + maxRadius, center.y),
                        strokeWidth = 1.dp.toPx(),
                    )
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                LuminousViolet.copy(alpha = 0.45f),
                                Color.Transparent,
                            ),
                            startY = center.y - maxRadius,
                            endY = center.y + maxRadius,
                        ),
                        start = Offset(center.x, center.y - maxRadius),
                        end = Offset(center.x, center.y + maxRadius),
                        strokeWidth = 1.dp.toPx(),
                    )

                    // Recenter ripple shockwave
                    val waveProgress = recenterWave.value
                    if (waveProgress > 0f && waveProgress < 1f) {
                        drawCircle(
                            color = CyberCyan.copy(alpha = (1f - waveProgress) * 0.75f),
                            radius = maxRadius * (0.15f + waveProgress * 0.9f),
                            center = center,
                            style = Stroke(width = 2.5.dp.toPx() * (1f - waveProgress * 0.5f)),
                        )
                    }

                    // Active reticle driven strictly by physical gyroscope sensor readings
                    val target = Offset(
                        x = center.x + reticleX.coerceIn(-1f, 1f) * maxRadius * 0.88f,
                        y = center.y + reticleY.coerceIn(-1f, 1f) * maxRadius * 0.88f,
                    )

                    // Vector tether from origin to reticle
                    if ((target - center).getDistance() > 2f) {
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(LuminousViolet.copy(alpha = 0.4f), CyberCyan),
                                start = center,
                                end = target,
                            ),
                            start = center,
                            end = target,
                            strokeWidth = 2.dp.toPx(),
                        )
                    }

                    // Outer halo around live reticle
                    val haloRadius = (16.dp.toPx() + motionMagnitude * 2.5.dp.toPx())
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (isConnected) CyberCyan.copy(alpha = 0.45f) else LuminousViolet.copy(alpha = 0.35f),
                                Color.Transparent,
                            ),
                            center = target,
                            radius = haloRadius,
                        ),
                        radius = haloRadius,
                        center = target,
                    )

                    // Reticle ring + center core
                    drawCircle(
                        color = if (isConnected) CyberCyan else ElectricBlueBright,
                        radius = 8.dp.toPx(),
                        center = target,
                        style = Stroke(width = 2.dp.toPx()),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 3.dp.toPx(),
                        center = target,
                    )
                }

                // Subtle bottom-left hardware sensor caption
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    !isGyroAvailable -> AlertRose
                                    isConnected -> SignalEmerald
                                    else -> ElectricBlue
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isGyroAvailable && sensorName.isNotBlank()) {
                            sensorName
                        } else if (isGyroAvailable) {
                            "TYPE_GYROSCOPE"
                        } else {
                            stringResource(R.string.status_no_gyro)
                        },
                        style = TelemetryCodeSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Subtle top-right origin indicator
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CenterFocusStrong,
                        contentDescription = null,
                        tint = LuminousVioletBright.copy(alpha = 0.7f),
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "3-DOF",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousVioletBright.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}
