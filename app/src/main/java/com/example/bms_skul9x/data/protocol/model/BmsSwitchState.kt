package com.example.bms_skul9x.data.protocol.model

/**
 * State of BMS hardware switches and MOSFETs.
 *
 * @property chargeMos Charge MOSFET switch enabled (true = closed/active, false = open/disabled).
 * @property dischargeMos Discharge MOSFET switch enabled (true = closed/active, false = open/disabled).
 * @property balancer Active cell balancer switch enabled (true = active, false = disabled).
 * @property precharging Pre-charging switch state.
 * @property heating Heating module state.
 */
data class BmsSwitchState(
    val chargeMos: Boolean,
    val dischargeMos: Boolean,
    val balancer: Boolean,
    val precharging: Boolean = false,
    val heating: Boolean = false
)
