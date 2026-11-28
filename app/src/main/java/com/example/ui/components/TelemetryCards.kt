package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GyroVector
import com.example.model.TransmissionStats
import com.example.ui.theme.AlertRose
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.LuminousVioletBright
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.TelemetryCodeSmall
import com.example.ui.theme.TelemetryNumberLarge
import com.example.ui.theme.TelemetryNumberMedium
import java.util.Locale
import kotlin.math.abs

@Composable
fun LiveGyroTelemetryCard(
    outputGyro: GyroVector,
    biasOffset: GyroVector,
    onClearBias: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = ElectricBlueBright,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.section_live_gyro),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = stringResource(R.string.unit_rad_per_sec),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            GyroAxisRow(
                axisTag = "X",
                label = stringResource(R.string.axis_x_label),
                value = outputGyro.x,
                accentColor = ElectricBlue,
            )
            Spacer(modifier = Modifier.height(10.dp))
            GyroAxisRow(
                axisTag = "Y",
                label = stringResource(R.string.axis_y_label),
                value = outputGyro.y,
                accentColor = LuminousViolet,
            )
            Spacer(modifier = Modifier.height(10.dp))
            GyroAxisRow(
                axisTag = "Z",
                label = stringResource(R.string.axis_z_label),
                value = outputGyro.z,
                accentColor = CyberCyan,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBase)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (biasOffset.isNonZero) {
                            stringResource(R.string.bias_calibrated_label)
                        } else {
                            stringResource(R.string.bias_default_label)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (biasOffset.isNonZero) {
                            LuminousVioletBright
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "Δ %.4f  %.4f  %.4f",
                            biasOffset.x,
                            biasOffset.y,
                            biasOffset.z,
                        ),
                        style = TelemetryCodeSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (biasOffset.isNonZero) {
                    TextButton(
                        onClick = onClearBias,
                        modifier = Modifier.testTag("clear_bias_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.button_clear_bias),
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlueBright,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GyroAxisRow(
    axisTag: String,
    label: String,
    value: Float,
    accentColor: Color,
) {
    val normalized = (value / 5f).coerceIn(-1f, 1f)
    val magnitude = abs(normalized)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = axisTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = String.format(Locale.US, "%+.4f", value),
                style = TelemetryNumberMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bidirectional zero-centered bar meter
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(ObsidianBase),
        ) {
            // Left half (negative values)
            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    if (normalized < 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(magnitude)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(topStart = 999.dp, bottomStart = 999.dp))
                                .background(accentColor),
                        )
                    }
                }
                // Center zero-mark divider
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(ObsidianOutline),
                )
                // Right half (positive values)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (normalized > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(magnitude)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(topEnd = 999.dp, bottomEnd = 999.dp))
                                .background(accentColor),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PacketStatsCard(
    stats: TransmissionStats,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.DataUsage,
                        contentDescription = null,
                        tint = LuminousVioletBright,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.section_transmission_stats),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = "UDP",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricBlueBright,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = stringResource(R.string.stat_packets_sent),
                    value = formatCompactCount(stats.packetsSent),
                    valueColor = if (isConnected) ElectricBlueBright else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stat_packets_sent"),
                )
                MetricTile(
                    label = stringResource(R.string.stat_send_rate),
                    value = stringResource(R.string.unit_pkt_per_sec, stats.packetsPerSecond),
                    valueColor = if (stats.packetsPerSecond > 0) SignalEmerald else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stat_send_rate"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = stringResource(R.string.stat_packet_errors),
                    value = stats.packetsFailed.toString(),
                    valueColor = if (stats.packetsFailed > 0L) AlertRose else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stat_packet_errors"),
                )
                MetricTile(
                    label = stringResource(R.string.stat_uptime),
                    value = formatDuration(stats.connectedDurationSec),
                    valueColor = LuminousVioletBright,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stat_uptime"),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBase)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_udp_frame),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stats.lastPayload.ifBlank { stringResource(R.string.placeholder_no_frame) },
                    style = TelemetryCodeSmall,
                    color = if (isConnected) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("last_udp_payload"),
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurfaceHigh)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = TelemetryNumberLarge,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000L -> String.format(Locale.US, "%.2fM", count / 1_000_000.0)
    count >= 10_000L -> String.format(Locale.US, "%.1fK", count / 1_000.0)
    else -> String.format(Locale.US, "%,d", count)
}

private fun formatDuration(totalSeconds: Long): String {
    val hrs = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return if (hrs > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}
