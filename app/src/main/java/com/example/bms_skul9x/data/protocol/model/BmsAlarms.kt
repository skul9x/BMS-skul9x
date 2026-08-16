package com.example.bms_skul9x.data.protocol.model

/**
 * Parsed alarm and protection flags from BMS status error bitmask.
 *
 * @property lowCapacity Battery capacity is critically low.
 * @property mosOvertemp Power MOSFET switch exceeded safe temperature limit.
 * @property packOvervoltage Total battery pack voltage exceeds upper limit.
 * @property packUndervoltage Total battery pack voltage below lower limit.
 * @property chargeOvertemp Battery temperature too high during charging.
 * @property chargeOvercurrent Charging current exceeds safe rating.
 * @property dischargeOvercurrent Discharging current exceeds safe rating.
 * @property cellImbalance Voltage delta across cells exceeds imbalance threshold.
 * @property dischargeOvertemp Battery temperature too high during discharging.
 * @property batteryUndertemp Battery temperature below lower limit.
 * @property cellOvervoltage At least one cell voltage exceeds max limit.
 * @property cellUndervoltage At least one cell voltage fell below min limit.
 * @property shortCircuit Short circuit protection triggered.
 * @property rawBitmask Original 32-bit error bitmask.
 */
data class BmsAlarms(
    val lowCapacity: Boolean = false,
    val mosOvertemp: Boolean = false,
    val packOvervoltage: Boolean = false,
    val packUndervoltage: Boolean = false,
    val chargeOvertemp: Boolean = false,
    val chargeOvercurrent: Boolean = false,
    val dischargeOvercurrent: Boolean = false,
    val cellImbalance: Boolean = false,
    val dischargeOvertemp: Boolean = false,
    val batteryUndertemp: Boolean = false,
    val cellOvervoltage: Boolean = false,
    val cellUndervoltage: Boolean = false,
    val shortCircuit: Boolean = false,
    val rawBitmask: Long = 0L
) {
    /**
     * True if any alarm or protection is actively triggered.
     */
    val hasAlarm: Boolean
        get() = lowCapacity || mosOvertemp || packOvervoltage || packUndervoltage ||
                chargeOvertemp || chargeOvercurrent || dischargeOvercurrent ||
                cellImbalance || dischargeOvertemp || batteryUndertemp ||
                cellOvervoltage || cellUndervoltage || shortCircuit || (rawBitmask != 0L)

    /**
     * Human-readable list of currently active alarms.
     */
    fun activeAlarmList(): List<String> {
        val list = mutableListOf<String>()
        if (lowCapacity) list.add("Low Capacity")
        if (mosOvertemp) list.add("MOS Overtemperature")
        if (packOvervoltage) list.add("Pack Overvoltage")
        if (packUndervoltage) list.add("Pack Undervoltage")
        if (chargeOvertemp) list.add("Charge Overtemperature")
        if (chargeOvercurrent) list.add("Charge Overcurrent")
        if (dischargeOvercurrent) list.add("Discharge Overcurrent")
        if (cellImbalance) list.add("Cell Imbalance")
        if (dischargeOvertemp) list.add("Discharge Overtemperature")
        if (batteryUndertemp) list.add("Battery Undertemperature")
        if (cellOvervoltage) list.add("Cell Overvoltage")
        if (cellUndervoltage) list.add("Cell Undervoltage")
        if (shortCircuit) list.add("Short Circuit")
        return list
    }

    companion object {
        fun fromBitmask(bitmask: Long): BmsAlarms {
            fun isBitSet(bit: Int): Boolean = ((bitmask shr bit) and 1L) == 1L

            return BmsAlarms(
                lowCapacity = isBitSet(0),
                mosOvertemp = isBitSet(1),
                packOvervoltage = isBitSet(2),
                packUndervoltage = isBitSet(3),
                chargeOvertemp = isBitSet(4),
                chargeOvercurrent = isBitSet(5),
                dischargeOvercurrent = isBitSet(6),
                cellImbalance = isBitSet(7),
                dischargeOvertemp = isBitSet(8),
                batteryUndertemp = isBitSet(9),
                cellOvervoltage = isBitSet(10),
                cellUndervoltage = isBitSet(11),
                shortCircuit = isBitSet(12),
                rawBitmask = bitmask
            )
        }
    }
}
