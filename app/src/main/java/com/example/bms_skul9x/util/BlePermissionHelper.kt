package com.example.bms_skul9x.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat

object BlePermissionHelper {

    /**
     * Returns the list of runtime permissions needed for BLE scanning and connection
     * based on the Android OS version.
     * - Android 12+ (API 31+): BLUETOOTH_SCAN and BLUETOOTH_CONNECT
     * - Android 11 and below: ACCESS_FINE_LOCATION and ACCESS_COARSE_LOCATION
     */
    fun getRequiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    /**
     * Checks whether all required BLE runtime permissions are currently granted.
     */
    fun hasBlePermissions(context: Context): Boolean {
        return getRequiredPermissions().all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }
}

/**
 * Reusable Compose hook for launching BLE runtime permission requests.
 */
@Composable
fun rememberBlePermissionLauncher(
    onPermissionsResult: (allGranted: Boolean) -> Unit
): ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>> {
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsResult ->
        val allGranted = permissionsResult.values.isNotEmpty() && permissionsResult.values.all { it }
        onPermissionsResult(allGranted)
    }
}
