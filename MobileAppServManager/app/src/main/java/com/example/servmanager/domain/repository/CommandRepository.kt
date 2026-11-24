package com.example.servmanager.domain.repository

import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.DomainResult
import kotlinx.coroutines.flow.Flow

interface CommandRepository {
    suspend fun sendCommand(serverId: String, command: String): DomainResult<CommandQueue>
    fun observeCommandsQueue(serverId: String): Flow<List<CommandQueue>>
}