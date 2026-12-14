package com.example.servmanager.data.remote.remotedatasourse

import com.example.servmanager.data.remote.dto.ServerEventDto
import com.example.servmanager.data.remote.dto.ServerLogDto
import com.example.servmanager.data.remote.servmanagerapi.TelemetryApi
import com.example.servmanager.domain.models.TelemetryPeriod
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

class TelemetryRemoteDataSource @Inject constructor(
    private val api: TelemetryApi
) {
    suspend fun getServerLogs(
        serverId: String,
        period: TelemetryPeriod
    ): List<ServerLogDto> {
        val millisAgo = System.currentTimeMillis() - period.hours * 3_600_000L
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val fromTime = formatter.format(Date(millisAgo))

        return api.getServerLogs(
            serverFilter = "eq.$serverId",
            datetimeFilter = "gte.$fromTime"
        )
    }

    suspend fun getServerEvents(serverId: String): List<ServerEventDto> {
        return api.getServerEvents(serverFilter = "eq.$serverId")
    }

    suspend fun getLatestServerLog(serverId: String): ServerLogDto? {
        return api.getServerLogs(
            serverFilter = "eq.$serverId",
            limit = 1
        ).firstOrNull()
    }
}