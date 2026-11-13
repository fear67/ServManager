package com.example.servmanager.domain.repository

import com.example.servmanager.domain.models.CommandQueue
import kotlinx.coroutines.flow.Flow

interface CommandRepository {
    suspend fun sendCommand(serverId: String, command: String): Result<CommandQueue>
    fun observeCommandsQueue(serverId: String): Flow<List<CommandQueue>>
}