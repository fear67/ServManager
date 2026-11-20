package com.example.servmanager.data.remote.servmanagerapi

import com.example.servmanager.data.remote.dto.SendCommandRequestDto
import com.example.servmanager.domain.models.CommandQueue
import retrofit2.http.*

interface CommandApi {

    @Headers("Prefer: return=representation")
    @POST("rest/v1/Commands_queue")
    suspend fun sendCommand(
        @Body request: SendCommandRequestDto
    ): List<CommandQueue>

    @GET("rest/v1/Commands_queue")
    suspend fun getCommandsQueue(
        @Query("server") serverFilter: String, // "eq.$serverId"
        @Query("order") order: String = "id.desc",
        @Query("limit") limit: Int = 20
    ): List<CommandQueue>
}