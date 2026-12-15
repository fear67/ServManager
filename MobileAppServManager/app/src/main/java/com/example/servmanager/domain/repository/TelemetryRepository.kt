package com.example.servmanager.domain.repository

import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.TelemetryPeriod
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerLog
import kotlinx.coroutines.flow.Flow

interface TelemetryRepository {
    fun observeLatestTelemetry(serverId: String): Flow<ServerLog?>
    suspend fun getTelemetryHistory(serverId: String,period: TelemetryPeriod): DomainResult<List<ServerLog>>
    suspend fun getServerEvents(serverId: String): DomainResult<List<ServerEvent>>
    suspend fun getCachedTelemetryHistory(serverId: String, period: TelemetryPeriod): List<ServerLog>
    suspend fun getCachedServerEvents(serverId: String): List<ServerEvent>
}