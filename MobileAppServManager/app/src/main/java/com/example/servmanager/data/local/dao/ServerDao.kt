package com.example.servmanager.data.local.dao

import androidx.room3.Dao
import androidx.room3.Upsert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.servmanager.data.local.entities.ServerEntity
import com.example.servmanager.data.local.entities.ServerParametersEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServerDao {

    @Query("SELECT * FROM servers ORDER BY name ASC")
    fun observeServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE id = :serverId LIMIT 1")
    suspend fun getServerById(serverId: String): ServerEntity?

    @Upsert
    suspend fun insertServers(servers: List<ServerEntity>)

    @Upsert
    suspend fun insertServer(server: ServerEntity)

    @Query("DELETE FROM servers WHERE id = :serverId")
    suspend fun deleteServerById(serverId: String)

    // Параметры сервера
    @Query("SELECT * FROM server_parameters WHERE id = :serverId LIMIT 1")
    suspend fun getServerParameters(serverId: String): ServerParametersEntity?

    @Upsert
    suspend fun insertServerParameters(parameters: ServerParametersEntity)

    @Query("SELECT * FROM servers WHERE id = :serverId LIMIT 1")
    fun observeServerById(serverId: String): Flow<ServerEntity?>
}