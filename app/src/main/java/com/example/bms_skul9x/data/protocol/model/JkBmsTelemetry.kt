package com.example.bms_skul9x.data.protocol.model

/**
 * Complete decoded telemetry dataset received from a JK-BMS device.
 *
 * @property totalVoltage Total battery pack voltage in Volts (V).
 * @property current Battery current in Amperes (A). Positive = charging, negative = discharging.
 * @property power Total battery power in Watts (W). Positive = charging, negative = discharging.
 * @property stateOfCharge State of Charge (SoC) in percent (0..100%).
 * @property remainingCapacity Remaining usable capacity in Ampere-hours (Ah).
 * @property totalCapacity Total nominal battery capacity in Ampere-hours (Ah).
 * @property cycleCount Number of full charge/discharge cycles.
 * @property cycleCapacity Cumulative capacity discharged over cycles in Ah.
 * @property upTimeSeconds Total uptime of the BMS in seconds.
 * @property protocolVersion Detected JK protocol version (JK04, JK02_24S, JK02_32S).
 * @property cells List of individual cell voltage and resistance readings.
 * @property temperatures Temperature sensor readings (MOSFET, Battery Probe 1, Battery Probe 2).
 * @property switchState State of charging/discharging MOSFET switches and balancer.
 * @property alarms Active alarm and protection flags.
 * @property deltaCellVoltage Voltage difference between highest and lowest cell (V).
 * @property averageCellVoltage Average voltage across active cells (V).
 * @property minCellVoltage Minimum individual cell voltage (V).
 * @property maxCellVoltage Maximum individual cell voltage (V).
 * @property minCellIndex 1-based index of the cell with lowest voltage.
 * @property maxCellIndex 1-based index of the cell with highest voltage.
 * @property stateOfHealth State of Health (SoH) in percent (0..100%).
 * @property balancingCurrent Active cell balancing current in Amperes (A).
 * @property timestamp System timestamp when telemetry was decoded.
 */
data class JkBmsTelemetry(
    val totalVoltage: Float,
    val current: Float,
    val power: Float,
    val stateOfCharge: Int,
    val remainingCapacity: Float,
    val totalCapacity: Float,
    val cycleCount: Long,
    val cycleCapacity: Float,
    val upTimeSeconds: Long,
    val protocolVersion: JkProtocolVersion,
    val cells: List<CellVoltage>,
    val temperatures: TemperatureData,
    val switchState: BmsSwitchState,
    val alarms: BmsAlarms,
    val deltaCellVoltage: Float = 0.0f,
    val averageCellVoltage: Float = 0.0f,
    val minCellVoltage: Float = 0.0f,
    val maxCellVoltage: Float = 0.0f,
    val minCellIndex: Int = 0,
    val maxCellIndex: Int = 0,
    val stateOfHealth: Int = 100,
    val balancingCurrent: Float = 0.0f,
    val timestamp: Long = System.currentTimeMillis()
)
