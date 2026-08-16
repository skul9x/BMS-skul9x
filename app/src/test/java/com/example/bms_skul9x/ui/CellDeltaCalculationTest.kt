package com.example.bms_skul9x.ui

import com.example.bms_skul9x.data.protocol.model.BmsAlarms
import com.example.bms_skul9x.data.protocol.model.BmsSwitchState
import com.example.bms_skul9x.data.protocol.model.CellVoltage
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.data.protocol.model.TemperatureData
import com.example.bms_skul9x.ui.viewmodel.BmsUiState
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Unit test suite verifying cell voltage calculations, delta V (mV),
 * average pack voltage, and max/min cell identification logic.
 */
class CellDeltaCalculationTest {

    @Test
    fun `test 16S battery pack delta calculation and max min identification`() {
        val sampleCells = listOf(
            CellVoltage(cellIndex = 1, voltage = 3.328f, isMinCell = true),
            CellVoltage(cellIndex = 2, voltage = 3.330f),
            CellVoltage(cellIndex = 3, voltage = 3.329f, isBalancing = true),
            CellVoltage(cellIndex = 4, voltage = 3.331f),
            CellVoltage(cellIndex = 5, voltage = 3.330f),
            CellVoltage(cellIndex = 6, voltage = 3.329f),
            CellVoltage(cellIndex = 7, voltage = 3.330f),
            CellVoltage(cellIndex = 8, voltage = 3.332f, isMaxCell = true),
            CellVoltage(cellIndex = 9, voltage = 3.329f, isBalancing = true),
            CellVoltage(cellIndex = 10, voltage = 3.330f),
            CellVoltage(cellIndex = 11, voltage = 3.330f),
            CellVoltage(cellIndex = 12, voltage = 3.329f),
            CellVoltage(cellIndex = 13, voltage = 3.331f),
            CellVoltage(cellIndex = 14, voltage = 3.330f),
            CellVoltage(cellIndex = 15, voltage = 3.329f),
            CellVoltage(cellIndex = 16, voltage = 3.330f)
        )

        val minVoltage = sampleCells.minOf { it.voltage }
        val maxVoltage = sampleCells.maxOf { it.voltage }
        val deltaV = maxVoltage - minVoltage
        val deltaMv = deltaV * 1000f
        val avgVoltage = sampleCells.map { it.voltage }.average().toFloat()

        assertThat(minVoltage).isEqualTo(3.328f)
        assertThat(maxVoltage).isEqualTo(3.332f)
        assertThat(deltaMv).isWithin(0.01f).of(4.0f)
        assertThat(avgVoltage).isWithin(0.001f).of(3.330f)

        val balancingCells = sampleCells.filter { it.isBalancing }
        assertThat(balancingCells).hasSize(2)
        assertThat(balancingCells.map { it.cellIndex }).containsExactly(3, 9)
    }

    @Test
    fun `test BmsUiState telemetry statistics mapping`() {
        val telemetry = JkBmsTelemetry(
            totalVoltage = 53.28f,
            current = 15.4f,
            power = 820.5f,
            stateOfCharge = 88,
            remainingCapacity = 176f,
            totalCapacity = 200f,
            cycleCount = 42,
            cycleCapacity = 8400f,
            upTimeSeconds = 86400L,
            protocolVersion = JkProtocolVersion.JK02_24S,
            cells = listOf(
                CellVoltage(1, 3.328f, isMinCell = true),
                CellVoltage(2, 3.332f, isMaxCell = true)
            ),
            temperatures = TemperatureData(mosTemp = 28f, batteryTemp1 = 26f, batteryTemp2 = 27f),
            switchState = BmsSwitchState(chargeMos = true, dischargeMos = true, balancer = true),
            alarms = BmsAlarms(),
            deltaCellVoltage = 0.004f,
            averageCellVoltage = 3.330f,
            minCellVoltage = 3.328f,
            maxCellVoltage = 3.332f,
            minCellIndex = 1,
            maxCellIndex = 2
        )

        val uiState = BmsUiState(telemetry = telemetry)

        assertThat(uiState.deltaCellVoltageMv).isWithin(0.01f).of(4.0f)
        assertThat(uiState.averageCellVoltage).isEqualTo(3.330f)
        assertThat(uiState.minCellIndex).isEqualTo(1)
        assertThat(uiState.maxCellIndex).isEqualTo(2)
        assertThat(uiState.minCellVoltage).isEqualTo(3.328f)
        assertThat(uiState.maxCellVoltage).isEqualTo(3.332f)
    }

    @Test
    fun `test 24S high delta imbalance calculation`() {
        val cells = (1..24).map { i ->
            when (i) {
                1 -> CellVoltage(cellIndex = i, voltage = 3.100f, isMinCell = true)
                24 -> CellVoltage(cellIndex = i, voltage = 3.450f, isMaxCell = true)
                else -> CellVoltage(cellIndex = i, voltage = 3.300f)
            }
        }

        val minVoltage = cells.minOf { it.voltage }
        val maxVoltage = cells.maxOf { it.voltage }
        val deltaMv = (maxVoltage - minVoltage) * 1000f

        assertThat(deltaMv).isWithin(0.01f).of(350f)
    }

    @Test
    fun `test empty and fallback state delta calculations`() {
        val emptyState = BmsUiState(telemetry = null)

        assertThat(emptyState.deltaCellVoltageMv).isEqualTo(0f)
        assertThat(emptyState.averageCellVoltage).isEqualTo(0f)
        assertThat(emptyState.minCellIndex).isEqualTo(0)
        assertThat(emptyState.maxCellIndex).isEqualTo(0)
    }
}
