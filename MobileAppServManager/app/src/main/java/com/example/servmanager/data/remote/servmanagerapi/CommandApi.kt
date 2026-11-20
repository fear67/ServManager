package com.example.servmanager.data.remote.servmanagerapi

import com.example.servmanager.data.remote.dto.CommandQueueDto
import com.example.servmanager.data.remote.dto.SendCommandRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface CommandApi {

    @Headers("Prefer: return=representation")
    @POST("rest/v1/Commands_queue")
    suspend fun sendCommand(
        @Body request: SendCommandRequestDto
    ): List<CommandQueueDto>

    @GET("rest/v1/Commands_queue")
    suspend fun getCommandsQueue(
        @Query("server") serverFilter: String, // "eq.$serverId"
        @Query("order") order: String = "id.desc",
        @Query("limit") limit: Int = 20
    ): List<CommandQueueDto>
}