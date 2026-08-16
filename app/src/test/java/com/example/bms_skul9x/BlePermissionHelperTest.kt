package com.example.bms_skul9x

import android.Manifest
import com.example.bms_skul9x.util.BlePermissionHelper
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BlePermissionHelperTest {

    @Test
    fun getRequiredPermissions_returnsNonEmptyArray() {
        val permissions = BlePermissionHelper.getRequiredPermissions()
        assertThat(permissions).isNotEmpty()
    }
}
