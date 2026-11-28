package com.example

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screen.GyroMouseScreen
import com.example.ui.theme.GyroMouseTheme
import com.example.viewmodel.GyroMouseViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GyroMouseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            // Enforce strict lifecycle safety: unregister sensor and close UDP socket on ON_STOP
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> viewModel.onLifecycleStart()
                        Lifecycle.Event.ON_STOP -> viewModel.onLifecycleStop()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            // Keep screen awake strictly while actively streaming VR telemetry
            LaunchedEffect(uiState.isConnected) {
                if (uiState.isConnected) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            GyroMouseTheme {
                GyroMouseScreen(
                    uiState = uiState,
                    onHostIpChanged = viewModel::onHostIpChanged,
                    onPortChanged = viewModel::onPortChanged,
                    onConnect = viewModel::connect,
                    onDisconnect = viewModel::disconnect,
                    onRecenter = viewModel::recenter,
                    onClearBias = viewModel::clearBias,
                    onHorizontalSensitivityChanged = viewModel::onHorizontalSensitivityChanged,
                    onVerticalSensitivityChanged = viewModel::onVerticalSensitivityChanged,
                    onResetSensitivity = viewModel::resetSensitivity,
                    onOrientationSelected = viewModel::onOrientationMappingSelected,
                    onDismissBanner = viewModel::dismissBanner,
                )
            }
        }
    }
}
