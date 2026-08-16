package com.example.bms_skul9x.data.protocol.model

/**
 * Temperature telemetry readings in degrees Celsius (°C).
 *
 * @property mosTemp MOSFET power switch temperature (°C).
 * @property batteryTemp1 Primary battery pack temperature probe 1 (°C).
 * @property batteryTemp2 Secondary battery pack temperature probe 2 (°C).
 */
data class TemperatureData(
    val mosTemp: Float,
    val batteryTemp1: Float,
    val batteryTemp2: Float
)
