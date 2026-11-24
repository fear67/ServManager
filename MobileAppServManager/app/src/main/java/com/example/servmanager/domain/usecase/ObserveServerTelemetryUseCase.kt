package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.ServerLog
import com.example.servmanager.domain.repository.TelemetryRepository

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveServerTelemetryUseCase @Inject constructor(
    private val telemetryRepository: TelemetryRepository
) {
    operator fun invoke(serverId: String): Flow<ServerLog?> {
        return telemetryRepository.observeLatestTelemetry(serverId)
    }
}