package com.example.bms_skul9x.data.protocol.model

/**
 * Individual battery cell telemetry data.
 *
 * @property cellIndex 1-based index of the cell (1..32).
 * @property voltage Voltage of the cell in Volts (V).
 * @property resistance Internal resistance of the cell in Ohms (Ω).
 * @property isBalancing True if active balancing is currently running on this cell.
 * @property isMinCell True if this cell has the lowest voltage in the battery pack.
 * @property isMaxCell True if this cell has the highest voltage in the battery pack.
 */
data class CellVoltage(
    val cellIndex: Int,
    val voltage: Float,
    val resistance: Float = 0.0f,
    val isBalancing: Boolean = false,
    val isMinCell: Boolean = false,
    val isMaxCell: Boolean = false
)
