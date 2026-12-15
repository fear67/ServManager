package com.example.servmanager.data.local.localdatasourse

import com.example.servmanager.data.local.dao.TelemetryDao
import com.example.servmanager.data.local.entities.ServerEventEntity
import com.example.servmanager.data.local.entities.ServerLogEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TelemetryLocalDataSource @Inject constructor(
    private val telemetryDao: TelemetryDao
) {
    fun observeLatestTelemetry(serverId: String): Flow<ServerLogEntity?> {
        return telemetryDao.observeLatestTelemetry(serverId)
    }

    suspend fun getTelemetryHistory(serverId: String, limit: Int = 100): List<ServerLogEntity> {
        return telemetryDao.getTelemetryHistory(serverId, limit)
    }

    suspend fun saveLogs(logs: List<ServerLogEntity>) {
        telemetryDao.insertLogs(logs)
    }

    suspend fun getServerEvents(serverId: String): List<ServerEventEntity> {
        return telemetryDao.getServerEvents(serverId)
    }

    suspend fun saveEvents(events: List<ServerEventEntity>) {
        telemetryDao.insertEvents(events)
    }

    suspend fun deleteEventsNotIn(serverId: String, activeIds: List<String>) {
        telemetryDao.deleteEventsNotIn(serverId, activeIds)
    }

    suspend fun clearEventsForServer(serverId: String) {
        telemetryDao.clearEventsForServer(serverId)
    }
}
