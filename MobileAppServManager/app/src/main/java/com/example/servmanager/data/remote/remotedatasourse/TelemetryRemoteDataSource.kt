package com.example.servmanager.data.remote.remotedatasourse

import com.example.servmanager.data.remote.dto.ServerEventDto
import com.example.servmanager.data.remote.dto.ServerLogDto
import com.example.servmanager.data.remote.servmanagerapi.TelemetryApi
import javax.inject.Inject

class TelemetryRemoteDataSource @Inject constructor(
    private val api: TelemetryApi
) {
    suspend fun getServerLogs(serverId: String, limit: Int = 50): List<ServerLogDto> {
        return api.getServerLogs(serverFilter = "eq.$serverId", limit = limit)
    }

    suspend fun getServerEvents(serverId: String): List<ServerEventDto> {
        return api.getServerEvents(serverFilter = "eq.$serverId")
    }
}