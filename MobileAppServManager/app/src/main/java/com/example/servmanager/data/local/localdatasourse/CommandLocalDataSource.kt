package com.example.servmanager.data.local.localdatasourse

import com.example.servmanager.data.local.dao.CommandDao
import com.example.servmanager.data.local.entities.CommandQueueEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CommandLocalDataSource @Inject constructor(
    private val commandDao: CommandDao
) {
    fun observeCommandsQueue(serverId: String): Flow<List<CommandQueueEntity>> {
        return commandDao.observeCommandsQueue(serverId)
    }

    suspend fun saveCommands(commands: List<CommandQueueEntity>) {
        commandDao.insertCommands(commands)
    }

    suspend fun saveCommand(command: CommandQueueEntity) {
        commandDao.insertCommand(command)
    }

    suspend fun clearCommandsForServer(serverId: String) {
        commandDao.clearCommandsForServer(serverId)
    }
}