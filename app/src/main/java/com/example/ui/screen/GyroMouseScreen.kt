package com.example.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BannerTone
import com.example.model.ConnectionState
import com.example.model.GyroMouseUiState
import com.example.model.OrientationMapping
import com.example.model.StatusBanner
import com.example.ui.components.ConnectionControlCard
import com.example.ui.components.LiveGyroTelemetryCard
import com.example.ui.components.PacketStatsCard
import com.example.ui.components.ProtocolCompatibilityCard
import com.example.ui.components.SensitivityCalibrationCard
import com.example.ui.components.SpatialGyroScopeCard
import com.example.ui.theme.AlertRose
import com.example.ui.theme.AlertRoseContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.LuminousVioletBright
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalEmeraldContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@Composable
fun GyroMouseScreen(
    uiState: GyroMouseUiState,
    onHostIpChanged: (String) -> Unit,
    onPortChanged: (String) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onRecenter: () -> Unit,
    onClearBias: () -> Unit,
    onHorizontalSensitivityChanged: (Float) -> Unit,
    onVerticalSensitivityChanged: (Float) -> Unit,
    onResetSensitivity: () -> Unit,
    onOrientationSelected: (OrientationMapping) -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .drawBehind {
                    // Ambient deep blue and luminous violet VR HUD atmosphere
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ElectricBlue.copy(alpha = 0.17f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.14f, size.height * 0.08f),
                            radius = size.width * 0.85f,
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.08f),
                        radius = size.width * 0.85f,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LuminousViolet.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.92f, size.height * 0.36f),
                            radius = size.width * 0.78f,
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.36f),
                        radius = size.width * 0.78f,
                    )
                },
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
                contentAlignment = Alignment.TopCenter,
            ) {
                val isWideLayout = maxWidth >= 740.dp
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = if (isWideLayout) 1080.dp else 620.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    GyroMouseHeader(
                        connectionState = uiState.connectionState,
                        isGyroAvailable = uiState.isGyroAvailable,
                    )

                    if (!uiState.isGyroAvailable) {
                        NoGyroscopeHardwareCard()
                    }

                    AnimatedVisibility(
                        visible = uiState.banner != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        uiState.banner?.let { banner ->
                            StatusBannerStrip(
                                banner = banner,
                                onDismiss = onDismissBanner,
                            )
                        }
                    }

                    if (isWideLayout) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1.05f),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                SpatialGyroScopeCard(
                                    reticleX = uiState.reticleX,
                                    reticleY = uiState.reticleY,
                                    outputGyro = uiState.outputGyro,
                                    isConnected = uiState.isConnected,
                                    isGyroAvailable = uiState.isGyroAvailable,
                                    sensorName = uiState.sensorName,
                                    recenterPulse = uiState.recenterPulse,
                                )
                                LiveGyroTelemetryCard(
                                    outputGyro = uiState.outputGyro,
                                    biasOffset = uiState.biasOffset,
                                    onClearBias = onClearBias,
                                )
                                PacketStatsCard(
                                    stats = uiState.stats,
                                    isConnected = uiState.isConnected,
                                )
                            }

                            Column(
                                modifier = Modifier.weight(0.95f),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                ConnectionControlCard(
                                    hostIp = uiState.hostIp,
                                    portText = uiState.portText,
                                    ipError = uiState.ipError,
                                    portError = uiState.portError,
                                    isEditable = uiState.isEditable,
                                    isConnected = uiState.isConnected,
                                    isConnecting = uiState.isConnecting,
                                    isGyroAvailable = uiState.isGyroAvailable,
                                    onHostIpChanged = onHostIpChanged,
                                    onPortChanged = onPortChanged,
                                    onConnect = onConnect,
                                    onDisconnect = onDisconnect,
                                    onRecenter = onRecenter,
                                )
                                SensitivityCalibrationCard(
                                    horizontalSensitivity = uiState.horizontalSensitivity,
                                    verticalSensitivity = uiState.verticalSensitivity,
                                    orientationMapping = uiState.orientationMapping,
                                    onHorizontalChanged = onHorizontalSensitivityChanged,
                                    onVerticalChanged = onVerticalSensitivityChanged,
                                    onResetSensitivity = onResetSensitivity,
                                    onOrientationSelected = onOrientationSelected,
                                )
                                ProtocolCompatibilityCard()
                            }
                        }
                    } else {
                        ConnectionControlCard(
                            hostIp = uiState.hostIp,
                            portText = uiState.portText,
                            ipError = uiState.ipError,
                            portError = uiState.portError,
                            isEditable = uiState.isEditable,
                            isConnected = uiState.isConnected,
                            isConnecting = uiState.isConnecting,
                            isGyroAvailable = uiState.isGyroAvailable,
                            onHostIpChanged = onHostIpChanged,
                            onPortChanged = onPortChanged,
                            onConnect = onConnect,
                            onDisconnect = onDisconnect,
                            onRecenter = onRecenter,
                        )
                        SpatialGyroScopeCard(
                            reticleX = uiState.reticleX,
                            reticleY = uiState.reticleY,
                            outputGyro = uiState.outputGyro,
                            isConnected = uiState.isConnected,
                            isGyroAvailable = uiState.isGyroAvailable,
                            sensorName = uiState.sensorName,
                            recenterPulse = uiState.recenterPulse,
                        )
                        LiveGyroTelemetryCard(
                            outputGyro = uiState.outputGyro,
                            biasOffset = uiState.biasOffset,
                            onClearBias = onClearBias,
                        )
                        PacketStatsCard(
                            stats = uiState.stats,
                            isConnected = uiState.isConnected,
                        )
                        SensitivityCalibrationCard(
                            horizontalSensitivity = uiState.horizontalSensitivity,
                            verticalSensitivity = uiState.verticalSensitivity,
                            orientationMapping = uiState.orientationMapping,
                            onHorizontalChanged = onHorizontalSensitivityChanged,
                            onVerticalChanged = onVerticalSensitivityChanged,
                            onResetSensitivity = onResetSensitivity,
                            onOrientationSelected = onOrientationSelected,
                        )
                        ProtocolCompatibilityCard()
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun GyroMouseHeader(
    connectionState: ConnectionState,
    isGyroAvailable: Boolean,
) {
    val pulseTransition = rememberInfiniteTransition(label = "status_led")
    val ledAlpha by pulseTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "led_alpha",
    )

    val statusText: String
    val statusColor: Color
    val statusBg: Color
    val isPulsing: Boolean

    when {
        !isGyroAvailable -> {
            statusText = stringResource(R.string.status_no_gyro)
            statusColor = AlertRose
            statusBg = AlertRoseContainer
            isPulsing = false
        }
        connectionState is ConnectionState.Connected -> {
            statusText = stringResource(R.string.status_connected)
            statusColor = SignalEmerald
            statusBg = SignalEmeraldContainer
            isPulsing = true
        }
        connectionState is ConnectionState.Connecting -> {
            statusText = stringResource(R.string.status_connecting)
            statusColor = ElectricBlueBright
            statusBg = ElectricBlueContainer
            isPulsing = true
        }
        connectionState is ConnectionState.Error -> {
            statusText = stringResource(R.string.status_error)
            statusColor = AlertRose
            statusBg = AlertRoseContainer
            isPulsing = false
        }
        else -> {
            statusText = stringResource(R.string.status_disconnected)
            statusColor = LuminousVioletBright
            statusBg = ObsidianBase
            isPulsing = false
        }
    }

    val statusCd = stringResource(R.string.cd_status_indicator)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(ElectricBlue, LuminousViolet)),
                ),
                color = ObsidianBase,
                modifier = Modifier.size(44.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_gyromouse_logo),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (connectionState is ConnectionState.Connected) {
                        "UDP → ${connectionState.endpoint}"
                    } else {
                        stringResource(R.string.app_subtitle)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (connectionState is ConnectionState.Connected) {
                        ElectricBlueBright
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = statusBg,
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
            modifier = Modifier
                .semantics { contentDescription = "$statusCd: $statusText" }
                .testTag("connection_status_badge"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = if (isPulsing) ledAlpha else 1f)),
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor,
                )
            }
        }
    }
}

@Composable
private fun NoGyroscopeHardwareCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("no_gyroscope_banner"),
        shape = MaterialTheme.shapes.medium,
        color = AlertRoseContainer,
        border = BorderStroke(1.dp, AlertRose.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Rounded.SensorsOff,
                contentDescription = null,
                tint = AlertRose,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.error_no_gyroscope_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.error_no_gyroscope_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusBannerStrip(
    banner: StatusBanner,
    onDismiss: () -> Unit,
) {
    val containerColor: Color
    val accentColor: Color
    val icon = when (banner.tone) {
        BannerTone.INFO -> {
            containerColor = ElectricBlueContainer.copy(alpha = 0.72f)
            accentColor = ElectricBlueBright
            Icons.Rounded.Info
        }
        BannerTone.WARNING -> {
            containerColor = WarningAmberContainer
            accentColor = WarningAmber
            Icons.Rounded.WarningAmber
        }
        BannerTone.ERROR -> {
            containerColor = AlertRoseContainer
            accentColor = AlertRose
            Icons.Rounded.ErrorOutline
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("status_banner"),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = banner.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_banner_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_dismiss_banner),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
