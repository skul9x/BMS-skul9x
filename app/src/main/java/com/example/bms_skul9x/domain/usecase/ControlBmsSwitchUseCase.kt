package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.domain.repository.BmsRepository

/**
 * Supported hardware switches on JK-BMS peripherals.
 */
enum class BmsSwitch {
    CHARGE_MOS,
    DISCHARGE_MOS,
    BALANCER
}

/**
 * Use case responsible for controlling BMS hardware switches (Charge MOS, Discharge MOS, Balancer).
 */
class ControlBmsSwitchUseCase(
    private val repository: BmsRepository
) {
    suspend fun toggleChargeMos(enable: Boolean): Result<Unit> {
        return repository.toggleChargeMos(enable)
    }

    suspend fun toggleDischargeMos(enable: Boolean): Result<Unit> {
        return repository.toggleDischargeMos(enable)
    }

    suspend fun toggleBalance(enable: Boolean): Result<Unit> {
        return repository.toggleBalance(enable)
    }

    suspend fun toggleSwitch(switch: BmsSwitch, enable: Boolean): Result<Unit> {
        return when (switch) {
            BmsSwitch.CHARGE_MOS -> repository.toggleChargeMos(enable)
            BmsSwitch.DISCHARGE_MOS -> repository.toggleDischargeMos(enable)
            BmsSwitch.BALANCER -> repository.toggleBalance(enable)
        }
    }
}
