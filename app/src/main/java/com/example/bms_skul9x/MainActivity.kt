package com.example.bms_skul9x

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bms_skul9x.domain.repository.BmsRepository
import com.example.bms_skul9x.ui.navigation.BmsNavHost
import com.example.bms_skul9x.ui.theme.BmsTheme
import com.example.bms_skul9x.ui.theme.DarkSlateBg
import com.example.bms_skul9x.ui.viewmodel.BmsUiIntent
import com.example.bms_skul9x.ui.viewmodel.BmsViewModel
import com.example.bms_skul9x.util.BlePermissionHelper
import com.example.bms_skul9x.util.rememberBlePermissionLauncher

class MainActivity : ComponentActivity() {

    private val viewModel: BmsViewModel by viewModels {
        val app = application as? BmsApplication
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repo = app?.repository ?: object : BmsRepository {
                    // Fallback for previews/mocked environments
                    override val discoveredDevices = kotlinx.coroutines.flow.MutableStateFlow(emptyList<com.example.bms_skul9x.data.ble.model.BleDeviceItem>())
                    override val isScanning = kotlinx.coroutines.flow.MutableStateFlow(false)
                    override val connectionState = kotlinx.coroutines.flow.MutableStateFlow<com.example.bms_skul9x.data.ble.model.BleConnectionState>(com.example.bms_skul9x.data.ble.model.BleConnectionState.Disconnected)
                    override val reconnectStatus = kotlinx.coroutines.flow.MutableStateFlow<com.example.bms_skul9x.data.ble.model.ReconnectStatus>(com.example.bms_skul9x.data.ble.model.ReconnectStatus.Idle)
                    override val telemetryFlow = kotlinx.coroutines.flow.MutableStateFlow<com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry?>(null)
                    override fun startScan(timeoutMs: Long): Boolean = false
                    override fun stopScan() {}
                    override fun clearDiscoveredDevices() {}
                    override fun connect(macAddress: String, enableAutoReconnect: Boolean): Boolean = false
                    override fun connect(macAddress: String, password: String?, enableAutoReconnect: Boolean): Boolean = false
                    override fun connect(device: android.bluetooth.BluetoothDevice, enableAutoReconnect: Boolean) {}
                    override fun connect(device: android.bluetooth.BluetoothDevice, password: String?, enableAutoReconnect: Boolean) {}
                    override fun disconnect() {}
                    override suspend fun sendQueryTelemetryCommand(): Result<Unit> = Result.success(Unit)
                    override suspend fun toggleChargeMos(enable: Boolean): Result<Unit> = Result.success(Unit)
                    override suspend fun toggleDischargeMos(enable: Boolean): Result<Unit> = Result.success(Unit)
                    override suspend fun toggleBalance(enable: Boolean): Result<Unit> = Result.success(Unit)
                    override suspend fun sendChangePasswordCommand(oldPassword: String, newPassword: String): Result<Unit> = Result.success(Unit)
                    override fun setPollingInterval(intervalMs: Long) {}
                    override fun startPolling(intervalMs: Long) {}
                    override fun stopPolling() {}
                }
                val passwordRepo = app?.passwordRepository
                return BmsViewModel(repo, passwordRepo) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BmsTheme {
                val permissionLauncher = rememberBlePermissionLauncher { granted ->
                    if (granted) {
                        viewModel.onIntent(BmsUiIntent.StartScan())
                    }
                }

                LaunchedEffect(Unit) {
                    if (BlePermissionHelper.hasBlePermissions(this@MainActivity)) {
                        viewModel.onIntent(BmsUiIntent.StartScan())
                    } else {
                        permissionLauncher.launch(BlePermissionHelper.getRequiredPermissions())
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkSlateBg
                ) {
                    BmsNavHost(viewModel = viewModel)
                }
            }
        }
    }
}