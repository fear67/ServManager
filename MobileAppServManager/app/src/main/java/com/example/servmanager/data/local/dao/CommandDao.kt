package com.example.servmanager.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.servmanager.data.local.entities.CommandQueueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandDao {

    @Query("SELECT * FROM commands_queue WHERE server = :serverId ORDER BY id DESC LIMIT 20")
    fun observeCommandsQueue(serverId: String): Flow<List<CommandQueueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommands(commands: List<CommandQueueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommand(command: CommandQueueEntity)

    @Query("DELETE FROM commands_queue WHERE server = :serverId")
    suspend fun clearCommandsForServer(serverId: String)
}