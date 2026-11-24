package com.example.servmanager.data.remote.remotedatasourse

import com.example.servmanager.data.remote.dto.CommandQueueDto
import com.example.servmanager.data.remote.dto.SendCommandRequestDto
import com.example.servmanager.data.remote.servmanagerapi.CommandApi
import javax.inject.Inject

class CommandRemoteDataSource @Inject constructor(
    private val api: CommandApi
) {
    suspend fun sendCommand(
        senderId: String,
        serverId: String,
        command: String
    ): CommandQueueDto {
        val request = SendCommandRequestDto(
            sender = senderId,
            server = serverId,
            command = command
        )
        return api.sendCommand(request).firstOrNull()
            ?: throw IllegalStateException("Команда отправлена, но БД вернула пустой ответ")
    }

    suspend fun getCommandsQueue(serverId: String): List<CommandQueueDto> {
        return api.getCommandsQueue(serverFilter = "eq.$serverId")
    }
}