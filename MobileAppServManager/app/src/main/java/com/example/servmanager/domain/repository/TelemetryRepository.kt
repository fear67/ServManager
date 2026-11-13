package com.example.servmanager.domain.repository

import com.example.servmanager.domain.models.TelemetryPeriod
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerLog
import kotlinx.coroutines.flow.Flow

interface TelemetryRepository {
    fun observeLatestTelemetry(serverId: String): Flow<ServerLog?>
    suspend fun getTelemetryHistory(
        serverId: String,
        period: TelemetryPeriod
    ): Result<List<ServerLog>>
    suspend fun getServerEvents(serverId: String): Result<List<ServerEvent>>
}