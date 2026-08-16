package com.example.bms_skul9x.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.protocol.model.BmsAlarms
import com.example.bms_skul9x.data.protocol.model.BmsSwitchState
import com.example.bms_skul9x.data.protocol.model.CellVoltage
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import com.example.bms_skul9x.data.protocol.model.TemperatureData
import com.example.bms_skul9x.ui.screen.dashboard.BmsDashboardScreen
import com.example.bms_skul9x.ui.theme.BmsTheme
import com.example.bms_skul9x.ui.viewmodel.BmsUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BmsDashboardUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testBmsDashboardRendersSample16STelemetryCorrectly() {
        val sampleCells = (1..16).map { i ->
            when (i) {
                1 -> CellVoltage(cellIndex = i, voltage = 3.328f, isMinCell = true)
                8 -> CellVoltage(cellIndex = i, voltage = 3.332f, isMaxCell = true)
                3, 9 -> CellVoltage(cellIndex = i, voltage = 3.329f, isBalancing = true)
                else -> CellVoltage(cellIndex = i, voltage = 3.330f)
            }
        }

        val sampleTelemetry = JkBmsTelemetry(
            totalVoltage = 53.28f,
            current = 15.4f,
            power = 820.5f,
            stateOfCharge = 88,
            remainingCapacity = 176f,
            totalCapacity = 200f,
            cycleCount = 142,
            cycleCapacity = 28400f,
            upTimeSeconds = 360000L,
            protocolVersion = JkProtocolVersion.JK02_24S,
            cells = sampleCells,
            temperatures = TemperatureData(mosTemp = 28f, batteryTemp1 = 26f, batteryTemp2 = 27f),
            switchState = BmsSwitchState(chargeMos = true, dischargeMos = true, balancer = true),
            alarms = BmsAlarms(),
            deltaCellVoltage = 0.004f,
            averageCellVoltage = 3.330f,
            minCellVoltage = 3.328f,
            maxCellVoltage = 3.332f,
            minCellIndex = 1,
            maxCellIndex = 8,
            stateOfHealth = 99,
            balancingCurrent = 0.60f
        )

        val sampleUiState = BmsUiState(
            connectionState = BleConnectionState.Ready,
            selectedDevice = BleDeviceItem(
                address = "C8:47:8C:1A:2B:3C",
                name = "JK-B2A24S20P",
                rssi = -58
            ),
            telemetry = sampleTelemetry
        )

        composeTestRule.setContent {
            BmsTheme {
                BmsDashboardScreen(
                    uiState = sampleUiState,
                    onIntent = {},
                    onNavigateBack = {}
                )
            }
        }

        // 1. Verify Top Bar Title and Connection Status
        composeTestRule.onNodeWithText("JK-B2A24S20P").assertIsDisplayed()
        composeTestRule.onNodeWithText("🟢 Connected").assertIsDisplayed()

        // 2. Verify Hero SoC Meter
        composeTestRule.onNodeWithText("88%").assertIsDisplayed()
        composeTestRule.onNodeWithText("State of Charge").assertIsDisplayed()

        // 3. Verify Key Metrics (Total Voltage, Current, Power)
        composeTestRule.onNodeWithText("Total Voltage").assertIsDisplayed()
        composeTestRule.onNodeWithText("53.28 V").assertIsDisplayed()
        composeTestRule.onNodeWithText("Current").assertIsDisplayed()
        composeTestRule.onNodeWithText("+15.40 A").assertIsDisplayed()
        composeTestRule.onNodeWithText("Power").assertIsDisplayed()
        composeTestRule.onNodeWithText("820.5 W").assertIsDisplayed()

        // 4. Verify Cell Voltage Section Header
        composeTestRule.onNodeWithText("Cells (1-16)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Delta: 4 mV").assertIsDisplayed()
        composeTestRule.onNodeWithText("Avg: 3.330 V").assertIsDisplayed()

        // 5. Verify Cell Cards Presence
        composeTestRule.onNodeWithText("C01").assertIsDisplayed()
        composeTestRule.onNodeWithText("3.328 V").assertIsDisplayed()
        composeTestRule.onNodeWithText("Min").assertIsDisplayed()

        composeTestRule.onNodeWithText("C08").assertIsDisplayed()
        composeTestRule.onNodeWithText("3.332 V").assertIsDisplayed()
        composeTestRule.onNodeWithText("Max").assertIsDisplayed()

        // 6. Verify Temperature and Switches
        composeTestRule.onNodeWithText("Temperature & Capacity").assertIsDisplayed()
        composeTestRule.onNodeWithText("MOS Temp").assertIsDisplayed()
        composeTestRule.onNodeWithText("28°C").assertIsDisplayed()

        composeTestRule.onNodeWithText("Control Switches").assertIsDisplayed()
        composeTestRule.onNodeWithText("Charge MOS").assertIsDisplayed()
        composeTestRule.onNodeWithText("Discharge MOS").assertIsDisplayed()
        composeTestRule.onNodeWithText("Active Balancer").assertIsDisplayed()
    }
}
