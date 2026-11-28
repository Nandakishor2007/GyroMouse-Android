package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GyroSettings
import com.example.model.OrientationMapping
import com.example.ui.theme.AlertRose
import com.example.ui.theme.AlertRoseContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.LuminousVioletBright
import com.example.ui.theme.LuminousVioletContainer
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TelemetryNumberMedium
import java.util.Locale

@Composable
fun ConnectionControlCard(
    hostIp: String,
    portText: String,
    ipError: Boolean,
    portError: Boolean,
    isEditable: Boolean,
    isConnected: Boolean,
    isConnecting: Boolean,
    isGyroAvailable: Boolean,
    onHostIpChanged: (String) -> Unit,
    onPortChanged: (String) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onRecenter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricBlue,
        unfocusedBorderColor = ObsidianOutline,
        disabledBorderColor = ObsidianOutline.copy(alpha = 0.55f),
        errorBorderColor = AlertRose,
        focusedLabelColor = ElectricBlueBright,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
        focusedContainerColor = ObsidianBase,
        unfocusedContainerColor = ObsidianBase,
        disabledContainerColor = ObsidianBase.copy(alpha = 0.65f),
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
        cursorColor = ElectricBlueBright,
    )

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
                        imageVector = Icons.Rounded.Lan,
                        contentDescription = null,
                        tint = ElectricBlueBright,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.section_connection_target),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                if (!isEditable) {
                    Text(
                        text = "LOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousVioletBright,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = hostIp,
                    onValueChange = onHostIpChanged,
                    enabled = isEditable,
                    singleLine = true,
                    isError = ipError,
                    label = { Text(stringResource(R.string.label_host_ip)) },
                    placeholder = { Text(stringResource(R.string.hint_host_ip)) },
                    textStyle = TelemetryNumberMedium,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next,
                    ),
                    colors = fieldColors,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1.65f)
                        .testTag("ip_input"),
                )

                OutlinedTextField(
                    value = portText,
                    onValueChange = onPortChanged,
                    enabled = isEditable,
                    singleLine = true,
                    isError = portError,
                    label = { Text(stringResource(R.string.label_udp_port)) },
                    placeholder = { Text(stringResource(R.string.hint_udp_port)) },
                    textStyle = TelemetryNumberMedium,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    colors = fieldColors,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("port_input"),
                )
            }

            if (ipError || portError) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (ipError) {
                        stringResource(R.string.error_invalid_ip)
                    } else {
                        stringResource(R.string.error_invalid_port)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = AlertRose,
                )
            } else if (!isEditable) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.helper_disconnect_to_edit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Explicit Connect & Disconnect action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val canConnect = !isConnected && !isConnecting && isGyroAvailable && !ipError && !portError
                Button(
                    onClick = onConnect,
                    enabled = canConnect,
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = ObsidianSurfaceHigh,
                        contentColor = Color.White,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("connect_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .background(
                                brush = if (canConnect) {
                                    Brush.horizontalGradient(
                                        colors = listOf(ElectricBlue, LuminousViolet)
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        colors = listOf(ObsidianSurfaceHigh, ObsidianSurfaceHigh)
                                    )
                                }
                            )
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            if (isConnecting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = ElectricBlueBright,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.button_connecting),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.button_connect),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }

                val canDisconnect = isConnected || isConnecting
                FilledTonalButton(
                    onClick = onDisconnect,
                    enabled = canDisconnect,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AlertRoseContainer,
                        contentColor = AlertRose,
                        disabledContainerColor = ObsidianSurfaceHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
                    ),
                    border = if (canDisconnect) {
                        BorderStroke(1.dp, AlertRose.copy(alpha = 0.55f))
                    } else {
                        BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.5f))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("disconnect_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LinkOff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.button_disconnect),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tactile Recenter Control
            OutlinedButton(
                onClick = onRecenter,
                enabled = isGyroAvailable,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ElectricBlue.copy(alpha = if (isGyroAvailable) 0.7f else 0.25f),
                            LuminousViolet.copy(alpha = if (isGyroAvailable) 0.85f else 0.25f),
                        )
                    ),
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = LuminousVioletContainer.copy(alpha = 0.48f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContainerColor = ObsidianSurfaceHigh.copy(alpha = 0.5f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("recenter_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = stringResource(R.string.cd_recenter_icon),
                    tint = if (isGyroAvailable) LuminousVioletBright else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = stringResource(R.string.button_recenter),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = stringResource(R.string.button_recenter_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun SensitivityCalibrationCard(
    horizontalSensitivity: Float,
    verticalSensitivity: Float,
    orientationMapping: OrientationMapping,
    onHorizontalChanged: (Float) -> Unit,
    onVerticalChanged: (Float) -> Unit,
    onResetSensitivity: () -> Unit,
    onOrientationSelected: (OrientationMapping) -> Unit,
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
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = LuminousVioletBright,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.section_sensitivity),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                TextButton(
                    onClick = onResetSensitivity,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("reset_sensitivity_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = ElectricBlueBright,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.button_reset_sensitivity),
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueBright,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SensitivitySliderRow(
                label = stringResource(R.string.label_horizontal_sensitivity),
                value = horizontalSensitivity,
                accentColor = ElectricBlue,
                accentBright = ElectricBlueBright,
                accentContainer = ElectricBlueContainer,
                testTag = "horizontal_sensitivity_slider",
                onValueChange = onHorizontalChanged,
            )

            Spacer(modifier = Modifier.height(12.dp))

            SensitivitySliderRow(
                label = stringResource(R.string.label_vertical_sensitivity),
                value = verticalSensitivity,
                accentColor = LuminousViolet,
                accentBright = LuminousVioletBright,
                accentContainer = LuminousVioletContainer,
                testTag = "vertical_sensitivity_slider",
                onValueChange = onVerticalChanged,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.label_axis_mapping),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBase)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OrientationChip(
                    label = stringResource(R.string.mode_vr_landscape),
                    selected = orientationMapping == OrientationMapping.VR_LANDSCAPE,
                    onClick = { onOrientationSelected(OrientationMapping.VR_LANDSCAPE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_vr_landscape_button"),
                )
                OrientationChip(
                    label = stringResource(R.string.mode_handheld_portrait),
                    selected = orientationMapping == OrientationMapping.HANDHELD_PORTRAIT,
                    onClick = { onOrientationSelected(OrientationMapping.HANDHELD_PORTRAIT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_handheld_portrait_button"),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when (orientationMapping) {
                    OrientationMapping.VR_LANDSCAPE -> stringResource(R.string.desc_vr_landscape)
                    OrientationMapping.HANDHELD_PORTRAIT -> stringResource(R.string.desc_handheld_portrait)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SensitivitySliderRow(
    label: String,
    value: Float,
    accentColor: Color,
    accentBright: Color,
    accentContainer: Color,
    testTag: String,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentContainer,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f×", value),
                    style = TelemetryNumberMedium,
                    color = accentBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = GyroSettings.MIN_SENSITIVITY..GyroSettings.MAX_SENSITIVITY,
            colors = SliderDefaults.colors(
                thumbColor = accentBright,
                activeTrackColor = accentColor,
                inactiveTrackColor = ObsidianBase,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}

@Composable
private fun OrientationChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) ElectricBlueContainer else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.7f)) else null,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ElectricBlueBright else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ProtocolCompatibilityCard(
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.75f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("protocol_info_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = ElectricBlueBright,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.section_protocol_info),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = stringResource(R.string.cd_protocol_toggle),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Text(
                    text = stringResource(R.string.protocol_info_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                )
            }
        }
    }
}
