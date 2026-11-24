package com.example.servmanager.data.remote.remotedatasourse

import com.example.servmanager.data.remote.dto.ServerEventDto
import com.example.servmanager.data.remote.dto.ServerLogDto
import retrofit2.http.GET
import retrofit2.http.Query

interface TelemetryApi {

    @GET("rest/v1/Server_logs")
    suspend fun getServerLogs(
        @Query("Server") serverFilter: String, // "eq.$serverId"
        @Query("datetime") datetimeFilter: String? = null, // "gte.$isoTimestamp"
        @Query("order") order: String = "datetime.desc",
        @Query("limit") limit: Int = 6000
    ): List<ServerLogDto>

    @GET("rest/v1/Event_list")
    suspend fun getServerEvents(
        @Query("server") serverFilter: String, // "eq.$serverId"
        @Query("order") order: String = "datetime_start.desc"
    ): List<ServerEventDto>
}