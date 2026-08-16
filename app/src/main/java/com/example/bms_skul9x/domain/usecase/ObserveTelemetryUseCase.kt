package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.domain.repository.BmsRepository
import kotlinx.coroutines.flow.StateFlow

/**
 * Use case responsible for observing real-time decoded BMS telemetry and requesting manual refreshes.
 */
class ObserveTelemetryUseCase(
    private val repository: BmsRepository
) {
    val telemetryFlow: StateFlow<JkBmsTelemetry?> = repository.telemetryFlow

    operator fun invoke(): StateFlow<JkBmsTelemetry?> = repository.telemetryFlow

    suspend fun refresh(): Result<Unit> {
        return repository.sendQueryTelemetryCommand()
    }
}
